package com.revision.identification.exercice04

import com.revision.identification.exercice04.externe.CardPayClient
import com.revision.identification.exercice04.externe.LegacyBankGateway
import com.revision.identification.exercice04.externe.MobileMoneyApi
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 */

data class Client(val nom: String, val moyen: String, val identifiantPaiement: String)
// moyen = "CARTE" (identifiant = token), "VIREMENT" (identifiant = IBAN), "MOBILE" (identifiant = téléphone)

data class ResultatPaiement(val succes: Boolean, val reference: String, val message: String)

class ServiceCommande(
    private val carte: CardPayClient,
    private val banque: LegacyBankGateway,
    private val mobile: MobileMoneyApi
) {
    /** montant toujours exprimé en EUR dans notre domaine. 1 EUR = 655,957 FCFA. */
    fun payer(client: Client, montantEur: BigDecimal): ResultatPaiement {
        when (client.moyen) {
            "CARTE" -> {
                val cents = montantEur.multiply(BigDecimal(100)).setScale(0, RoundingMode.HALF_UP).toLong()
                val rep = carte.charge(cents, "EUR", client.identifiantPaiement)
                return if (rep["status"] == "succeeded") ResultatPaiement(true, rep["id"]!!, "OK")
                else ResultatPaiement(false, "", "Carte refusée")
            }
            "VIREMENT" -> {
                val montantTexte = montantEur.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')
                val xml = "<paiement><iban>${client.identifiantPaiement}</iban><montant>$montantTexte</montant></paiement>"
                val rep = banque.doPayment(xml)
                val code = Regex("<code>(.*?)</code>").find(rep)!!.groupValues[1]
                return if (code == "00") {
                    ResultatPaiement(true, Regex("<ref>(.*?)</ref>").find(rep)!!.groupValues[1], "OK")
                } else ResultatPaiement(false, "", "Erreur banque $code")
            }
            "MOBILE" -> {
                val fcfa = montantEur.multiply(BigDecimal("655.957")).setScale(0, RoundingMode.HALF_UP).toInt()
                val code = mobile.initierPaiement(client.identifiantPaiement, fcfa)
                return when {
                    code > 0 -> ResultatPaiement(true, code.toString(), "OK")
                    code == -1 -> ResultatPaiement(false, "", "Solde insuffisant")
                    else -> ResultatPaiement(false, "", "Numéro invalide")
                }
            }
            else -> throw IllegalArgumentException("Moyen inconnu : ${client.moyen}")
        }
    }

    /** Même when, mêmes conversions... dupliqués. */
    fun rembourser(client: Client, reference: String): Boolean = when (client.moyen) {
        "CARTE" -> carte.refund(reference)
        "VIREMENT" -> banque.cancel("<annulation><ref>$reference</ref></annulation>").contains("<code>00</code>")
        "MOBILE" -> mobile.annuler(reference.toInt()) == 0
        else -> throw IllegalArgumentException("Moyen inconnu : ${client.moyen}")
    }
}

/** Ailleurs dans le code : le module d'abonnements a RECOPIÉ la logique carte... */
class ServiceAbonnement(private val carte: CardPayClient) {
    fun prelever(token: String, montantEur: Double): Boolean {
        val cents = (montantEur * 100).toLong()   // bug d'arrondi : 19.99 * 100 = 1998.9999...
        return carte.charge(cents, "EUR", token)["status"] == "succeeded"
    }
}
