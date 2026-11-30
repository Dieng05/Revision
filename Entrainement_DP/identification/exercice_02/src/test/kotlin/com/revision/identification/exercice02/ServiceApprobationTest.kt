package com.revision.identification.exercice02

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tests de CARACTÉRISATION du code actuel (siège).
 * Adaptez-les à votre API après refactorisation : les décisions attendues ne changent pas.
 */
class ServiceApprobationTest {

    private fun note(montant: Double, cat: Categorie = Categorie.REPAS, justif: Boolean = true) =
        NoteDeFrais("Awa", montant, cat, justif)

    @Test
    fun `petite note approuvee par le manager`() {
        assertEquals(Decision.Approuvee("MANAGER"), ServiceApprobation().traiter(note(80.0)))
    }

    @Test
    fun `materiel de 700 remonte au DAF`() {
        assertEquals(Decision.Approuvee("DAF"), ServiceApprobation().traiter(note(700.0, Categorie.MATERIEL)))
    }

    @Test
    fun `manager absent la note monte au directeur`() {
        val service = ServiceApprobation(absents = setOf("MANAGER"))
        assertEquals(Decision.Approuvee("DIRECTEUR"), service.traiter(note(50.0)))
    }

    @Test
    fun `voyage international va jusqu'au PDG`() {
        assertEquals(Decision.Approuvee("PDG"), ServiceApprobation().traiter(note(3000.0, Categorie.VOYAGE_INTERNATIONAL)))
    }

    @Test
    fun `alcool refuse par la conformite`() {
        val d = ServiceApprobation().traiter(note(10.0, Categorie.ALCOOL))
        assertEquals(Decision.Refusee("CONFORMITE", "Catégorie interdite"), d)
    }
}
