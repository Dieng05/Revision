package com.revision.prototype.exercice1

fun main() {
    val formes: List<Forme> = listOf(
        Cercle(0, 0, "rouge", 2.0),
        Rectangle(5, 5, "bleu", 3.0, 4.0),
        Triangle(10, 10, "vert", 3.0, 4.0, 5.0)
    )

    val copies = formes.map { it.cloner() }

    copies.forEach { println("${it::class.simpleName} ${it.couleur} (${it.x}, ${it.y}) aire = ${it.aire()}") }
}
