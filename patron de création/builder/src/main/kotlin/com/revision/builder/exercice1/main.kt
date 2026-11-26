package com.revision.builder.exercice1

fun main() {
    val directeur = Directeur(PizzaBuilderConcret())
    println(directeur.construireMargherita())

    val reine = PizzaBuilderConcret()
        .taille(Taille.GRANDE)
        .pate(Pate.EPAISSE)
        .sauce(Sauce.TOMATE)
        .ajouterGarniture("fromage")
        .ajouterGarniture("jambon")
        .ajouterGarniture("champignons")
        .construire()
    println(reine)
}
