package com.revision.conception.exercice02

import com.revision.conception.exercice02.Argent.Companion.euros
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** ÉTAPE 1 — Types valeur : Argent (centimes, jamais de Double) et Sku. */
class Etape1ArgentTest {

    @Test
    fun `affichage en euros avec deux chiffres apres la virgule`() {
        assertEquals("19,99 €", euros(19, 99).toString())
        assertEquals("0,05 €", Argent(5).toString())
        assertEquals("3,00 €", euros(3).toString())
    }

    @Test
    fun `operateurs plus et fois`() {
        assertEquals(euros(4, 10), euros(2, 90) + euros(1, 20))
        assertEquals(euros(8, 70), euros(2, 90) * 3)
    }

    @Test
    fun `une soustraction ne descend jamais sous zero`() {
        assertEquals(Argent.ZERO, euros(1) - euros(3))
        assertEquals(euros(0, 50), euros(2) - euros(1, 50))
    }

    @Test
    fun `pourcentage arrondi au centime inferieur`() {
        assertEquals(Argent(299), euros(19, 99).pourcentage(15))   // 299,85 -> 299
    }

    @Test
    fun `un montant negatif est refuse`() {
        val e = assertFailsWith<IllegalArgumentException> { Argent(-1) }
        assertEquals("montant négatif : -1", e.message)
        assertFailsWith<IllegalArgumentException> { euros(1) * -2 }
    }

    @Test
    fun `les montants se comparent`() {
        assertTrue(euros(10) > euros(9, 99))
        assertEquals(euros(5), maxOf(euros(2), euros(5), euros(4)))
    }

    @Test
    fun `somme d une liste de montants, vide comprise`() {
        assertEquals(euros(6), listOf(euros(1), euros(2), euros(3)).somme())
        assertEquals(Argent.ZERO, emptyList<Argent>().somme())
    }

    @Test
    fun `un sku a le format AAA-999`() {
        assertEquals("RIZ-001", Sku("RIZ-001").valeur)
        val e = assertFailsWith<IllegalArgumentException> { Sku("riz-1") }
        assertEquals("sku invalide : riz-1", e.message)
    }
}
