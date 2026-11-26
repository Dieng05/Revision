package com.revision.proxy.exercice1

class ProxyImage(private val nomFichier: String) : Image {

    private var image: ImageHauteDefinition? = null

    override fun afficher() {
        if (image == null) {
            image = ImageHauteDefinition(nomFichier)
        }
        image!!.afficher()
    }

    override fun nomFichier(): String {
        return nomFichier
    }
}
