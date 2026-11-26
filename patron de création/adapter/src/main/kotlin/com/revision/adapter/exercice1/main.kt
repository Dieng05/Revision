package com.revision.adapter.exercice1

fun main() {
    val lecteurs: List<LecteurAudio> = listOf(
        LecteurMp3(),
        AdaptateurFlac(DecodeurFlac())
    )
    val fichiers = listOf("chanson.mp3", "chanson.flac")

    for (i in lecteurs.indices) {
        println(lecteurs[i].lire(fichiers[i]))
        lecteurs[i].arreter()
    }
}
