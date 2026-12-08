package com.revision.essai.commande

fun main() {
    val editeur = Editeur()
    val historique = Historique()
    val bouton = Bouton(historique, Ecrire(editeur, "toto"))

    bouton.cliquer();       println(editeur.texte)  // toto
    historique.annuler();   println(editeur.texte)  // ""
    historique.retablir();  println(editeur.texte)  // toto

    historique.executer(Effacer(editeur, 2));  println(editeur.texte)  // to
    historique.annuler();                      println(editeur.texte)  // toto

    historique.executer(MacroCommande(listOf(Ecrire(editeur, "!"), Majuscules(editeur))))
    println(editeur.texte)  // TOTO!
    historique.annuler();   println(editeur.texte)  // toto
}
