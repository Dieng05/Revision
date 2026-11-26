package com.revision.composite.exercice1bis

class Feuille(private val nom: String, private val taille: Double): ElementSysteme {
    override fun getNom(): String {
        return nom
    }

    override fun getTaille(): Double {
        return taille
    }
}