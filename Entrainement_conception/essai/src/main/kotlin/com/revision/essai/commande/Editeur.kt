package com.revision.essai.commande

class Editeur {
    var texte = ""

    fun inserer(ajout: String) {
        texte += ajout
    }

    fun effacer(n: Int): String {
        val effaces = texte.takeLast(n)
        texte = texte.dropLast(n)
        return effaces
    }
}
