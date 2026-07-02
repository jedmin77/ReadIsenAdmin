package com.example.readisenadmin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EmprunterAdapter(
    private var listeEmprunts: List<Emprunt>,
    private val onRetournerClick: (Emprunt) -> Unit,
    private val onSupprimerClick: (Emprunt) -> Unit // NOUVEAU CALLBACK
) : RecyclerView.Adapter<EmprunterAdapter.EmprunterViewHolder>() {

    class EmprunterViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitre       : TextView    = view.findViewById(R.id.tvLivreTitre)
        val tvDateRetour  : TextView    = view.findViewById(R.id.tvDateRetour)
        val tvMembre      : TextView    = view.findViewById(R.id.tvMembre)
        val tvDateEmprunt : TextView    = view.findViewById(R.id.tvDateEmprunt)
        val badgeStatut   : Button      = view.findViewById(R.id.badgeStatutEmprunt)
        val btnRetourner  : Button      = view.findViewById(R.id.btnRetourner)
        val btnSupprimer  : ImageButton = view.findViewById(R.id.btnSupprimer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmprunterViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_emprunt, parent, false)
        return EmprunterViewHolder(view)
    }

    override fun getItemCount() = listeEmprunts.size

    override fun onBindViewHolder(holder: EmprunterViewHolder, position: Int) {
        val emprunt = listeEmprunts[position]

        holder.tvTitre.text       = emprunt.titreLivre
        holder.tvDateRetour.text  = emprunt.dateRetour
        holder.tvMembre.text      = emprunt.membre
        holder.tvDateEmprunt.text = emprunt.dateEmprunt
        holder.badgeStatut.text   = emprunt.statut

        // LOGIQUE D'AFFICHAGE : En cours = Rappel / Retourné = Corbeille
        if (emprunt.statut == "Retourné") {
            holder.badgeStatut.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50")) // Vert
            holder.btnSupprimer.visibility = View.VISIBLE
            holder.btnRetourner.visibility = View.GONE
        } else {
            // En cours ou en retard
            val color = if (emprunt.estEnRetard) "#B3261E" else "#4CAF50"
            holder.badgeStatut.setBackgroundColor(android.graphics.Color.parseColor(color))
            holder.btnSupprimer.visibility = View.GONE
            holder.btnRetourner.visibility = View.VISIBLE
        }

        // Les actions au clic
        holder.btnRetourner.setOnClickListener { onRetournerClick(emprunt) }
        holder.btnSupprimer.setOnClickListener { onSupprimerClick(emprunt) }
    }

    fun mettreAJourListe(nouvelleListe: List<Emprunt>) {
        listeEmprunts = nouvelleListe
        notifyDataSetChanged()
    }
}