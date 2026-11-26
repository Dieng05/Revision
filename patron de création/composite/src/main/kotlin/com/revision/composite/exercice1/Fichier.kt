package com.revision.composite.exercice1

class Fichier(private val nom: String, private val taille: Int) : ElementSysteme {
    init {
        require(taille >= 0) { "La taille d'un fichier ne peut pas etre negative" }
    }

    override fun nom(): String {
        return nom
    }

    override fun taille(): Int {
        return taille
    }

    override fun afficher(indentation: Int): String {
        return "  ".repeat(indentation) + "$nom ($taille Ko)"
    }
}
