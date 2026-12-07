package com.revision.conception.exercice02

import com.revision.conception.exercice02.Argent.Companion.euros
import com.revision.conception.exercice02.Donnees.HUILE
import com.revision.conception.exercice02.Donnees.LAIT
import com.revision.conception.exercice02.Donnees.RIZ
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

/** ÉTAPE 5 — Cycle de vie d'une commande (états sealed, transitions sûres). */
class Etape5CommandeTest {

    private lateinit var inventaire: InventaireMemoire
    private val caisse = Caisse(RemiseSeuil(euros(20), euros(2)), LivraisonStandard())

    // riz x2 + huile x2 = 22,80 € -> remise 2 € -> 20,80 € ; 12 kg -> 2,99 + 6,00 ; total 29,79 €
    private val panier = Panier.vide().ajouter(RIZ, 2).ajouter(HUILE, 2)
    private val total = euros(29, 79)

    private fun nouvelle(p: Panier = panier) = Commande("C1", p, caisse, inventaire)

    @BeforeTest
    fun preparer() {
        inventaire = InventaireMemoire(mapOf(RIZ.sku to 5, HUILE.sku to 10, LAIT.sku to 2))
    }

    @Test
    fun `cycle complet brouillon valide paye expedie`() {
        val c = nouvelle()
        assertEquals(EtatCommande.Brouillon, c.etat)

        val validee = assertIs<EtatCommande.Validee>(c.valider().valeurOuNull())
        assertEquals(total, validee.ticket.total)
        assertEquals(3, inventaire.disponible(RIZ.sku))

        assertIs<EtatCommande.Payee>(c.payer(total).valeurOuNull())

        val expediee = assertIs<EtatCommande.Expediee>(c.expedier("SN-123").valeurOuNull())
        assertEquals("SN-123", expediee.suivi)
        assertEquals(3, inventaire.physique(RIZ.sku))
    }

    @Test
    fun `valider un panier vide`() {
        val c = nouvelle(Panier.vide())
        assertEquals(Resultat.Echec(listOf(Erreur.PanierVide)), c.valider())
        assertEquals(EtatCommande.Brouillon, c.etat)
    }

    @Test
    fun `valider sans stock suffisant laisse la commande en brouillon`() {
        val c = nouvelle(Panier.vide().ajouter(LAIT, 3))
        val echec = assertIs<Resultat.Echec>(c.valider())
        assertEquals(listOf(Erreur.StockInsuffisant(LAIT.sku, 3, 2)), echec.erreurs)
        assertEquals(EtatCommande.Brouillon, c.etat)
    }

    @Test
    fun `payer un mauvais montant`() {
        val c = nouvelle()
        c.valider()
        assertEquals(
            Resultat.Echec(listOf(Erreur.MontantIncorrect(attendu = total, recu = euros(20)))),
            c.payer(euros(20))
        )
        assertIs<EtatCommande.Validee>(c.etat)
    }

    @Test
    fun `transitions interdites`() {
        val c = nouvelle()
        assertEquals(Resultat.Echec(listOf(Erreur.TransitionInterdite("Brouillon", "payer"))), c.payer(total))
        c.valider()
        assertEquals(Resultat.Echec(listOf(Erreur.TransitionInterdite("Validee", "valider"))), c.valider())
        assertEquals(Resultat.Echec(listOf(Erreur.TransitionInterdite("Validee", "expedier"))), c.expedier("X"))
    }

    @Test
    fun `annuler une commande payee rembourse et rend le stock`() {
        val c = nouvelle()
        c.valider()
        c.payer(total)
        val annulee = assertIs<EtatCommande.Annulee>(c.annuler("client absent").valeurOuNull())
        assertEquals(total, annulee.rembourse)
        assertEquals(5, inventaire.disponible(RIZ.sku))
    }

    @Test
    fun `annuler une commande validee rend le stock sans rembourser`() {
        val c = nouvelle()
        c.valider()
        val annulee = assertIs<EtatCommande.Annulee>(c.annuler("erreur").valeurOuNull())
        assertEquals(Argent.ZERO, annulee.rembourse)
        assertEquals(10, inventaire.disponible(HUILE.sku))
    }

    @Test
    fun `on n annule ni une commande expediee ni une commande deja annulee`() {
        val c = nouvelle()
        c.valider(); c.payer(total); c.expedier("SN-1")
        assertEquals(Resultat.Echec(listOf(Erreur.TransitionInterdite("Expediee", "annuler"))), c.annuler("trop tard"))

        val d = nouvelle()
        d.annuler("doublon")
        assertEquals(Resultat.Echec(listOf(Erreur.TransitionInterdite("Annulee", "annuler"))), d.annuler("encore"))
    }

    @Test
    fun `un numero de suivi vide est un argument invalide`() {
        val c = nouvelle()
        c.valider(); c.payer(total)
        assertFailsWith<IllegalArgumentException> { c.expedier("  ") }
    }
}
