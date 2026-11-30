package com.revision.identification.exercice06

import kotlin.test.Test
import kotlin.test.assertEquals

/** Tests de CARACTÉRISATION — à adapter à votre API. Les deux tests BUG doivent être corrigés. */
class ImporteursTest {

    @Test
    fun `import CSV avec un doublon et une ligne invalide`() {
        val registre = Registre()
        val csv = """
            date;libelle;montant
            05/01/2026;Loyer;-850,00
            05/01/2026;Loyer;-850,00
            pas;une;date
        """.trimIndent()
        assertEquals(RapportImport(1, 1, 1), ImporteurCsv(registre).importer(csv))
    }

    @Test
    fun `BUG ACTUEL - le JSON accepte les doublons`() {
        val registre = Registre()
        val json = """
            {"date":"2026-01-05","libelle":"Loyer","montant":-850.0}
            {"date":"2026-01-05","libelle":"Loyer","montant":-850.0}
        """.trimIndent()
        assertEquals(RapportImport(2, 0, 0), ImporteurJson(registre).importer(json)) // attendu après correction : (1, 0, 1)
    }

    @Test
    fun `BUG ACTUEL - le JSON accepte une date future`() {
        val json = """{"date":"2999-01-01","libelle":"Futur","montant":10.0}"""
        assertEquals(RapportImport(1, 0, 0), ImporteurJson(Registre()).importer(json)) // attendu : (0, 1, 0)
    }

    @Test
    fun `largeur fixe convertit les FCFA`() {
        val registre = Registre()
        val contenu = listOf(
            "ENTETE BANQUE UEMOA",
            "20260105" + "Salaire".padEnd(20) + "655957".padStart(12),
            "PIED 1 LIGNE"
        ).joinToString("\n")
        assertEquals(RapportImport(1, 0, 0), ImporteurLargeurFixe(registre).importer(contenu))
        assertEquals(1000.0, registre.operations.single().montantEur, 0.001)
    }
}
