package com.revision.prototype.exercice1

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotSame

class TestPrototype {

    @Test
    fun `la copie d'un cercle a les memes attributs`() {
        val original = Cercle(10, 20, "rouge", 5.0)

        val copie = original.cloner() as Cercle

        assertEquals(5.0, copie.rayon)
        assertEquals("rouge", copie.couleur)
        assertEquals(10, copie.x)
        assertEquals(20, copie.y)
    }

    @Test
    fun `la copie est un objet different`() {
        val original = Cercle(10, 20, "rouge", 5.0)

        val copie = original.cloner()

        assertNotSame(original, copie)
    }

    @Test
    fun `modifier la copie ne modifie pas l'original`() {
        val original = Cercle(10, 20, "rouge", 5.0)
        val copie = original.cloner()

        copie.couleur = "bleu"
        copie.x = 99
        copie.y = 99

        assertEquals("rouge", original.couleur)
        assertEquals(10, original.x)
        assertEquals(20, original.y)
    }

    @Test
    fun `cloner une liste de formes sans test de type`() {
        val formes: List<Forme> = listOf(
            Cercle(0, 0, "rouge", 1.0),
            Rectangle(0, 0, "bleu", 3.0, 4.0),
            Triangle(0, 0, "vert", 3.0, 4.0, 5.0)
        )

        val copies = formes.map { it.cloner() }

        assertIs<Cercle>(copies[0])
        assertIs<Rectangle>(copies[1])
        assertIs<Triangle>(copies[2])
        for (i in formes.indices) {
            assertNotSame(formes[i], copies[i])
            assertEquals(formes[i].aire(), copies[i].aire())
        }
        assertEquals(12.0, copies[1].aire())
        assertEquals(6.0, copies[2].aire())
    }
}
