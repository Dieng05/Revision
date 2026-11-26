package com.revision.composite.exercice1

fun main() {
    val documents = Dossier("Documents")
    val cv = Fichier("cv.pdf", 120)
    val lettre = Fichier("lettre.docx", 30)
    val photos = Dossier("Photos")
    val plage = Fichier("plage.jpg", 2000)

    photos.ajouter(plage)
    photos.ajouter(Fichier("montagne.jpg", 1500))
    photos.ajouter(Fichier("famille.jpg", 1800))

    documents.ajouter(cv)
    documents.ajouter(lettre)
    documents.ajouter(photos)

    println(documents.afficher(0))

    val elements: List<ElementSysteme> = listOf(cv, photos, documents)
    elements.forEach { println(it.nom() + " : " + it.taille() + " Ko") }

    photos.retirer(plage)
    println("Apres retrait de plage.jpg : " + documents.taille() + " Ko")

    println("Dossier vide : " + Dossier("Vide").taille() + " Ko")
}
