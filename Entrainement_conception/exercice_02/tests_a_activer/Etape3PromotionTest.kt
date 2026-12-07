package com.revision.conception.exercice02

import com.revision.conception.exercice02.Argent.Companion.euros
import com.revision.conception.exercice02.Donnees.JUS
import com.revision.conception.exercice02.Donnees.LAIT
import com.revision.conception.exercice02.Donnees.RIZ
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** ÉTAPE 3 — Promotions COMPOSABLES, livraison et ticket de caisse. */
class Etape3PromotionTest {

    // riz x1 (8,50) + lait x4 (4,80) + jus x3 (4,50) = 17,80 € ; 10 500 g
    private val panier = Panier.vide().ajouter(RIZ).ajouter(LAIT, 4).ajouter(JUS, 3)

    private val frais10 = PourcentageCategorie(Categorie.FRAIS, 10)
    private val jus3pour2 = LotOffert(JUS.sku, taille = 3, offerts = 1)
    private val seuil = RemiseSeuil(seuil = euros(15), montant = euros(2))

    @Test
    fun `pourcentage sur une categorie`() {
        assertEquals(Argent(48), frais10.remise(panier))
    }

    @Test
    fun `lot offert compte les lots complets`() {
        assertEquals(euros(1, 50), jus3pour2.remise(panier))
        assertEquals(euros(3), jus3pour2.remise(panier.ajouter(JUS, 4)))   // 7 jus -> 2 lots
        assertEquals(Argent.ZERO, jus3pour2.remise(Panier.vide().ajouter(RIZ)))
    }

    @Test
    fun `remise a partir d un seuil`() {
        assertEquals(euros(2), seuil.remise(panier))
        assertEquals(Argent.ZERO, seuil.remise(Panier.vide().ajouter(LAIT)))
    }

    @Test
    fun `combinateurs cumul, meilleure et plafond`() {
        assertEquals(Argent(398), Cumul(frais10, jus3pour2, seuil).remise(panier))
        assertEquals(euros(2), Meilleure(frais10, jus3pour2, seuil).remise(panier))
        assertEquals(euros(3), Plafond(Cumul(frais10, jus3pour2, seuil), euros(3)).remise(panier))
        assertEquals(Argent.ZERO, Meilleure().remise(panier))
    }

    @Test
    fun `une promotion peut etre une simple lambda`() {
        val moitie = Promotion { p -> p.sousTotal.pourcentage(50) }
        assertEquals(euros(8, 90), moitie.remise(panier))
    }

    @Test
    fun `parametres de promotion invalides`() {
        assertFailsWith<IllegalArgumentException> { PourcentageCategorie(Categorie.FRAIS, 0) }
        assertFailsWith<IllegalArgumentException> { PourcentageCategorie(Categorie.FRAIS, 101) }
        assertFailsWith<IllegalArgumentException> { LotOffert(JUS.sku, taille = 3, offerts = 3) }
    }

    @Test
    fun `ticket avec livraison au kilo entame`() {
        val caisse = Caisse(Cumul(frais10, jus3pour2, seuil), LivraisonStandard())
        val ticket = caisse.ticket(panier)
        assertEquals(euros(17, 80), ticket.sousTotal)
        assertEquals(euros(3, 98), ticket.remise)
        assertEquals(euros(8, 49), ticket.livraison)    // 2,99 + 11 kg x 0,50
        assertEquals(euros(22, 31), ticket.total)
    }

    @Test
    fun `livraison gratuite a partir de 30 euros apres remise`() {
        val ticket = Caisse(Promotion { Argent.ZERO }, LivraisonStandard()).ticket(Panier.vide().ajouter(RIZ, 4))
        assertEquals(Argent.ZERO, ticket.livraison)
        assertEquals(euros(34), ticket.total)
    }

    @Test
    fun `la remise ne depasse jamais le sous-total`() {
        val gratuit = TarifLivraison { _, _ -> Argent.ZERO }
        val ticket = Caisse(Promotion { euros(100) }, gratuit).ticket(panier)
        assertEquals(panier.sousTotal, ticket.remise)
        assertEquals(Argent.ZERO, ticket.total)
    }
}
