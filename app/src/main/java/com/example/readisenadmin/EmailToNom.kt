package com.example.readisenadmin

object EmailToNom {
    /**
     * prenom.nom@isen-ouest.yncrea.fr        → " prenom nom"
     */
    fun formater(email: String): String {
        val partieLocale = email.substringBefore("@")
        return partieLocale
            .replace("-", " ")   // tirets  ->espaces
            .replace(".", " ")   // points -> espaces
            .split(" ")
            .joinToString(" ") { mot ->
                mot.replaceFirstChar { it.uppercaseChar() }
            }
    }
}