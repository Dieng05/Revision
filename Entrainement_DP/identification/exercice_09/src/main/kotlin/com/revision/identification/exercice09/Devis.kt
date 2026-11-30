package com.revision.identification.exercice09

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 *
 * Un devis de rénovation est découpé en lots, eux-mêmes découpés en sous-lots.
 * La profondeur est figée à 3 niveaux : Projet > Lot > SousLot > Tache.
 */
data class Tache(val nom: String, val coutHT: Double, val jours: Int)

class SousLot(val nom: String) {
    val taches = mutableListOf<Tache>()
}

class Lot(val nom: String) {
    val taches = mutableListOf<Tache>()
    val sousLots = mutableListOf<SousLot>()
}

class Projet(val nom: String) {
    val lots = mutableListOf<Lot>()
}

class CalculDevis {

    fun coutTotal(projet: Projet): Double {
        var total = 0.0
        for (lot in projet.lots) {
            for (t in lot.taches) total += t.coutHT
            for (sl in lot.sousLots) {
                for (t in sl.taches) total += t.coutHT
            }
        }
        return total
    }

    /** Durée : toutes les tâches sont faites l'une après l'autre. */
    fun dureeTotale(projet: Projet): Int {
        var jours = 0
        for (lot in projet.lots) {
            for (t in lot.taches) jours += t.jours
            for (sl in lot.sousLots) {
                for (t in sl.taches) jours += t.jours
            }
        }
        return jours
    }

    /** Ajouté plus tard, par un stagiaire. */
    fun nombreTaches(projet: Projet): Int {
        var n = 0
        for (lot in projet.lots) n += lot.taches.size
        return n
    }

    fun afficher(projet: Projet): List<String> {
        val lignes = mutableListOf("Projet ${projet.nom}")
        for (lot in projet.lots) {
            lignes += "  Lot ${lot.nom}"
            for (t in lot.taches) lignes += "    - ${t.nom} : ${t.coutHT}"
            for (sl in lot.sousLots) {
                lignes += "    Sous-lot ${sl.nom}"
                for (t in sl.taches) lignes += "      - ${t.nom} : ${t.coutHT}"
            }
        }
        return lignes
    }
}
