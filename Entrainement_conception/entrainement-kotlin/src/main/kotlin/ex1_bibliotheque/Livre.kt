package ex1_bibliotheque

data class Livre(val isbn: String, val auteur : String, private val annee : Int, var disponible: Boolean) {
}