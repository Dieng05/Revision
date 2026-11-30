package com.revision.identification.exercice10

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * Tests de CARACTÉRISATION : ils figent le comportement actuel, défauts compris.
 */
class EditeurTest {

    @Test
    fun `ecrire effacer et annuler`() {
        val e = Editeur()
        e.executer("ECRIRE", "bonjour")
        e.executer("ECRIRE", " monde")
        e.executer("EFFACER", "6")
        assertEquals("bonjour", e.contenu())
        e.annuler()
        assertEquals("bonjour monde", e.contenu())
    }

    @Test
    fun `barre d'outils`() {
        val e = Editeur()
        e.executer("ECRIRE", "le chat")
        BarreOutils(e).clicRemplacer("chat", "chien")
        BarreOutils(e).clicMajuscules()
        assertEquals("LE CHIEN", e.contenu())
    }

    @Test
    fun `annuler sur un historique vide ne fait rien`() {
        val e = Editeur()
        e.annuler()
        assertEquals("", e.contenu())
    }

    @Test
    fun `BUG ACTUEL - le raccourci majuscules plante`() {
        val e = Editeur()
        e.executer("ECRIRE", "abc")
        // Après correction : "ABC". Ce bug ne doit plus pouvoir exister (erreur détectée à la compilation).
        assertFailsWith<IllegalArgumentException> { RaccourcisClavier(e).ctrlShiftU() }
    }

    @Test
    fun `DEFAUT ACTUEL - une action qui ne modifie rien consomme un niveau d'annulation`() {
        val e = Editeur()
        e.executer("ECRIRE", "abc")
        e.executer("ECRIRE", "def")
        BarreOutils(e).clicCompter()
        e.annuler()
        // Après correction : un seul ctrl+Z doit suffire pour revenir à "abc".
        assertEquals("abcdef", e.contenu())
    }
}
