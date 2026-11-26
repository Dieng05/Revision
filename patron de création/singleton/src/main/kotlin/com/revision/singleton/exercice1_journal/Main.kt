package com.revision.singleton.exercice1_journal

fun moduleConnexion() {
    val journal = Journal.getInstance()
    journal.ajouter(Niveau.INFO, "Connexion de l'utilisateur alice")
}

fun moduleEmprunt() {
    val journal = Journal.getInstance()
    journal.ajouter(Niveau.INFO, "Emprunt du livre « 1984 » par alice")
    journal.ajouter(Niveau.AVERTISSEMENT, "Le livre « 1984 » est le dernier exemplaire")
}

fun moduleRecherche() {
    val journal = Journal.getInstance()
    journal.ajouter(Niveau.ERREUR, "Livre « Dune » introuvable")
}

fun main() {
    val j1 = Journal.getInstance()
    val j2 = Journal.getInstance()
    println("=== Unicité de l'instance ===")
    println("j1 === j2 : ${j1 === j2}")
    println()

    println("=== Journal au démarrage ===")
    println(j1.afficher())
    println()

    moduleConnexion()
    moduleEmprunt()
    moduleRecherche()

    println("=== Contenu du journal (vu depuis j2) ===")
    println(j2.afficher())
    println()

    println("=== Comptage par niveau ===")
    for (niveau in Niveau.entries) {
        println("$niveau : ${j1.compter(niveau)}")
    }
}
