package ex1_bibliotheque

data class Livre(val isbn: String, val auteur : String, val annee : Int, var disponible: Boolean) {
}