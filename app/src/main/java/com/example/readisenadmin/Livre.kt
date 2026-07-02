package com.example.readisenadmin

data class Livre(
    val isbn: String,
    val titre: String,
    val auteur: String,
    var disponible: Boolean,
    var quantite: Int = 0,
    var quantiteRestante: Int = 0,
    var imageUrl: String = "", // L'URL de la couverture (vide par défaut)
    var resume: String = "Résumé non disponible."
)