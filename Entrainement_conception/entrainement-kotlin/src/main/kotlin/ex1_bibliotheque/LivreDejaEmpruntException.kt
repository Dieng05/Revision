package ex1_bibliotheque

class LivreDejaEmpruntException(isbn: String) : RuntimeException("Le livre $isbn est déjà emprunté")
