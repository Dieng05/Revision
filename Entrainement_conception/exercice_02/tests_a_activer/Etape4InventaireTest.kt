package com.revision.conception.exercice02

import com.revision.conception.exercice02.Donnees.HUILE
import com.revision.conception.exercice02.Donnees.JUS
import com.revision.conception.exercice02.Donnees.LAIT
import com.revision.conception.exercice02.Donnees.RIZ
import com.revision.conception.exercice02.Donnees.SAVON
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

/** ÉTAPE 4 — Resultat générique (sealed, covariant) et inventaire avec réservations. */
class Etape4InventaireTest {

    private lateinit var inventaire: InventaireMemoire

    @BeforeTest
    fun preparer() {
        inventaire = InventaireMemoire(mapOf(RIZ.sku to 5, HUILE.sku to 10, LAIT.sku to 2, JUS.sku to 0))
    }

    // ---------- Resultat ----------

    @Test
    fun `map et flatMap ne touchent pas un echec`() {
        val ok: Resultat<Int> = Resultat.Succes(2)
        val ko: Resultat<Int> = Resultat.Echec(listOf(Erreur.PanierVide))
        assertEquals(Resultat.Succes(20), ok.map { it * 10 })
        assertEquals(ko, ko.map { it * 10 })
        assertEquals(Resultat.Succes("2!"), ok.flatMap { Resultat.Succes("$it!") })
        assertEquals(20, ok.map { it * 10 }.valeurOuNull())
        assertNull(ko.valeurOuNull())
    }

    @Test
    fun `resultat est covariant et un echec convient a tout type`() {
        val r: Resultat<Any> = Resultat.Succes("texte")          // ne compile que si Resultat<out T>
        val e: Resultat<Produit> = Resultat.Echec(emptyList())   // ne compile que si Echec : Resultat<Nothing>
        assertIs<Resultat.Succes<Any>>(r)
        assertIs<Resultat.Echec>(e)
    }

    // ---------- Inventaire ----------

    @Test
    fun `une reservation diminue le disponible mais pas le physique`() {
        val r = inventaire.reserver(listOf(Ligne(RIZ, 2), Ligne(HUILE, 1)))
        val reservation = assertIs<Resultat.Succes<Reservation>>(r).valeur
        assertEquals(mapOf(RIZ.sku to 2, HUILE.sku to 1), reservation.quantites)
        assertEquals(3, inventaire.disponible(RIZ.sku))
        assertEquals(5, inventaire.physique(RIZ.sku))
    }

    @Test
    fun `tout ou rien et TOUTES les erreurs sont rapportees`() {
        val r = inventaire.reserver(listOf(Ligne(RIZ, 1), Ligne(LAIT, 3), Ligne(JUS, 1), Ligne(SAVON, 1)))
        val echec = assertIs<Resultat.Echec>(r)
        assertEquals(
            listOf(
                Erreur.StockInsuffisant(LAIT.sku, demande = 3, disponible = 2),
                Erreur.StockInsuffisant(JUS.sku, demande = 1, disponible = 0),
                Erreur.ProduitInconnu(SAVON.sku)
            ),
            echec.erreurs
        )
        assertEquals(5, inventaire.disponible(RIZ.sku))   // rien n'a été réservé
    }

    @Test
    fun `reserver une liste vide est un echec`() {
        assertEquals(Resultat.Echec(listOf(Erreur.PanierVide)), inventaire.reserver(emptyList()))
    }

    @Test
    fun `les identifiants de reservation se suivent`() {
        val a = inventaire.reserver(listOf(Ligne(RIZ, 1))).valeurOuNull()
        val b = inventaire.reserver(listOf(Ligne(RIZ, 1))).valeurOuNull()
        assertEquals(1, a?.id)
        assertEquals(2, b?.id)
    }

    @Test
    fun `liberer rend le stock, deux fois est une erreur`() {
        val reservation = inventaire.reserver(listOf(Ligne(LAIT, 2))).valeurOuNull()!!
        inventaire.liberer(reservation)
        assertEquals(2, inventaire.disponible(LAIT.sku))
        assertFailsWith<IllegalStateException> { inventaire.liberer(reservation) }
    }

    @Test
    fun `confirmer sort le stock physique`() {
        val reservation = inventaire.reserver(listOf(Ligne(RIZ, 2))).valeurOuNull()!!
        inventaire.confirmer(reservation)
        assertEquals(3, inventaire.physique(RIZ.sku))
        assertEquals(3, inventaire.disponible(RIZ.sku))
    }

    @Test
    fun `stock initial negatif refuse`() {
        assertFailsWith<IllegalArgumentException> { InventaireMemoire(mapOf(RIZ.sku to -1)) }
    }

    // ---------- Délégation (by) ----------

    @Test
    fun `l inventaire journalise delegue tout et journalise les reservations`() {
        val journal = mutableListOf<String>()
        val inv: Inventaire = InventaireJournalise(inventaire, journal)
        inv.reserver(listOf(Ligne(RIZ, 1)))
        inv.reserver(listOf(Ligne(JUS, 1)))
        assertEquals(listOf("reservation 1 acceptee", "reservation refusee : 1 erreur(s)"), journal)
        assertEquals(4, inv.disponible(RIZ.sku))          // délégué à la cible
    }
}
