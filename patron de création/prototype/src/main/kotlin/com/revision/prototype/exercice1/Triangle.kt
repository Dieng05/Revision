package com.revision.prototype.exercice1

import kotlin.math.sqrt

class Triangle : Forme {
    var coteA: Double
    var coteB: Double
    var coteC: Double

    constructor(x: Int, y: Int, couleur: String, coteA: Double, coteB: Double, coteC: Double) : super(x, y, couleur) {
        this.coteA = coteA
        this.coteB = coteB
        this.coteC = coteC
    }

    private constructor(source: Triangle) : super(source) {
        this.coteA = source.coteA
        this.coteB = source.coteB
        this.coteC = source.coteC
    }

    override fun cloner(): Forme = Triangle(this)

    override fun aire(): Double {
        val p = (coteA + coteB + coteC) / 2
        return sqrt(p * (p - coteA) * (p - coteB) * (p - coteC))
    }
}
