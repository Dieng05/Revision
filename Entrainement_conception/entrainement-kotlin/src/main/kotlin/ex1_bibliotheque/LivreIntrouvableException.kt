package ex1_bibliotheque

class LivreIntrouvableException(isbn: String) : RuntimeException("Livre $isbn introuvable")
