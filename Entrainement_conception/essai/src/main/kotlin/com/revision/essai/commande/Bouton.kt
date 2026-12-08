package com.revision.essai.commande

class Bouton(private val historique: Historique, var commande: Commande) {
    fun cliquer() = historique.executer(commande)
}
