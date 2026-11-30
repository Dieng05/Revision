package com.revision.identification.exercice08

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * Tests de CARACTÉRISATION : ils figent le comportement actuel, défauts compris.
 */
class TarificationTest {

    private val calc = CalculateurPrix()
    private val course = Course(distanceKm = 10.0, dureeMin = 20)

    @Test
    fun `prix des differents modes`() {
        assertEquals(18.0, calc.calculer(course, "STANDARD"))
        assertEquals(27.0, calc.calculer(course, "POINTE"))
        assertEquals(12.6, calc.calculer(course, "PARTAGE"))
        assertEquals(15.3, calc.calculer(course, "ABONNE"))
    }

    @Test
    fun `forfait aeroport uniquement vers l'aeroport`() {
        assertEquals(35.0, calc.calculer(course.copy(versAeroport = true), "AEROPORT"))
        assertEquals(18.0, calc.calculer(course, "AEROPORT"))
    }

    @Test
    fun `prix minimum abonne`() {
        assertEquals(5.0, calc.calculer(Course(0.5, 2), "ABONNE"))
    }

    @Test
    fun `comparateur`() {
        assertEquals(5, calc.comparer(course).size)
    }

    @Test
    fun `mode inconnu`() {
        assertFailsWith<IllegalArgumentException> { calc.calculer(course, "LUXE") }
    }

    @Test
    fun `BUG ACTUEL - la facture en heure de pointe ne correspond pas au prix annonce`() {
        val annonce = calc.calculer(course, "POINTE")
        val facture = ServiceFacturation().facturer(course, "POINTE")
        // Après correction : facture == annonce (27.0).
        assertEquals(27.0, annonce)
        assertEquals(25.2, facture)
    }
}
