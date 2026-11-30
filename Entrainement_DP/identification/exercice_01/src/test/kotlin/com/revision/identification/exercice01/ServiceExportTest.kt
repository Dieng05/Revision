package com.revision.identification.exercice01

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * Tests de CARACTÉRISATION : ils figent le comportement actuel.
 * Après votre refactorisation, adaptez-les à votre nouvelle API :
 * les résultats attendus doivent rester IDENTIQUES.
 */
class ServiceExportTest {

    private val service = ServiceExport()

    @Test
    fun `compression seule`() {
        assertEquals("3a1b2c", service.exporter("aaabcc", compresser = true, chiffrer = false, base64 = false))
    }

    @Test
    fun `compression puis chiffrement`() {
        assertEquals("3d1e2f", service.exporter("aaabcc", compresser = true, chiffrer = true, base64 = false))
    }

    @Test
    fun `aller-retour complet`() {
        val exporte = service.exporter("bonjour", compresser = true, chiffrer = true, base64 = true)
        assertEquals("bonjour", service.importer(exporte, compresser = true, chiffrer = true, base64 = true))
    }

    @Test
    fun `l'ordre change le resultat`() {
        val normal = service.exporter("aab", compresser = true, chiffrer = true, base64 = true)
        val inverse = service.exporter("aab", compresser = true, chiffrer = true, base64 = true, ordreInverse = true)
        assertNotEquals(normal, inverse)
        assertEquals("aab", service.importer(inverse, compresser = true, chiffrer = true, base64 = true, ordreInverse = true))
    }
}
