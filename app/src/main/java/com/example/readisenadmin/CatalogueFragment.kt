package com.example.readisenadmin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

class CatalogueFragment : Fragment() {

    private var listeCompleteLivres = listOf<Livre>()
    private lateinit var adapter: LivreAdapter
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private val BASE_URL = "https://api-readisen-production.up.railway.app"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_catalogue, container, false)

        val tvSubtitle   = view.findViewById<TextView>(R.id.tvCatalogueSubtitle)
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvBooks)
        swipeRefresh     = view.findViewById(R.id.swipeRefresh)

        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)

        // Gestion du rafraîchissement
        swipeRefresh.setOnRefreshListener {
            chargerLivres(tvSubtitle, recyclerView)
        }

        chargerLivres(tvSubtitle, recyclerView)

        // Barre de recherche
        val searchBar = view.findViewById<EditText>(R.id.etSearch)
        searchBar.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val texte = s.toString().trim()
                val listeFiltree = listeCompleteLivres.filter { livre ->
                    livre.titre.contains(texte, ignoreCase = true) ||
                            livre.auteur.contains(texte, ignoreCase = true)
                }
                if (::adapter.isInitialized) adapter.mettreAJourListe(listeFiltree)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        return view
    }

    // CHARGER LES LIVRES

    private fun chargerLivres(tvSubtitle: TextView, recyclerView: RecyclerView) {
        swipeRefresh.isRefreshing = true

        thread {
            try {
                val url        = URL("$BASE_URL/api/livres")
                val connection = url.openConnection() as HttpURLConnection
                connection.setRequestProperty("User-Agent", "Mozilla/5.0")
                connection.connectTimeout = 15000
                connection.readTimeout    = 15000

                if (connection.responseCode == 200) {
                    val jsonString = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonArray  = JSONArray(jsonString)
                    val livres     = mutableListOf<Livre>()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val nouveauLivre = Livre(
                            obj.getString("isbn"),
                            obj.getString("titre"),
                            obj.getString("auteur"),
                            obj.getBoolean("disponible"),
                            obj.getInt("quantite"),
                            obj.getInt("quantite_restante")
                        )
                        nouveauLivre.resume   = obj.optString("resume", "Résumé non disponible.")
                        nouveauLivre.imageUrl = obj.optString("image_url", "")
                        livres.add(nouveauLivre)
                    }

                    activity?.runOnUiThread {
                        tvSubtitle.text     = "${livres.size} livres au catalogue"
                        listeCompleteLivres = livres

                        adapter = LivreAdapter(
                            livres = listeCompleteLivres,
                            onEmprunterClick = null,
                            onModifierClick = { livre -> afficherDialogModification(livre) }
                        )
                        recyclerView.adapter = adapter
                        swipeRefresh.isRefreshing = false
                    }
                } else {
                    throw Exception("Erreur HTTP: ${connection.responseCode}")
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    tvSubtitle.text = "Erreur de chargement"
                    swipeRefresh.isRefreshing = false
                }
            }
        }
    }

    //  MODIFICATION (Quantité / Suppression)

    private fun afficherDialogModification(livre: Livre) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Modifier le stock")
        builder.setMessage("Livre : ${livre.titre}\n\nEntrez la nouvelle quantité totale (0 pour supprimer) :")

        val input = EditText(requireContext())
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        input.setText(livre.quantite.toString())
        builder.setView(input)

        builder.setPositiveButton("Enregistrer") { dialog, _ ->
            val nouvelleQuantite = input.text.toString().toIntOrNull()
            if (nouvelleQuantite != null) {
                modifierQuantiteServeur(livre.isbn, nouvelleQuantite)
            } else {
                Toast.makeText(requireContext(), "Quantité invalide", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Annuler") { dialog, _ -> dialog.cancel() }
        builder.show()
    }


    // APPEL API DE MODIFICATION

    private fun modifierQuantiteServeur(isbn: String, nouvelleQuantite: Int) {
        swipeRefresh.isRefreshing = true

        thread {
            try {
                val isbnEnc = URLEncoder.encode(isbn, "UTF-8")
                val url = URL("$BASE_URL/api/modifier-livre?isbn=$isbnEnc&quantite=$nouvelleQuantite")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.connectTimeout = 15000
                conn.readTimeout = 15000

                val code = conn.responseCode
                conn.disconnect()

                activity?.runOnUiThread {
                    swipeRefresh.isRefreshing = false
                    if (code == 200) {
                        Toast.makeText(requireContext(), " Mise à jour réussie !", Toast.LENGTH_SHORT).show()

                        // On force le rechargement de la liste pour voir les changements
                        view?.let {
                            val tvSubtitle = it.findViewById<TextView>(R.id.tvCatalogueSubtitle)
                            val recyclerView = it.findViewById<RecyclerView>(R.id.rvBooks)
                            chargerLivres(tvSubtitle, recyclerView)
                        }
                    } else {
                        Toast.makeText(requireContext(), " Erreur serveur ($code)", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    swipeRefresh.isRefreshing = false
                    Toast.makeText(requireContext(), "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}