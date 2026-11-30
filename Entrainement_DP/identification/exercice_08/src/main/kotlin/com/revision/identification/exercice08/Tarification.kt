package com.revision.identification.exercice08

import kotlin.math.max
import kotlin.math.roundToLong

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 *
 * Calcul du prix d'une course de VTC.
 */
data class Course(
    val distanceKm: Double,
    val dureeMin: Int,
    val passagers: Int = 1,
    val versAeroport: Boolean = false
)

fun arrondir(x: Double): Double = (x * 100).roundToLong() / 100.0

class CalculateurPrix {

    /** mode : "STANDARD", "POINTE", "PARTAGE", "AEROPORT", "ABONNE" */
    fun calculer(course: Course, mode: String): Double {
        val standard = 2.0 + 1.10 * course.distanceKm + 0.25 * course.dureeMin
        return when (mode) {
            "STANDARD" -> arrondir(standard)
            "POINTE" -> arrondir(standard * 1.5)
            "PARTAGE" -> arrondir(standard * 0.7)
            "AEROPORT" -> if (course.versAeroport) 35.0 else arrondir(standard)
            "ABONNE" -> arrondir(max(5.0, standard * 0.85))
            else -> throw IllegalArgumentException("Mode inconnu : $mode")
        }
    }

    /** Affiche tous les prix pour que l'usager choisisse. */
    fun comparer(course: Course): Map<String, Double> =
        listOf("STANDARD", "POINTE", "PARTAGE", "AEROPORT", "ABONNE")
            .associateWith { calculer(course, it) }
}

/**
 * Le service de facturation a RECOPIÉ le calcul, car il devait ajouter le pourboire.
 * Le coefficient de pointe a été mal recopié.
 */
class ServiceFacturation {

    fun facturer(course: Course, mode: String, pourboire: Double = 0.0): Double {
        val standard = 2.0 + 1.10 * course.distanceKm + 0.25 * course.dureeMin
        val prix = when (mode) {
            "STANDARD" -> standard
            "POINTE" -> standard * 1.4
            "PARTAGE" -> standard * 0.7
            "AEROPORT" -> if (course.versAeroport) 35.0 else standard
            "ABONNE" -> max(5.0, standard * 0.85)
            else -> throw IllegalArgumentException("Mode inconnu : $mode")
        }
        return arrondir(prix + pourboire)
    }
}
