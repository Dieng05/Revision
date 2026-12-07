package com.revision.conception.exercice01

import java.time.LocalDate

/*
 * SQUELETTE : les signatures sont imposées pour que les tests compilent.
 * Remplacez chaque TODO(...) par votre code.
 *
 * Règles :
 *  - pas de boucle for/while : seulement filter, map, any, all, none, firstOrNull, sumOf...
 *  - pas d'héritage de classe (open class) : interfaces + composition
 *  - aucun "is Livre" / "is Dvd" / "when" sur le type concret dans Mediatheque
 *  - les erreurs passent par require (argument faux) et check (état interdit)
 */

enum class Abonnement(val maxEmprunts: Int, val dureeJours: Int) {
    DECOUVERTE(2, 14),
    STANDARD(5, 21),
    PREMIUM(10, 30)
}

/** Tout ce qui est dans le catalogue. */
interface Document {
    val code: String
    val titre: String
}

/** Seuls certains documents peuvent sortir de la médiathèque. */
interface Empruntable : Document {
    fun dureeMaxJours(abonnement: Abonnement): Int
    fun penaliteParJour(): Double
}

data class Livre(override val code: String, override val titre: String, val auteur: String) : Empruntable {
    // TODO 1 : bloc init — code et titre non vides ("code vide", "titre vide")

    override fun dureeMaxJours(abonnement: Abonnement): Int = TODO("durée de l'abonnement")
    override fun penaliteParJour(): Double = TODO("0,20 € par jour")
}

data class Dvd(override val code: String, override val titre: String, val dureeMinutes: Int) : Empruntable {
    // TODO 2 : bloc init — code non vide, durée > 0

    override fun dureeMaxJours(abonnement: Abonnement): Int = TODO("7 jours maximum")
    override fun penaliteParJour(): Double = TODO("0,50 € par jour")
}

/** Consultation sur place : n'est PAS Empruntable. */
data class Magazine(override val code: String, override val titre: String, val numero: Int) : Document

/** L'abonnement est un attribut modifiable (composition) : pas de AdherentPremium. */
class Adherent(val id: String, val nom: String, var abonnement: Abonnement)

class Emprunt(
    val document: Empruntable,
    val adherent: Adherent,
    val debut: LocalDate,
    val retourPrevu: LocalDate
) {
    var retour: LocalDate? = null
        private set

    fun enCours(): Boolean = TODO()

    /** Vrai si l'emprunt est en cours ET qu'on a dépassé la date prévue. */
    fun estEnRetard(aujourdhui: LocalDate): Boolean = TODO()

    /** Nombre de jours après retourPrevu (jamais négatif). Indice : ChronoUnit.DAYS.between */
    fun joursDeRetard(dateRetour: LocalDate): Long = TODO()

    /** Enregistre la date de retour ; interdit si déjà clôturé (check). */
    fun cloturer(date: LocalDate) {
        TODO()
    }
}

class Mediatheque {
    private val catalogue = mutableListOf<Document>()
    private val emprunts = mutableListOf<Emprunt>()

    /** Refuse un code déjà présent : "code déjà utilisé : <code>". */
    fun ajouter(document: Document) {
        TODO()
    }

    fun chercher(code: String): Document? = TODO()

    fun empruntsEnCours(): List<Emprunt> = TODO()

    fun empruntsDe(adherent: Adherent): List<Emprunt> = TODO()

    /** Vrai si le document existe, est Empruntable et n'est pas déjà sorti. */
    fun estDisponible(code: String): Boolean = TODO()

    /** Moins d'emprunts en cours que le maximum de l'abonnement ET aucun retard. */
    fun peutEmprunter(adherent: Adherent, aujourdhui: LocalDate): Boolean = TODO()

    /**
     * - code inconnu                -> IllegalArgumentException "document inconnu : <code>"
     * - document non Empruntable    -> IllegalArgumentException "consultation sur place uniquement : <code>"
     * - déjà emprunté               -> IllegalStateException    "déjà emprunté : <code>"
     * - adhérent bloqué             -> IllegalStateException    "emprunt refusé pour <nom>"
     * La date de retour prévue est calculée UNE FOIS, ici.
     */
    fun emprunter(adherent: Adherent, code: String, aujourdhui: LocalDate): Emprunt = TODO()

    /** Clôture l'emprunt et renvoie la pénalité (jours de retard x pénalité du document). */
    fun rendre(code: String, aujourdhui: LocalDate): Double = TODO()

    fun enRetard(aujourdhui: LocalDate): List<Emprunt> = TODO()

    /** Documents empruntables et disponibles, triés par titre. */
    fun disponibles(): List<Empruntable> = TODO()

    /** Noms (sans doublon) des adhérents ayant au moins un retard. */
    fun adherentsEnRetard(aujourdhui: LocalDate): Set<String> = TODO()

    fun toutEstRendu(): Boolean = TODO()
}
