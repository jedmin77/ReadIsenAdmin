package com.example.readisenadmin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class LivreAdapter(
    private var livres: List<Livre>,
    private val onEmprunterClick: ((Livre) -> Unit)? = null,
    private val onModifierClick: ((Livre) -> Unit)? = null //  Callback pour la modification
) : RecyclerView.Adapter<LivreAdapter.LivreViewHolder>() {

    private var listeLivres: List<Livre> = livres

    class LivreViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitre     : TextView    = view.findViewById(R.id.tvTitreLivre)
        val tvAuteur    : TextView    = view.findViewById(R.id.tvAuteurLivre)
        val badgeStatut : Button      = view.findViewById(R.id.badgeStatut)
        val ivCouverture: ImageView   = view.findViewById(R.id.imgLivre)
        val btnModifier : ImageButton = view.findViewById(R.id.btnModifierLivre)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivreViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_livre, parent, false)
        return LivreViewHolder(view)
    }

    override fun getItemCount() = listeLivres.size

    override fun onBindViewHolder(holder: LivreViewHolder, position: Int) {
        val livre = listeLivres[position]

        holder.tvTitre.text  = livre.titre
        holder.tvAuteur.text = livre.auteur

        if (livre.quantiteRestante > 0) {
            holder.badgeStatut.text = "Disponible (${livre.quantiteRestante}/${livre.quantite})"
            holder.badgeStatut.setBackgroundColor(Color.parseColor("#4CAF50"))
        } else {
            holder.badgeStatut.text = "Indisponible (0/${livre.quantite})"
            holder.badgeStatut.setBackgroundColor(Color.parseColor("#B3261E"))
        }

        if (livre.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(livre.imageUrl.replace("http://", "https://"))
                .into(holder.ivCouverture)
        } else {
            holder.ivCouverture.setImageDrawable(null)
        }


        if (onModifierClick != null) {
            holder.btnModifier.visibility = View.VISIBLE
            holder.btnModifier.setOnClickListener {
                onModifierClick.invoke(livre)
            }
        } else {
            holder.btnModifier.visibility = View.GONE
        }


        holder.itemView.setOnClickListener {
            val dialog = AlertDialog.Builder(holder.itemView.context)
                .setTitle(livre.titre)
                .setMessage(livre.resume)
                .setPositiveButton("Fermer") { d, _ -> d.dismiss() }


            if (onEmprunterClick != null) {
                dialog.setNegativeButton("Emprunter") { d, _ ->
                    d.dismiss()
                    onEmprunterClick.invoke(livre)
                }
            }
            dialog.show()
        }


        if (onEmprunterClick != null) {
            holder.badgeStatut.setOnClickListener {
                onEmprunterClick.invoke(livre)
            }
        } else {
            holder.badgeStatut.isClickable = false
            holder.badgeStatut.isFocusable = false
        }
    }

    fun mettreAJourListe(nouvelleListe: List<Livre>) {
        listeLivres = nouvelleListe
        notifyDataSetChanged()
    }
}