package com.revision.identification.exercice07

import java.util.Locale

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 *
 * Une borne de recharge pour véhicules électriques.
 * Chaque méthode publique contient son propre `when (etat)`.
 */
enum class EtatBorne { DISPONIBLE, RESERVEE, EN_CHARGE, EN_PANNE, MAINTENANCE }

class Borne(val id: String, val tarifKwh: Double = 0.40) {

    /** Le setter est public : n'importe quel code peut forcer l'état. */
    var etat: EtatBorne = EtatBorne.DISPONIBLE

    var badgeReservation: String? = null
    var badgeCharge: String? = null
    var kwhConsommes: Double = 0.0
    val journal = mutableListOf<String>()

    fun reserver(badge: String): String = when (etat) {
        EtatBorne.DISPONIBLE -> {
            badgeReservation = badge
            etat = EtatBorne.RESERVEE
            journal += "reservee par $badge"
            "OK"
        }
        EtatBorne.RESERVEE -> "Deja reservee"
        EtatBorne.EN_CHARGE -> "Charge en cours"
        // Copié-collé de DISPONIBLE lors d'un correctif urgent...
        EtatBorne.EN_PANNE -> {
            badgeReservation = badge
            etat = EtatBorne.RESERVEE
            "OK"
        }
        EtatBorne.MAINTENANCE -> "En maintenance"
    }

    fun annulerReservation(badge: String): String = when (etat) {
        EtatBorne.RESERVEE ->
            if (badge == badgeReservation) {
                badgeReservation = null
                etat = EtatBorne.DISPONIBLE
                journal += "reservation annulee par $badge"
                "OK"
            } else "Badge different"
        else -> "Aucune reservation"
    }

    fun brancher(badge: String): String = when (etat) {
        EtatBorne.DISPONIBLE -> demarrer(badge)
        EtatBorne.RESERVEE ->
            if (badge == badgeReservation) demarrer(badge) else "Reservee par un autre badge"
        EtatBorne.EN_CHARGE -> "Deja en charge"
        EtatBorne.EN_PANNE -> "Borne en panne"
        EtatBorne.MAINTENANCE -> "En maintenance"
    }

    private fun demarrer(badge: String): String {
        badgeReservation = null
        badgeCharge = badge
        kwhConsommes = 0.0
        etat = EtatBorne.EN_CHARGE
        journal += "charge demarree par $badge"
        return "Charge demarree"
    }

    fun ajouterEnergie(kwh: Double) {
        if (etat == EtatBorne.EN_CHARGE) kwhConsommes += kwh
    }

    fun debrancher(): String = when (etat) {
        EtatBorne.EN_CHARGE -> {
            val montant = kwhConsommes * tarifKwh
            journal += "charge terminee pour $badgeCharge"
            badgeCharge = null
            kwhConsommes = 0.0
            etat = EtatBorne.DISPONIBLE
            "Facture : " + String.format(Locale.ROOT, "%.2f", montant) + " EUR"
        }
        else -> "Aucune charge en cours"
    }

    /** Peut arriver depuis N'IMPORTE QUEL état. */
    fun signalerPanne(): String {
        // Si une charge était en cours, l'énergie déjà délivrée n'est jamais facturée.
        badgeCharge = null
        kwhConsommes = 0.0
        etat = EtatBorne.EN_PANNE
        journal += "panne"
        return "Panne enregistree"
    }

    fun mettreEnMaintenance(): String = when (etat) {
        EtatBorne.DISPONIBLE, EtatBorne.EN_PANNE -> {
            etat = EtatBorne.MAINTENANCE
            "OK"
        }
        else -> "Impossible : borne occupee"
    }

    fun reparer(): String = when (etat) {
        EtatBorne.EN_PANNE, EtatBorne.MAINTENANCE -> {
            etat = EtatBorne.DISPONIBLE
            journal += "reparee"
            "OK"
        }
        else -> "Rien a reparer"
    }

    /** Couleur du voyant lumineux en façade. */
    fun couleurVoyant(): String = when (etat) {
        EtatBorne.DISPONIBLE -> "VERT"
        EtatBorne.RESERVEE -> "BLEU"
        EtatBorne.EN_CHARGE -> "BLEU_CLIGNOTANT"
        EtatBorne.EN_PANNE -> "ROUGE"
        EtatBorne.MAINTENANCE -> "ORANGE"
    }
}
