package com.revision.essai.commande

class Ecrire(private val editeur: Editeur, private val ajout: String) : Commande {
    override fun executer() = editeur.inserer(ajout)
    override fun annuler() { editeur.effacer(ajout.length) }
}
