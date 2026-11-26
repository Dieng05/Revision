package com.revision.proxy.exercice1

class Galerie {

    private val images = mutableListOf<Image>()

    fun ajouter(image: Image) {
        images.add(image)
    }

    fun afficherTout() {
        for (image in images) {
            image.afficher()
        }
    }
}
