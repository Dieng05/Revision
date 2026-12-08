package com.revision.essai.commande

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class commandTest {

    // propriétés de la classe : visibles dans tous les tests
    private lateinit var editeur: Editeur
    private lateinit var historique: Historique

    @BeforeTest
    fun init() {
        editeur = Editeur()
        historique = Historique()
    }

    // A. chaque commande fait elle-même son travail
    @Test
    fun commandeEcrire() {
        val commande = Ecrire(editeur, "toto")

        commande.executer()
        assertEquals("toto", editeur.texte)

        commande.annuler()
        assertEquals("", editeur.texte)
    }

    // B. la réversibilité : annuler puis rétablir
    @Test
    fun commandeEffacer() {
        editeur.texte = "toto"

        historique.executer(Effacer(editeur, 2))
        assertEquals("to", editeur.texte)

        historique.annuler()
        assertEquals("toto", editeur.texte)

        historique.retablir()
        assertEquals("to", editeur.texte)
    }

    // C. le demandeur passe par l'interface : le Bouton ne connaît que Commande
    @Test
    fun commandeMajuscules() {
        editeur.texte = "toto"
        val bouton = Bouton(historique, Majuscules(editeur))

        bouton.cliquer()
        assertEquals("TOTO", editeur.texte)

        historique.annuler()
        assertEquals("toto", editeur.texte)
    }

    // D. commande groupée : exécute dans l'ordre, annule dans l'ordre inverse
    @Test
    fun commandeMacroCommande() {
        editeur.texte = "toto"
        val macro = MacroCommande(listOf(Ecrire(editeur, "!"), Majuscules(editeur)))

        historique.executer(macro)
        assertEquals("TOTO!", editeur.texte)

        historique.annuler()   // un seul annuler pour toute la macro
        assertEquals("toto", editeur.texte)
    }
}
