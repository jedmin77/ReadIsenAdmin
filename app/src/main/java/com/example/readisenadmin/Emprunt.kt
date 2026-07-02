package com.example.readisenadmin

data class Emprunt(
    val isbn : String,
    val titreLivre: String,
    val dateRetour: String,
    var statut: String,
    val estEnRetard: Boolean = false,
    val membre     : String = "",
    val dateEmprunt: String = "",
    val email       : String = ""
)
