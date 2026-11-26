package com.revision.proxy.exercice1

class ImageHauteDefinition(private val nomFichier: String) : Image {

    companion object {
        var nombreChargements = 0
            private set

        fun reinitialiserCompteur() {
            nombreChargements = 0
        }
    }

    init {
        println("Chargement de $nomFichier")
        nombreChargements++
    }

    override fun afficher() {
        println("Affichage de $nomFichier")
    }

    override fun nomFichier(): String {
        return nomFichier
    }
}
