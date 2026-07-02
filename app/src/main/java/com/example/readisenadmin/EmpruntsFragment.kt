package com.example.readisenadmin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout // NOUVEAU
import org.json.JSONArray
import java.net.URL
import kotlin.concurrent.thread

class EmpruntsFragment : Fragment() {

    private lateinit var adapter: EmprunterAdapter
    private val tousLesEmprunts = mutableListOf<Emprunt>()
    private lateinit var tvSousTitre: TextView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private val BASE_URL = "https://api-readisen-production.up.railway.app"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_emprunts, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvEmprunts)
        tvSousTitre = view.findViewById(R.id.tvEmpruntsSubtitle)
        swipeRefresh = view.findViewById(R.id.swipeRefresh)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = EmprunterAdapter(
            listeEmprunts = tousLesEmprunts,
            onRetournerClick = { emprunt -> envoyerRappel(emprunt) },
            onSupprimerClick = { emprunt -> supprimerEmpruntHistorique(emprunt) }
        )

        recyclerView.adapter = adapter

        // NOUVEAU : On écoute le geste vers le bas
        swipeRefresh.setOnRefreshListener {
            chargerTousLesEmprunts()
        }

        chargerTousLesEmprunts()
        return view
    }

    private fun chargerTousLesEmprunts() {
        if (!SessionManager.estConnecte) {
            tvSousTitre.text = "Connexion administrateur requise"
            swipeRefresh.isRefreshing = false
            return
        }

        tvSousTitre.text = "Chargement des emprunts..."

        swipeRefresh.isRefreshing = true

        thread {
            try {
                val url  = URL("$BASE_URL/api/tous-les-emprunts")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 15000
                conn.readTimeout    = 15000

                val jsonArray     = JSONArray(conn.inputStream.bufferedReader().readText())
                val nouvelleListe = mutableListOf<Emprunt>()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)

                    val vraiEmail = obj.optString("email", "")
                    val vraiUsername = obj.optString("username", "")

                    nouvelleListe.add(
                        Emprunt(
                            isbn        = obj.getString("isbn13"),
                            titreLivre  = obj.getString("title"),
                            dateRetour  = obj.getString("date_retour_prevue"),
                            statut      = obj.getString("statut"),
                            estEnRetard = obj.getString("statut") == "En retard",
                            membre      = EmailToNom.formater(vraiEmail),
                            dateEmprunt = obj.optString("date_emprunt", "-"),
                            email       = vraiUsername
                        )
                    )
                }

                requireActivity().runOnUiThread {
                    tousLesEmprunts.clear()
                    tousLesEmprunts.addAll(nouvelleListe)
                    adapter.mettreAJourListe(tousLesEmprunts)
                    tvSousTitre.text = "${tousLesEmprunts.size} emprunts actifs"
                    swipeRefresh.isRefreshing = false
                }

            } catch (e: Exception) {
                e.printStackTrace()
                requireActivity().runOnUiThread {
                    tvSousTitre.text = "Erreur de chargement."
                    swipeRefresh.isRefreshing = false
                }
            }
        }
    }


    // ENVOYER UN RAPPEL à l'emprunteur

    private fun envoyerRappel(emprunt: Emprunt) {
        tvSousTitre.text = "Envoi du rappel à ${emprunt.membre}..."
        swipeRefresh.isRefreshing = true

        thread {
            try {
                val usernameEnc = java.net.URLEncoder.encode(emprunt.email, "UTF-8")
                val isbnEnc     = java.net.URLEncoder.encode(emprunt.isbn, "UTF-8")

                val url  = URL("$BASE_URL/api/envoyer-rappel?username=$usernameEnc&isbn=$isbnEnc")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 15000
                conn.readTimeout    = 15000

                val code = conn.responseCode
                conn.disconnect()

                requireActivity().runOnUiThread {
                    tvSousTitre.text = "${tousLesEmprunts.size} emprunts actifs"
                    swipeRefresh.isRefreshing = false
                    if (code == 200) {
                        Toast.makeText(requireContext(), "Rappel envoyé à ${emprunt.membre} pour \"${emprunt.titreLivre}\"", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(requireContext(), "Échec du rappel (erreur $code)", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                requireActivity().runOnUiThread {
                    tvSousTitre.text = "${tousLesEmprunts.size} emprunts actifs"
                    swipeRefresh.isRefreshing = false // NOUVEAU
                    Toast.makeText(requireContext(), "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // SUPPRIMER UN EMPRUNT RETOURNÉ DE L'HISTORIQUE
    private fun supprimerEmpruntHistorique(emprunt: Emprunt) {
        tvSousTitre.text = "Suppression de l'historique..."
        swipeRefresh.isRefreshing = true

        thread {
            try {
                val usernameEnc = java.net.URLEncoder.encode(emprunt.email, "UTF-8")
                val isbnEnc     = java.net.URLEncoder.encode(emprunt.isbn, "UTF-8")

                val url  = URL("$BASE_URL/api/supprimer-emprunt?username=$usernameEnc&isbn=$isbnEnc")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.requestMethod = "DELETE"
                conn.connectTimeout = 15000
                conn.readTimeout    = 15000

                val code = conn.responseCode
                conn.disconnect()

                requireActivity().runOnUiThread {
                    if (code == 200) {
                        Toast.makeText(requireContext(), "Historique supprimé 🗑", Toast.LENGTH_SHORT).show()
                        chargerTousLesEmprunts()
                    } else {
                        Toast.makeText(requireContext(), "Échec de la suppression (erreur $code)", Toast.LENGTH_LONG).show()
                        tvSousTitre.text = "${tousLesEmprunts.size} emprunts actifs"
                        swipeRefresh.isRefreshing = false
                    }
                }
            } catch (e: Exception) {
                requireActivity().runOnUiThread {
                    tvSousTitre.text = "${tousLesEmprunts.size} emprunts actifs"
                    swipeRefresh.isRefreshing = false
                    Toast.makeText(requireContext(), "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}