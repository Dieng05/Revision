package com.revision.identification.exercice12

import java.util.Locale
import kotlin.math.roundToLong

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 *
 * Génération des documents commerciaux (facture, bon de livraison, relance)
 * selon le pays de la filiale. Chaque générateur contient son propre `when (pays)`.
 */
private fun eur(x: Double) = String.format(Locale.ROOT, "%.2f EUR", x)
private fun fcfa(x: Double) = "${x.roundToLong()} FCFA"

class GenerateurFacture {
    fun generer(pays: String, client: String, montantHT: Double): String = when (pays) {
        "FR" -> "FACTURE | SIRET 123 456 789 | $client | TTC ${eur(montantHT * 1.20)}"
        "SN" -> "FACTURE | NINEA 0045678 | $client | TTC ${fcfa(montantHT * 655.957 * 1.18)}"
        else -> throw IllegalArgumentException("Pays inconnu : $pays")
    }
}

class GenerateurBonLivraison {
    fun generer(pays: String, client: String, colis: Int): String = when (pays) {
        "FR" -> "BON DE LIVRAISON | $client | $colis colis | transporteur Colissimo"
        "SN" -> "BON DE LIVRAISON | $client | $colis colis | transporteur DakarExpress"
        else -> throw IllegalArgumentException("Pays inconnu : $pays")
    }
}

class GenerateurRelance {
    fun generer(pays: String, client: String, montantHT: Double): String = when (pays) {
        "FR" -> "RELANCE J+30 | $client | du ${eur(montantHT * 1.20)}"
        // Copié depuis FR : le taux de TVA n'a pas été changé.
        "SN" -> "RELANCE J+45 | $client | du ${fcfa(montantHT * 655.957 * 1.20)}"
        else -> throw IllegalArgumentException("Pays inconnu : $pays")
    }
}

class ServiceVente {
    private val factures = GenerateurFacture()
    private val bons = GenerateurBonLivraison()
    private val relances = GenerateurRelance()

    /**
     * Le pays est passé pour CHAQUE document.
     * Rien n'empêche l'appelant de mélanger les pays.
     */
    fun dossier(paysFacture: String, paysBon: String, paysRelance: String,
                client: String, montantHT: Double, colis: Int): List<String> = listOf(
        factures.generer(paysFacture, client, montantHT),
        bons.generer(paysBon, client, colis),
        relances.generer(paysRelance, client, montantHT)
    )
}
