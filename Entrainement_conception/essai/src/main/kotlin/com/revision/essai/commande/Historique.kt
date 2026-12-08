package com.revision.essai.commande

class Historique {
    private val aAnnuler = ArrayDeque<Commande>()
    private val aRetablir = ArrayDeque<Commande>()

    fun executer(c: Commande) {
        c.executer()
        aAnnuler.addLast(c)
        aRetablir.clear()
    }

    fun annuler() {
        val c = aAnnuler.removeLastOrNull() ?: return
        c.annuler()
        aRetablir.addLast(c)
    }

    fun retablir() {
        val c = aRetablir.removeLastOrNull() ?: return
        c.executer()
        aAnnuler.addLast(c)
    }
}
