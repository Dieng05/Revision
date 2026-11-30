package com.revision.identification.exercice02

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 */

enum class Categorie { REPAS, TRANSPORT, HOTEL, VOYAGE_INTERNATIONAL, MATERIEL, ALCOOL }

data class NoteDeFrais(
    val employe: String,
    val montant: Double,
    val categorie: Categorie,
    val justificatif: Boolean
)

sealed class Decision {
    data class Approuvee(val par: String) : Decision()
    data class Refusee(val par: String, val motif: String) : Decision()
}

class ServiceApprobation(
    /** Rôles absents aujourd'hui (congés, maladie...) : "MANAGER", "DIRECTEUR", "DAF", "PDG". */
    private val absents: Set<String> = emptySet()
) {
    val journal = mutableListOf<String>()

    fun traiter(note: NoteDeFrais): Decision {
        journal.add("Réception de la note de ${note.employe} (${note.montant} €)")

        // Contrôle conformité
        if (note.montant <= 0) {
            journal.add("Conformité : refus")
            return Decision.Refusee("CONFORMITE", "Montant invalide")
        }
        if (note.categorie == Categorie.ALCOOL) {
            journal.add("Conformité : refus")
            return Decision.Refusee("CONFORMITE", "Catégorie interdite")
        }
        if (!note.justificatif && note.montant > 25) {
            journal.add("Conformité : refus")
            return Decision.Refusee("CONFORMITE", "Justificatif manquant")
        }
        journal.add("Conformité : OK")

        // Manager
        if (note.montant <= 100 && !absents.contains("MANAGER")) {
            journal.add("Manager : approuvé")
            return Decision.Approuvee("MANAGER")
        }
        journal.add("Manager : transmis")

        // Directeur
        if (note.montant <= 1000 && !absents.contains("DIRECTEUR")) {
            if (note.categorie == Categorie.MATERIEL && note.montant > 500) {
                journal.add("Directeur : transmis (matériel > 500)")
            } else {
                journal.add("Directeur : approuvé")
                return Decision.Approuvee("DIRECTEUR")
            }
        } else {
            journal.add("Directeur : transmis")
        }

        // DAF
        if (note.montant <= 10000 && note.categorie != Categorie.VOYAGE_INTERNATIONAL && !absents.contains("DAF")) {
            journal.add("DAF : approuvé")
            return Decision.Approuvee("DAF")
        }
        journal.add("DAF : transmis")

        // PDG : dernier recours
        if (absents.contains("PDG")) {
            journal.add("PDG : absent, mise en attente")
            return Decision.Refusee("SYSTEME", "Aucun approbateur disponible")
        }
        if (note.montant > 50000) {
            journal.add("PDG : refusé")
            return Decision.Refusee("PDG", "Montant hors politique")
        }
        journal.add("PDG : approuvé")
        return Decision.Approuvee("PDG")
    }
}

/**
 * La filiale de Dakar n'a PAS de DAF et son manager peut aller jusqu'à 200 €.
 * Copier-coller de ServiceApprobation, "adapté".
 */
class ServiceApprobationDakar {
    fun traiter(note: NoteDeFrais): Decision {
        if (note.montant <= 0) return Decision.Refusee("CONFORMITE", "Montant invalide")
        if (note.categorie == Categorie.ALCOOL) return Decision.Refusee("CONFORMITE", "Catégorie interdite")
        if (!note.justificatif && note.montant > 25) return Decision.Refusee("CONFORMITE", "Justificatif manquant")
        if (note.montant <= 200) return Decision.Approuvee("MANAGER")
        if (note.montant <= 1000) return Decision.Approuvee("DIRECTEUR") // oubli : règle matériel > 500 !
        if (note.montant > 50000) return Decision.Refusee("PDG", "Montant hors politique")
        return Decision.Approuvee("PDG")
    }
}

/** Code client : il connaît la filiale... et donc la classe concrète à appeler. */
class PortailEmploye(private val filiale: String) {
    fun soumettre(note: NoteDeFrais): Decision = when (filiale) {
        "PARIS" -> ServiceApprobation().traiter(note)
        "DAKAR" -> ServiceApprobationDakar().traiter(note)
        else -> throw IllegalArgumentException("Filiale inconnue : $filiale")
    }
}
