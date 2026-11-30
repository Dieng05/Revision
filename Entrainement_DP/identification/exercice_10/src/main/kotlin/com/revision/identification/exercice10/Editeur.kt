package com.revision.identification.exercice10

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 *
 * Un petit éditeur de texte. Toutes les actions passent par une chaîne de caractères.
 * L'annulation se fait en sauvegardant une COPIE COMPLÈTE du texte avant chaque action.
 */
class Document {
    val texte = StringBuilder()
}

class Editeur {

    val document = Document()
    private val historique = mutableListOf<String>()

    /** action : "ECRIRE", "EFFACER", "MAJUSCULES", "REMPLACER", "COMPTER" */
    fun executer(action: String, argument: String = "") {
        historique += document.texte.toString()
        when (action) {
            "ECRIRE" -> document.texte.append(argument)
            "EFFACER" -> {
                val n = minOf(argument.toInt(), document.texte.length)
                document.texte.setLength(document.texte.length - n)
            }
            "MAJUSCULES" -> {
                val maj = document.texte.toString().uppercase()
                document.texte.setLength(0)
                document.texte.append(maj)
            }
            "REMPLACER" -> {
                val (ancien, nouveau) = argument.split("=>")
                val r = document.texte.toString().replace(ancien, nouveau)
                document.texte.setLength(0)
                document.texte.append(r)
            }
            "COMPTER" -> { /* affiche le nombre de mots : ne modifie rien */ }
            else -> throw IllegalArgumentException("Action inconnue : $action")
        }
    }

    fun annuler() {
        if (historique.isEmpty()) return
        val precedent = historique.removeAt(historique.size - 1)
        document.texte.setLength(0)
        document.texte.append(precedent)
    }

    // Pas de "rétablir" (redo).

    fun contenu(): String = document.texte.toString()
}

/** La barre d'outils et les raccourcis clavier recopient les mêmes chaînes. */
class BarreOutils(private val editeur: Editeur) {
    fun clicMajuscules() = editeur.executer("MAJUSCULES")
    fun clicRemplacer(ancien: String, nouveau: String) = editeur.executer("REMPLACER", "$ancien=>$nouveau")
    fun clicCompter() = editeur.executer("COMPTER")
}

class RaccourcisClavier(private val editeur: Editeur) {
    fun ctrlZ() = editeur.annuler()
    fun ctrlShiftU() = editeur.executer("MAJUSCULE") // faute de frappe : plante à l'exécution
    fun retourArriere() = editeur.executer("EFFACER", "1")
}
