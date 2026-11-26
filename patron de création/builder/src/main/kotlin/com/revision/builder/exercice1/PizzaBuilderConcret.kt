package com.revision.builder.exercice1

class PizzaBuilderConcret : PizzaBuilder {
    private var taille: Taille? = null
    private var pate: Pate? = null
    private var sauce: Sauce? = null
    private var garnitures: MutableList<String> = mutableListOf()

    override fun taille(taille: Taille): PizzaBuilder {
        this.taille = taille
        return this
    }

    override fun pate(pate: Pate): PizzaBuilder {
        this.pate = pate
        return this
    }

    override fun sauce(sauce: Sauce): PizzaBuilder {
        this.sauce = sauce
        return this
    }

    override fun ajouterGarniture(garniture: String): PizzaBuilder {
        garnitures.add(garniture)
        return this
    }

    override fun construire(): Pizza {
        val t = taille ?: throw IllegalStateException("La taille est obligatoire")
        val p = pate ?: throw IllegalStateException("La pâte est obligatoire")
        val s = sauce ?: throw IllegalStateException("La sauce est obligatoire")
        val pizza = Pizza(t, p, s, garnitures.toList())
        reinitialiser()
        return pizza
    }

    private fun reinitialiser() {
        taille = null
        pate = null
        sauce = null
        garnitures = mutableListOf()
    }
}
