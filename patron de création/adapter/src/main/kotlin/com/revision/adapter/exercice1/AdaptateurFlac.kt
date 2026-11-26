package com.revision.adapter.exercice1

class AdaptateurFlac(private val decodeur: DecodeurFlac) : LecteurAudio {
    override fun lire(nomFichier: String): String {
        decodeur.ouvrirFichier(nomFichier)
        return decodeur.demarrerDecodage()
    }

    override fun arreter() {
        decodeur.fermerFlux()
    }
}
