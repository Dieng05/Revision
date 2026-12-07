package com.revision.conception.exercice02

import com.revision.conception.exercice02.Donnees.JUS
import com.revision.conception.exercice02.Donnees.LAIT
import com.revision.conception.exercice02.Donnees.RIZ
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** ÉTAPE 6 — Rapports : groupBy, mapValues, sortedWith, count… */
class Etape6RapportTest {

    private val inventaire = InventaireMemoire(mapOf(RIZ.sku to 100, LAIT.sku to 100, JUS.sku to 100))
    private val caisse = Caisse(Promotion { Argent.ZERO }, LivraisonStandard())

    private fun commande(id: String, panier: Panier) = Commande(id, panier, caisse, inventaire)

    private fun Commande.payee(): Commande {
        valider()
        payer(assertIs<EtatCommande.Validee>(etat).ticket.total)
        return this
    }

    private val commandes = listOf(
        commande("C1", Panier.vide().ajouter(RIZ, 2).ajouter(LAIT, 1)).payee(),
        commande("C2", Panier.vide().ajouter(LAIT, 3).ajouter(JUS, 2)).payee().apply { expedier("SN-2") },
        commande("C3", Panier.vide().ajouter(RIZ, 1)).apply { valider(); annuler("rupture") },
        commande("C4", Panier.vide().ajouter(JUS, 1)).apply { valider() }      // pas encaissée
    )

    @Test
    fun `chiffre d affaires par categorie, commandes encaissees seulement`() {
        assertEquals(
            mapOf(Categorie.EPICERIE to Argent(1700), Categorie.FRAIS to Argent(480), Categorie.BOISSON to Argent(300)),
            Rapport.chiffreParCategorie(commandes)
        )
    }

    @Test
    fun `top produits par quantite puis par nom`() {
        assertEquals(listOf("Lait frais" to 4, "Jus de bissap" to 2), Rapport.topProduits(commandes, 2))
    }

    @Test
    fun `taux d annulation`() {
        assertEquals(0.25, Rapport.tauxAnnulation(commandes), 0.0001)
        assertEquals(0.0, Rapport.tauxAnnulation(emptyList()), 0.0001)
    }
}
