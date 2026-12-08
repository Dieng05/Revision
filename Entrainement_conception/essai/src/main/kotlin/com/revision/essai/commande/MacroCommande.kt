package com.revision.essai.commande

class MacroCommande(private val commandes: List<Commande>) : Commande {
    override fun executer() = commandes.forEach { it.executer() }
    override fun annuler() = commandes.reversed().forEach { it.annuler() }
}
