package com.revision.prototype.exercice1

abstract class Forme {
    var x: Int
    var y: Int
    var couleur: String

    constructor(x: Int, y: Int, couleur: String) {
        this.x = x
        this.y = y
        this.couleur = couleur
    }

    protected constructor(source: Forme) {
        this.x = source.x
        this.y = source.y
        this.couleur = source.couleur
    }

    abstract fun cloner(): Forme

    abstract fun aire(): Double
}
