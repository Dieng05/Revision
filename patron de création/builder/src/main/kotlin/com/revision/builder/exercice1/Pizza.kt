package com.revision.builder.exercice1

class Pizza(
    val taille: Taille,
    val pate: Pate,
    val sauce: Sauce,
    val garnitures: List<String>
) {
    fun prix(): Double = taille.prixBase + PRIX_GARNITURE * garnitures.size

    override fun toString(): String =
        "Pizza $taille, pâte $pate, sauce $sauce, garnitures $garnitures : ${prix()} €"

    companion object {
        const val PRIX_GARNITURE = 1.5
    }
}
