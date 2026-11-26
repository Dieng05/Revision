package com.revision.factoryabstract.exercice1

fun main() {
    val fenetreClaire = Fenetre(FabriqueClair())
    println(fenetreClaire.afficher())

    println()

    val fenetreSombre = Fenetre(FabriqueSombre())
    println(fenetreSombre.afficher())
}
