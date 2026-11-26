package com.revision.builder.exercice1

interface PizzaBuilder {
    fun taille(taille: Taille): PizzaBuilder
    fun pate(pate: Pate): PizzaBuilder
    fun sauce(sauce: Sauce): PizzaBuilder
    fun ajouterGarniture(garniture: String): PizzaBuilder
    fun construire(): Pizza
}
