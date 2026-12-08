package com.revision.essai.commande

class Effacer(private val editeur: Editeur, private val n: Int) : Commande {
    private var effaces = ""

    override fun executer() { effaces = editeur.effacer(n) }
    override fun annuler() = editeur.inserer(effaces)
}
