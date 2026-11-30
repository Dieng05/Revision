package com.revision.identification.exercice04.externe

/*
 * ============================================================
 *  BIBLIOTHÈQUES EXTERNES — VOUS N'AVEZ PAS LE DROIT DE LES MODIFIER.
 *  (fournies en .jar par les prestataires ; simulées ici)
 * ============================================================
 */

/** Prestataire carte bancaire international. Montants en CENTIMES, devise ISO. */
class CardPayClient(private val apiKey: String) {
    val historique = mutableListOf<String>()

    /** Retourne une map : "status" -> "succeeded" | "failed", "id" -> identifiant de transaction. */
    fun charge(amountCents: Long, currency: String, cardToken: String): Map<String, String> {
        if (cardToken.startsWith("tok_refuse")) return mapOf("status" to "failed", "id" to "")
        val id = "ch_${historique.size + 1}"
        historique.add("$id;$amountCents;$currency")
        return mapOf("status" to "succeeded", "id" to id)
    }

    fun refund(chargeId: String): Boolean = historique.any { it.startsWith("$chargeId;") }
}

/** Ancienne passerelle bancaire : tout passe en XML, montant avec virgule, EUR uniquement. */
class LegacyBankGateway {
    private var compteur = 0

    /** Exemple d'entrée : <paiement><iban>FR76...</iban><montant>12,50</montant></paiement> */
    fun doPayment(xml: String): String {
        val iban = Regex("<iban>(.*?)</iban>").find(xml)?.groupValues?.get(1)
            ?: return "<reponse><code>99</code></reponse>"
        if (!iban.startsWith("FR")) return "<reponse><code>12</code></reponse>"
        compteur++
        return "<reponse><code>00</code><ref>LBG$compteur</ref></reponse>"
    }

    fun cancel(xml: String): String = "<reponse><code>00</code></reponse>"
}

/** Mobile money (Afrique de l'Ouest). Montants ENTIERS en FCFA. Codes retour numériques. */
class MobileMoneyApi {
    val transactions = mutableMapOf<Int, Int>()
    private var prochain = 1000

    /** Retourne un code : >0 = numéro de transaction, -1 = solde insuffisant, -2 = numéro invalide. */
    fun initierPaiement(numeroTelephone: String, montantFcfa: Int): Int {
        if (!numeroTelephone.matches(Regex("\\+22[15]\\d{8,10}"))) return -2
        if (montantFcfa > 500_000) return -1
        val t = prochain++
        transactions[t] = montantFcfa
        return t
    }

    fun annuler(transaction: Int): Int = if (transactions.remove(transaction) != null) 0 else -3
}
