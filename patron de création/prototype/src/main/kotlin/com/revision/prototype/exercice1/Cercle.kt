package com.revision.prototype.exercice1

import kotlin.math.PI

class Cercle : Forme {
    var rayon: Double

    constructor(x: Int, y: Int, couleur: String, rayon: Double) : super(x, y, couleur) {
        this.rayon = rayon
    }

    private constructor(source: Cercle) : super(source) {
        this.rayon = source.rayon
    }

    override fun cloner(): Forme = Cercle(this)

    override fun aire(): Double = PI * rayon * rayon
}
