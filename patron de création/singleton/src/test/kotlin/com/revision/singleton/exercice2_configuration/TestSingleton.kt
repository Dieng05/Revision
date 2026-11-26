package com.revision.singleton.exercice2_configuration

import com.revision.singleton.exercice2_configuration.diagramme.GestionnaireConfiguration
import org.junit.Test
import org.junit.jupiter.api.BeforeEach
import kotlin.test.assertSame
import kotlin.test.assertTrue


class TestSingleton {

    @BeforeEach
    fun setUp(){
        GestionnaireConfiguration.getInstance().reinitialiser()
    }

    @Test
    fun testSingleton(){
        val instance1 = GestionnaireConfiguration.getInstance()
        val instance2 = GestionnaireConfiguration.getInstance()
        assert(instance1 === instance2)
        assertSame(instance1, instance2)
    }
}