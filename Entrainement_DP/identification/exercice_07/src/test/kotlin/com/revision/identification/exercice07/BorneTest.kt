package com.revision.identification.exercice07

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tests de CARACTÉRISATION : ils figent le comportement actuel, défauts compris.
 * Après refactorisation, les résultats attendus doivent rester IDENTIQUES,
 * sauf pour les tests marqués BUG ACTUEL / DEFAUT ACTUEL, à inverser.
 */
class BorneTest {

    @Test
    fun `reserver puis brancher avec le meme badge`() {
        val borne = Borne("B1")
        assertEquals("OK", borne.reserver("alice"))
        assertEquals("BLEU", borne.couleurVoyant())
        assertEquals("Charge demarree", borne.brancher("alice"))
        assertEquals(EtatBorne.EN_CHARGE, borne.etat)
    }

    @Test
    fun `un autre badge ne peut pas utiliser une borne reservee`() {
        val borne = Borne("B1")
        borne.reserver("alice")
        assertEquals("Reservee par un autre badge", borne.brancher("bob"))
    }

    @Test
    fun `facturation en fin de charge`() {
        val borne = Borne("B1", tarifKwh = 0.40)
        borne.brancher("alice")
        borne.ajouterEnergie(10.0)
        borne.ajouterEnergie(2.5)
        assertEquals("Facture : 5.00 EUR", borne.debrancher())
        assertEquals("VERT", borne.couleurVoyant())
    }

    @Test
    fun `maintenance impossible pendant une charge`() {
        val borne = Borne("B1")
        borne.brancher("alice")
        assertEquals("Impossible : borne occupee", borne.mettreEnMaintenance())
    }

    @Test
    fun `BUG ACTUEL - on peut reserver une borne en panne`() {
        val borne = Borne("B1")
        borne.signalerPanne()
        // Comportement attendu après correction : "Borne en panne", et l'état reste EN_PANNE.
        assertEquals("OK", borne.reserver("alice"))
        assertEquals(EtatBorne.RESERVEE, borne.etat)
    }

    @Test
    fun `DEFAUT ACTUEL - une panne pendant la charge fait perdre l'energie delivree`() {
        val borne = Borne("B1")
        borne.brancher("alice")
        borne.ajouterEnergie(8.0)
        borne.signalerPanne()
        // Après correction : la charge interrompue doit être facturée (8 kWh) et journalisée.
        assertEquals(0.0, borne.kwhConsommes)
    }
}
