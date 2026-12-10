package ex1_bibliotheque

import org.junit.jupiter.api.Assertions.assertTrue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNotSame

class TestBibliotheque {



    @Test
     fun testAjouterUnLivre(){
         var bibliotheque = Bibliotheque()
         var livre = Livre("Niuui", "martin", 2021, true)
         bibliotheque.ajouter(livre)
         assertEquals(bibliotheque.trouver("Niuui"), livre)
     }

    @Test
    fun testAjouterDeuxLivreMemeIsbn(){
        var bibliotheque = Bibliotheque()
        var livre1 = Livre("Niuui", "martin", 2021, true)
        var livre2 = Livre("Niuui", "ema", 2021, true)
        bibliotheque.ajouter(livre1)
        bibliotheque.ajouter(livre2)
        assertEquals( bibliotheque.ajouter(livre1), bibliotheque.ajouter(livre2))
        assertEquals(bibliotheque.trouver("Niuui"), livre2)
    }

    @Test
    fun trouverIsbNull(){
        var bibliotheque = Bibliotheque()
        var livre = Livre("Niuui", "ema", 2021, true)
        var livreScherch = bibliotheque.trouver("Niuui14")
        assertNotSame(livreScherch, livre)
    }


}