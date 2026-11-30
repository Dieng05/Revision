package com.revision.identification.exercice04

import com.revision.identification.exercice04.externe.CardPayClient
import com.revision.identification.exercice04.externe.LegacyBankGateway
import com.revision.identification.exercice04.externe.MobileMoneyApi
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Tests de CARACTÉRISATION — à adapter à votre API, résultats identiques. */
class ServiceCommandeTest {

    private val carte = CardPayClient("cle_test")
    private val mobile = MobileMoneyApi()
    private val service = ServiceCommande(carte, LegacyBankGateway(), mobile)

    @Test
    fun `paiement carte en centimes`() {
        val r = service.payer(Client("Ana", "CARTE", "tok_ok"), BigDecimal("19.99"))
        assertTrue(r.succes)
        assertEquals("ch_1;1999;EUR", carte.historique.single())
    }

    @Test
    fun `virement refuse pour un IBAN non francais`() {
        val r = service.payer(Client("Bo", "VIREMENT", "DE89370400440532013000"), BigDecimal("10"))
        assertFalse(r.succes)
        assertEquals("Erreur banque 12", r.message)
    }

    @Test
    fun `mobile money convertit en FCFA`() {
        val r = service.payer(Client("Fatou", "MOBILE", "+221771234567"), BigDecimal("10"))
        assertTrue(r.succes)
        assertEquals(6560, mobile.transactions[r.reference.toInt()])
    }

    @Test
    fun `BUG ACTUEL - arrondi du module abonnement`() {
        ServiceAbonnement(carte).prelever("tok_ok", 19.99)
        assertEquals("ch_1;1998;EUR", carte.historique.single()) // 1 centime perdu ! à corriger
    }
}
