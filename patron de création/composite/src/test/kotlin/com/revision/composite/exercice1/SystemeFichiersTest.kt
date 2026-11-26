package com.revision.composite.exercice1

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class SystemeFichiersTest {

    private lateinit var documents: Dossier
    private lateinit var photos: Dossier
    private lateinit var cv: Fichier
    private lateinit var plage: Fichier

    @BeforeEach
    fun preparer() {
        cv = Fichier("cv.pdf", 120)
        plage = Fichier("plage.jpg", 2000)

        photos = Dossier("Photos")
        photos.ajouter(plage)
        photos.ajouter(Fichier("montagne.jpg", 1500))
        photos.ajouter(Fichier("famille.jpg", 1800))

        documents = Dossier("Documents")
        documents.ajouter(cv)
        documents.ajouter(Fichier("lettre.docx", 30))
        documents.ajouter(photos)
    }

    @Test
    fun `la taille de Documents est la somme de ses fichiers et du sous-dossier Photos`() {
        val taille = documents.taille()

        assertEquals(120 + 30 + 2000 + 1500 + 1800, taille)
    }

    @Test
    fun `la taille d'un sous-dossier est la somme de ses fichiers`() {
        val taille = photos.taille()

        assertEquals(5300, taille)
    }

    @Test
    fun `taille s'appelle de la meme facon sur un fichier et sur un dossier`() {
        val elements: List<ElementSysteme> = listOf(cv, photos, documents)

        val tailles = elements.map { it.taille() }

        assertEquals(listOf(120, 5300, 5450), tailles)
    }

    @Test
    fun `l'affichage de l'arborescence est indente`() {
        val attendu = """
            Documents/
              cv.pdf (120 Ko)
              lettre.docx (30 Ko)
              Photos/
                plage.jpg (2000 Ko)
                montagne.jpg (1500 Ko)
                famille.jpg (1800 Ko)
        """.trimIndent()

        val affichage = documents.afficher(0)

        assertEquals(attendu, affichage)
    }

    @Test
    fun `un fichier affiche avec une indentation de 2 est decale de 4 espaces`() {
        val affichage = cv.afficher(2)

        assertEquals("    cv.pdf (120 Ko)", affichage)
    }

    @Test
    fun `retirer un fichier met a jour la taille du dossier`() {
        documents.retirer(cv)

        assertEquals(5450 - 120, documents.taille())
    }

    @Test
    fun `retirer un fichier d'un sous-dossier met a jour la taille du dossier parent`() {
        photos.retirer(plage)

        assertEquals(3300, photos.taille())
        assertEquals(5450 - 2000, documents.taille())
    }

    @Test
    fun `ajouter un fichier met a jour la taille du dossier`() {
        documents.ajouter(Fichier("notes.txt", 5))

        assertEquals(5455, documents.taille())
    }

    @Test
    fun `un dossier vide a une taille de 0`() {
        val vide = Dossier("Vide")

        assertEquals(0, vide.taille())
    }

    @Test
    fun `un dossier contenant seulement un dossier vide a une taille de 0`() {
        val parent = Dossier("Parent")
        parent.ajouter(Dossier("Vide"))

        assertEquals(0, parent.taille())
    }

    @Test
    fun `un fichier de taille negative est refuse`() {
        assertThrows<IllegalArgumentException> {
            Fichier("erreur.txt", -1)
        }
    }

    @Test
    fun `le nom d'un fichier et d'un dossier est renvoye par nom`() {
        assertEquals("cv.pdf", cv.nom())
        assertEquals("Documents", documents.nom())
    }
}
