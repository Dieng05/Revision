package com.revision.identification.exercice03

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 * Supervision de la chaîne du froid d'un entrepôt pharmaceutique.
 */

class TableauDeBord {
    val affichage = mutableMapOf<String, String>()
    fun afficherTemperature(zone: String, valeur: Double) { affichage[zone] = "$valeur °C" }
    fun afficherHumidite(zone: String, valeur: Double) { affichage["$zone-hum"] = "$valeur %" }
}

class Journal {
    val lignes = mutableListOf<String>()
    fun enregistrer(ligne: String) { lignes.add(ligne) }
}

class ServiceSms {
    val envoyes = mutableListOf<String>()
    var enPanne = false
    fun envoyer(numero: String, message: String) {
        if (enPanne) throw IllegalStateException("Passerelle SMS indisponible")
        envoyes.add("$numero:$message")
    }
}

class CapteurTemperature(
    val zone: String,
    private val tableau: TableauDeBord,
    private val journal: Journal,
    private val sms: ServiceSms
) {
    var temperature: Double = 5.0
        private set

    fun nouvelleMesure(valeur: Double) {
        temperature = valeur
        tableau.afficherTemperature(zone, valeur)
        sms.envoyerSiNecessaire(valeur)           // si le SMS plante, le journal n'est jamais écrit !
        journal.enregistrer("TEMP;$zone;$valeur")
    }

    private fun ServiceSms.envoyerSiNecessaire(valeur: Double) {
        if (valeur > 8.0 || valeur < 2.0) envoyer("+221770000000", "Alerte $zone : $valeur °C")
    }
}

class CapteurHumidite(
    val zone: String,
    private val tableau: TableauDeBord,
    private val journal: Journal
) {
    var humidite: Double = 50.0
        private set

    fun nouvelleMesure(valeur: Double) {
        humidite = valeur
        tableau.afficherHumidite(zone, valeur)
        journal.enregistrer("HUM;$zone;$valeur")
        // Le service qualité veut aussi un SMS au-delà de 70 %... il faudra modifier le constructeur.
    }
}
