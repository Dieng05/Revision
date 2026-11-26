package com.revision.builder.exercice1

class Directeur(private val builder: PizzaBuilder) {

    fun construireMargherita(): Pizza =
        builder
            .taille(Taille.MOYENNE)
            .pate(Pate.FINE)
            .sauce(Sauce.TOMATE)
            .ajouterGarniture("fromage")
            .construire()
}
