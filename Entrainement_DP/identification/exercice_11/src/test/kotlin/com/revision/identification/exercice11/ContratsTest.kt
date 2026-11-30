package com.revision.identification.exercice11

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests de CARACTÉRISATION : ils figent le comportement actuel, défauts compris.
 */
class ContratsTest {

    private val aujourdhui = LocalDate.of(2026, 11, 30)
    private val fabrique = FabriqueContrats()

    @Test
    fun `prime serenite pour un conducteur experimente`() {
        val c = fabrique.contratSerenite("C1", "Awa Diop", LocalDate.of(1980, 3, 2), "AB-123-CD")
        assertEquals(825.0, c.primeAnnuelle(aujourdhui))
    }

    @Test
    fun `majoration jeune conducteur`() {
        val c = ContratAuto("C2", "Moussa", LocalDate.of(2005, 1, 1), "XY-1", "TIERS", 800, false, false, false)
        assertEquals(450.0, c.primeAnnuelle(aujourdhui))
    }

    @Test
    fun `conditions particulieres`() {
        val c = fabrique.contratSerenite("C1", "Awa Diop", LocalDate.of(1980, 3, 2), "AB-123-CD")
        val texte = c.conditionsParticulieres()
        assertTrue(texte.startsWith("Contrat C1 - Awa Diop\n"))
        assertTrue("Option : vol" in texte)
    }

    @Test
    fun `BUG ACTUEL - l'offre jeune conducteur inverse bris de glace et assistance`() {
        val c = fabrique.contratJeuneConducteur("C3", "Fatou", LocalDate.of(2004, 6, 1), "ZZ-9")
        // Après correction : assistance = true, brisDeGlace = false.
        assertTrue(c.brisDeGlace)
        assertEquals(false, c.assistance)
    }

    @Test
    fun `DEFAUT ACTUEL - on peut creer un contrat incoherent`() {
        // Le vol n'est pas autorisé en formule TIERS, et la franchise ne peut pas être négative.
        // Après correction : la construction doit échouer avec un message explicite.
        val c = ContratAuto("C4", "X", LocalDate.of(1990, 1, 1), "AA", "TIERS", -100, false, false, true)
        assertEquals(-100, c.franchise)
    }
}
