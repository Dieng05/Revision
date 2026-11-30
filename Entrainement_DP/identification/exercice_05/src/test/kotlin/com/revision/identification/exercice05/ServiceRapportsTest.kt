package com.revision.identification.exercice05

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Tests de CARACTÉRISATION — à adapter à votre API, comportement identique. */
class ServiceRapportsTest {

    private val finance = Utilisateur("moussa", setOf("FINANCE"))
    private val stagiaire = Utilisateur("leo", setOf("STAGIAIRE"))

    @BeforeTest
    fun reset() { ConnexionEntrepot.connexionsOuvertes = 0 }

    @Test
    fun `le deuxieme appel identique ne touche pas l'entrepot`() {
        val service = ServiceRapports(finance)
        service.genererRapport(2025, "NORD")
        service.genererRapport(2025, "NORD")
        assertEquals(1, service.nbRequetesEntrepot)
    }

    @Test
    fun `un stagiaire est refuse`() {
        assertFailsWith<SecurityException> { ServiceRapports(stagiaire).genererRapport(2025, "NORD") }
    }

    @Test
    fun `le siege est reserve a la direction`() {
        assertFailsWith<SecurityException> { ServiceRapports(finance).genererRapport(2025, "SIEGE") }
    }

    @Test
    fun `DEFAUT ACTUEL - la connexion est ouverte meme sans rapport`() {
        ServiceRapports(stagiaire)
        assertEquals(1, ConnexionEntrepot.connexionsOuvertes) // après refactorisation : 0
    }

    @Test
    fun `le controleur affiche le rapport`() {
        val texte = ControleurRapports(ServiceRapports(finance)).afficher(2025, "SUD")
        assertEquals("SUD 2025 : 25411000 € (2541 ventes)", texte)
    }
}
