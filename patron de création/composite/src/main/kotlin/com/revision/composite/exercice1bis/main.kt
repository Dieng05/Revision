package com.revision.composite.exercice1bis

fun main() {

    var element1 = Feuille("fichier1", 214.2)
    var element2 = Feuille("fichier2", 224.2)
    var element3 = Feuille("fichier3", 235.0)
    var dossier1 = Dossier("Dossier1")
    var dossier2 = Dossier("Dossier2")
    dossier1.ajoutElement(element1)
    dossier2.ajoutElement(element2)
    dossier1.ajoutElement(element3)
    println ("----------affichage des elements du dossier 1 --------------------")
    dossier1.afficher()
    println(dossier1.getTaille())
    println ("----------affichage des elements du dossier 2 --------------------")
    dossier2.afficher()
    println(dossier2.getTaille())
    dossier1.ajoutElement(dossier2)
    println("----------------dossier 1 apres ajout dossier2-----")
    dossier1.afficher()



}