package ex1_bibliotheque

class Bibliotheque() {
    private var livres : MutableList<Livre> = mutableListOf()

    fun ajouter(livre: Livre) {
        require(trouver(livre.isbn) == null) { "Un livre avec l'ISBN ${livre.isbn} existe déjà" }
        livres.add(livre)
    }

    //fun trouver(isbn : String) : Livre?= livres.firstOrNull { it.isbn == isbn }
    fun trouver(isbn : String) : Livre?{
        var livre : Livre? = livres.find { it.isbn == isbn }
        return livre
    }

    fun livresDe(auteur : String) : List<Livre> =
        livres.filter { it.auteur.equals(auteur, ignoreCase = true) }

    fun emprunter(isbn: String) {
        val livre = trouver(isbn) ?: throw LivreIntrouvableException(isbn)

        if (!livre.disponible) {
            throw LivreDejaEmpruntException(isbn)
        }

        livre.disponible = false
        println("emprunt du livre $isbn, ${livre.auteur} effectué avec succès")
    }

    fun disponible() : List<Livre> = livres.filter { it.disponible }.sortedBy { it.annee }

    fun rendre(isbn: String) {
        val livre = trouver(isbn) ?: throw LivreIntrouvableException(isbn)

        if (livre.disponible) {
            throw IllegalStateException("Le livre $isbn est déjà disponible")
        }

        livre.disponible = true
    }

    fun nombresEmprunts() : Int = livres.count { !it.disponible }



}