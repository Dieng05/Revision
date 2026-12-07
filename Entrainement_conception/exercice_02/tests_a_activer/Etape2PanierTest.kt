package com.revision.conception.exercice02

import com.revision.conception.exercice02.Argent.Companion.euros
import com.revision.conception.exercice02.Donnees.HUILE
import com.revision.conception.exercice02.Donnees.LAIT
import com.revision.conception.exercice02.Donnees.RIZ
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** ÉTAPE 2 — Produit, Ligne et Panier IMMUABLE. */
class Etape2PanierTest {

    @Test
    fun `ajouter deux fois le meme produit fusionne les lignes`() {
        val panier = Panier.vide().ajouter(RIZ).ajouter(HUILE, 2).ajouter(RIZ, 2)
        assertEquals(2, panier.lignes.size)
        assertEquals(3, panier.quantiteDe(RIZ.sku))
        assertEquals(euros(31, 30), panier.sousTotal)        // 3 x 8,50 + 2 x 2,90
        assertEquals(17000, panier.poidsTotal)
    }

    @Test
    fun `le panier est immuable`() {
        val p1 = Panier.vide().ajouter(RIZ)
        val p2 = p1.ajouter(HUILE)
        assertEquals(1, p1.lignes.size)
        assertEquals(2, p2.lignes.size)
    }

    @Test
    fun `retirer un produit`() {
        val panier = Panier.vide().ajouter(RIZ).ajouter(LAIT, 3).retirer(RIZ.sku)
        assertEquals(0, panier.quantiteDe(RIZ.sku))
        assertEquals(euros(3, 60), panier.sousTotal)
    }

    @Test
    fun `panier vide`() {
        assertTrue(Panier.vide().estVide())
        assertFalse(Panier.vide().ajouter(LAIT).estVide())
        assertEquals(Argent.ZERO, Panier.vide().sousTotal)
    }

    @Test
    fun `quantites et produits invalides`() {
        assertFailsWith<IllegalArgumentException> { Panier.vide().ajouter(RIZ, 0) }
        assertFailsWith<IllegalArgumentException> { Ligne(RIZ, -1) }
        val e = assertFailsWith<IllegalArgumentException> {
            Produit(Sku("AAA-000"), " ", euros(1), Categorie.FRAIS, 10)
        }
        assertEquals("nom vide", e.message)
    }

    @Test
    fun `total et poids d une ligne`() {
        val ligne = Ligne(HUILE, 4)
        assertEquals(euros(11, 60), ligne.total)
        assertEquals(4000, ligne.poids)
    }
}
