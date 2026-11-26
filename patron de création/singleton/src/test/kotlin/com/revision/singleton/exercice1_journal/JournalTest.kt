package com.revision.singleton.exercice1_journal

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.lang.reflect.Modifier
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class JournalTest {

    @BeforeEach
    fun setUp() {
        Journal.getInstance().vider()
    }

    private fun moduleConnexion(): Journal = Journal.getInstance()
    private fun moduleEmprunt(): Journal = Journal.getInstance()

    @Test
    fun `deux recuperations renvoient la meme instance`() {
        assertSame(moduleConnexion(), moduleEmprunt())
    }

    @Test
    fun `les messages ajoutes via une reference sont visibles via une autre`() {
        moduleConnexion().ajouter(Niveau.INFO, "Connexion de alice")
        assertEquals(listOf(Message(Niveau.INFO, "Connexion de alice")), moduleEmprunt().getMessages())
    }

    @Test
    fun `les messages sont restitues dans l'ordre d'ajout`() {
        val journal = Journal.getInstance()
        journal.ajouter(Niveau.INFO, "Connexion de alice")
        journal.ajouter(Niveau.INFO, "Emprunt du livre 42")
        journal.ajouter(Niveau.ERREUR, "Livre 99 introuvable")

        assertEquals(
            listOf("Connexion de alice", "Emprunt du livre 42", "Livre 99 introuvable"),
            journal.getMessages().map { it.texte }
        )
        assertEquals(
            "[INFO] Connexion de alice\n[INFO] Emprunt du livre 42\n[ERREUR] Livre 99 introuvable",
            journal.afficher()
        )
    }

    @Test
    fun `comptage par niveau`() {
        val journal = Journal.getInstance()
        journal.ajouter(Niveau.INFO, "a")
        journal.ajouter(Niveau.INFO, "b")
        journal.ajouter(Niveau.AVERTISSEMENT, "c")
        journal.ajouter(Niveau.ERREUR, "d")
        journal.ajouter(Niveau.INFO, "e")

        assertEquals(3, journal.compter(Niveau.INFO))
        assertEquals(1, journal.compter(Niveau.AVERTISSEMENT))
        assertEquals(1, journal.compter(Niveau.ERREUR))
    }

    @Test
    fun `cas limite - journal vide`() {
        val journal = Journal.getInstance()
        Niveau.entries.forEach { assertEquals(0, journal.compter(it)) }
        assertTrue(journal.getMessages().isEmpty())
        assertEquals("Journal vide", journal.afficher())
    }

    @Test
    fun `la liste renvoyee ne modifie pas le journal`() {
        val journal = Journal.getInstance()
        journal.ajouter(Niveau.INFO, "a")
        val copie = journal.getMessages()
        journal.ajouter(Niveau.INFO, "b")
        assertEquals(1, copie.size)
        assertEquals(2, journal.getMessages().size)
    }

    @Test
    fun `un message vide est refuse`() {
        assertThrows<IllegalArgumentException> {
            Journal.getInstance().ajouter(Niveau.INFO, "  ")
        }
    }

    @Test
    fun `le constructeur est prive`() {
        assertTrue(Journal::class.java.declaredConstructors.filter { !it.isSynthetic }.all { Modifier.isPrivate(it.modifiers) })
    }
}
