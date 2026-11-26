package com.revision.proxy.exercice1

fun main() {

    val galerie = Galerie()
    val image1 = ProxyImage("image 1")
    val image2 = ProxyImage("image 2")
    val image3 = ProxyImage("image 3")

    galerie.ajouter(image1)
    galerie.ajouter(image2)
    galerie.ajouter(image3)
    println("chargements après création : ${ImageHauteDefinition.nombreChargements}")

    println("${image1.nomFichier()}, ${image2.nomFichier()}, ${image3.nomFichier()}")
    println("chargements après nomFichier : ${ImageHauteDefinition.nombreChargements}")

    galerie.afficherTout()
    println("chargements après 1er affichage : ${ImageHauteDefinition.nombreChargements}")

    galerie.afficherTout()
    println("chargements après 2e affichage : ${ImageHauteDefinition.nombreChargements}")
}
