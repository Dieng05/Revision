package com.revision.identification.exercice11

import java.time.LocalDate
import java.time.Period

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 *
 * Un contrat d'assurance auto, créé avec un constructeur de 11 paramètres.
 * Toutes les propriétés sont modifiables, et aucune règle métier n'est vérifiée.
 */
class ContratAuto(
    var numero: String,
    var titulaire: String,
    var dateNaissance: LocalDate,
    var immatriculation: String,
    var formule: String,               // "TIERS", "INTERMEDIAIRE", "TOUS_RISQUES"
    var franchise: Int,
    var brisDeGlace: Boolean,
    var assistance: Boolean,
    var vol: Boolean,
    var conducteurSecondaire: String? = null,
    var bonusMalus: Double = 1.0
) {
    fun age(aujourdhui: LocalDate): Int = Period.between(dateNaissance, aujourdhui).years

    fun primeAnnuelle(aujourdhui: LocalDate): Double {
        var prime = when (formule) {
            "TIERS" -> 300.0
            "INTERMEDIAIRE" -> 450.0
            "TOUS_RISQUES" -> 700.0
            else -> throw IllegalStateException("Formule inconnue")
        }
        prime *= bonusMalus
        if (age(aujourdhui) < 25) prime *= 1.5
        if (brisDeGlace) prime += 40
        if (assistance) prime += 25
        if (vol) prime += 60
        return prime
    }

    /** Texte des "conditions particulières" envoyé au client. Recalcule tout à sa façon. */
    fun conditionsParticulieres(): String {
        val sb = StringBuilder()
        sb.append("Contrat $numero - $titulaire\n")
        sb.append("Vehicule : $immatriculation\n")
        sb.append("Formule : $formule (franchise $franchise EUR)\n")
        if (brisDeGlace) sb.append("Option : bris de glace\n")
        if (assistance) sb.append("Option : assistance 0 km\n")
        if (vol) sb.append("Option : vol\n")
        if (conducteurSecondaire != null) sb.append("Conducteur secondaire : $conducteurSecondaire\n")
        return sb.toString()
    }
}

class FabriqueContrats {

    /** Offre "jeune conducteur" : formule intermédiaire + assistance, SANS bris de glace. */
    fun contratJeuneConducteur(numero: String, nom: String, naissance: LocalDate, immat: String) =
        ContratAuto(numero, nom, naissance, immat, "INTERMEDIAIRE", 500, true, false, false)

    /** Offre "sérénité" : tous risques + toutes les options. */
    fun contratSerenite(numero: String, nom: String, naissance: LocalDate, immat: String) =
        ContratAuto(numero, nom, naissance, immat, "TOUS_RISQUES", 300, true, true, true)
}
