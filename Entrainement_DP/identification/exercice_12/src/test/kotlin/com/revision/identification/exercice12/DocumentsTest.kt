package com.revision.identification.exercice12

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Tests de CARACTÉRISATION : ils figent le comportement actuel, défauts compris.
 */
class DocumentsTest {

    private val service = ServiceVente()

    @Test
    fun `dossier France`() {
        val d = service.dossier("FR", "FR", "FR", "Durand", 100.0, 2)
        assertEquals("FACTURE | SIRET 123 456 789 | Durand | TTC 120.00 EUR", d[0])
        assertEquals("BON DE LIVRAISON | Durand | 2 colis | transporteur Colissimo", d[1])
        assertEquals("RELANCE J+30 | Durand | du 120.00 EUR", d[2])
    }

    @Test
    fun `facture Senegal`() {
        val d = service.dossier("SN", "SN", "SN", "Ndiaye", 100.0, 1)
        assertEquals("FACTURE | NINEA 0045678 | Ndiaye | TTC 77403 FCFA", d[0])
    }

    @Test
    fun `pays inconnu`() {
        assertFailsWith<IllegalArgumentException> { service.dossier("CI", "CI", "CI", "Kone", 10.0, 1) }
    }

    @Test
    fun `BUG ACTUEL - la relance senegalaise applique la TVA francaise`() {
        val d = service.dossier("SN", "SN", "SN", "Ndiaye", 100.0, 1)
        // Après correction : le montant de la relance doit être celui de la facture (77403 FCFA).
        assertEquals("RELANCE J+45 | Ndiaye | du 78715 FCFA", d[2])
    }

    @Test
    fun `DEFAUT ACTUEL - on peut melanger les pays dans un meme dossier`() {
        val d = service.dossier("SN", "FR", "FR", "Ndiaye", 100.0, 1)
        // Après correction : ce mélange doit être IMPOSSIBLE à écrire.
        assertTrue("FCFA" in d[0])
        assertTrue("EUR" in d[2])
    }
}
