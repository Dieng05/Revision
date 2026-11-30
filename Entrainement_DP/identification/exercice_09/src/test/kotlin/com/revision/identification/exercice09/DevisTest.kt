package com.revision.identification.exercice09

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tests de CARACTÉRISATION : ils figent le comportement actuel, défauts compris.
 */
class DevisTest {

    private val calc = CalculDevis()

    private fun projetExemple(): Projet {
        val projet = Projet("Villa Ngor")
        val grosOeuvre = Lot("Gros oeuvre").apply {
            taches += Tache("Fondations", 12000.0, 10)
            taches += Tache("Murs", 18000.0, 15)
        }
        val second = Lot("Second oeuvre").apply {
            taches += Tache("Peinture", 3000.0, 5)
            sousLots += SousLot("Electricite").apply {
                taches += Tache("Tableau", 1500.0, 2)
                taches += Tache("Cablage", 2500.0, 4)
            }
        }
        projet.lots += grosOeuvre
        projet.lots += second
        return projet
    }

    @Test
    fun `cout total`() {
        assertEquals(37000.0, calc.coutTotal(projetExemple()))
    }

    @Test
    fun `duree totale sequentielle`() {
        assertEquals(36, calc.dureeTotale(projetExemple()))
    }

    @Test
    fun `affichage indente`() {
        val lignes = calc.afficher(projetExemple())
        assertEquals("Projet Villa Ngor", lignes.first())
        assertEquals("    Sous-lot Electricite", lignes[6])
        assertEquals("      - Cablage : 2500.0", lignes.last())
    }

    @Test
    fun `BUG ACTUEL - les taches des sous-lots ne sont pas comptees`() {
        // Après correction : 5 tâches.
        assertEquals(3, calc.nombreTaches(projetExemple()))
    }
}
