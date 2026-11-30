package com.revision.identification.exercice03

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Tests de CARACTÉRISATION : ils montrent aussi le défaut actuel (dernier test). */
class EntrepotTest {

    @Test
    fun `une mesure normale met a jour le tableau et le journal`() {
        val tableau = TableauDeBord(); val journal = Journal(); val sms = ServiceSms()
        val capteur = CapteurTemperature("Z1", tableau, journal, sms)
        capteur.nouvelleMesure(4.0)
        assertEquals("4.0 °C", tableau.affichage["Z1"])
        assertEquals(listOf("TEMP;Z1;4.0"), journal.lignes)
        assertTrue(sms.envoyes.isEmpty())
    }

    @Test
    fun `une mesure hors plage envoie un SMS`() {
        val sms = ServiceSms()
        CapteurTemperature("Z2", TableauDeBord(), Journal(), sms).nouvelleMesure(9.5)
        assertEquals(1, sms.envoyes.size)
    }

    @Test
    fun `DEFAUT ACTUEL - une panne SMS empeche la journalisation`() {
        val journal = Journal(); val sms = ServiceSms().apply { enPanne = true }
        val capteur = CapteurTemperature("Z3", TableauDeBord(), journal, sms)
        assertFailsWith<IllegalStateException> { capteur.nouvelleMesure(12.0) }
        assertTrue(journal.lignes.isEmpty()) // après refactorisation, ce test doit être INVERSÉ
    }
}
