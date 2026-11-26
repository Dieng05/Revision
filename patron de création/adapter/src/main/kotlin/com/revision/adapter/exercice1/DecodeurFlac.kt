package com.revision.adapter.exercice1

class DecodeurFlac {
    fun ouvrirFichier(chemin: String) {
        println("Ouverture du fichier FLAC : $chemin")
    }

    fun demarrerDecodage(): String {
        return "Decodage FLAC demarre"
    }

    fun fermerFlux() {
        println("Flux FLAC ferme")
    }
}
