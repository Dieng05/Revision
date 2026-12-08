package com.revision.essai.commande

class Majuscules(private val editeur: Editeur) : Commande {
    private var avant = ""

    override fun executer() {
        avant = editeur.texte
        editeur.texte = avant.uppercase()
    }

    override fun annuler() { editeur.texte = avant }
}
