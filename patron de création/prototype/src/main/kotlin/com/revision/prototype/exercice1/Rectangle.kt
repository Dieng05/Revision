package com.revision.prototype.exercice1

class Rectangle : Forme {
    var largeur: Double
    var hauteur: Double

    constructor(x: Int, y: Int, couleur: String, largeur: Double, hauteur: Double) : super(x, y, couleur) {
        this.largeur = largeur
        this.hauteur = hauteur
    }

    private constructor(source: Rectangle) : super(source) {
        this.largeur = source.largeur
        this.hauteur = source.hauteur
    }

    override fun cloner(): Forme = Rectangle(this)

    override fun aire(): Double = largeur * hauteur
}
