package com.revision.adapter.exercice1

class LecteurMp3 : LecteurAudio {
    override fun lire(nomFichier: String): String {
        return "Lecture MP3 : $nomFichier"
    }

    override fun arreter() {
        println("Arret du lecteur MP3")
    }
}
