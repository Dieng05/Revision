package com.revision.proxy.exercice1

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class TestProxy {

    @BeforeEach
    fun setUp() {
        ImageHauteDefinition.reinitialiserCompteur()
    }

    @Test
    fun `le proxy ne charge pas l'image avant afficher`() {
        val image = ProxyImage("image 1")

        assertEquals("image 1", image.nomFichier())
        assertEquals(0, ImageHauteDefinition.nombreChargements)
    }

    @Test
    fun `l'image est chargee une seule fois`() {
        val image = ProxyImage("image 1")

        image.afficher()
        image.afficher()

        assertEquals(1, ImageHauteDefinition.nombreChargements)
    }
}
