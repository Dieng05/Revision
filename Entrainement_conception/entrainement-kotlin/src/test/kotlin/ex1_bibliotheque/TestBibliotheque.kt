package ex1_bibliotheque

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class TestBibliotheque {

    private lateinit var bibliotheque: Bibliotheque

    // Avant chaque test : une bibliothèque neuve et vide
    @BeforeTest
    fun preparer() {
        bibliotheque = Bibliotheque()
    }

    // Test 1 : ajouter un livre → trouver le renvoie
    @Test
    fun `ajouter un livre puis trouver le renvoie`() {
        val livre = Livre("111", "Orwell", 1949, true)

        bibliotheque.ajouter(livre)

        assertSame(livre, bibliotheque.trouver("111"))
    }

    // Test 2 : ajouter deux livres avec le même ISBN → IllegalArgumentException
    @Test
    fun `ajouter deux livres avec le meme ISBN leve IllegalArgumentException`() {
        bibliotheque.ajouter(Livre("111", "Orwell", 1949, true))

        assertFailsWith<IllegalArgumentException> {
            bibliotheque.ajouter(Livre("111", "Herbert", 1965, true))
        }
    }

    // Test 3 : trouver un ISBN inconnu → null
    @Test
    fun `trouver un ISBN inconnu renvoie null`() {
        bibliotheque.ajouter(Livre("111", "Orwell", 1949, true))

        assertNull(bibliotheque.trouver("999"))
    }

    // Test 4 : emprunter un livre disponible → il devient indisponible
    @Test
    fun `emprunter un livre disponible le rend indisponible`() {
        val livre = Livre("111", "Orwell", 1949, true)
        bibliotheque.ajouter(livre)

        bibliotheque.emprunter("111")

        assertFalse(livre.disponible)
    }

    // Test 5 : emprunter un livre déjà emprunté → LivreDejaEmpruntException
    @Test
    fun `emprunter un livre deja emprunte leve LivreDejaEmpruntException`() {
        bibliotheque.ajouter(Livre("111", "Orwell", 1949, true))
        bibliotheque.emprunter("111")

        assertFailsWith<LivreDejaEmpruntException> {
            bibliotheque.emprunter("111")
        }
    }

    // Test 6 : emprunter un ISBN inconnu → LivreIntrouvableException
    @Test
    fun `emprunter un ISBN inconnu leve LivreIntrouvableException`() {
        assertFailsWith<LivreIntrouvableException> {
            bibliotheque.emprunter("999")
        }
    }

    // Test 7 : rendre un livre emprunté → il redevient disponible
    @Test
    fun `rendre un livre emprunte le rend disponible`() {

        val livre = Livre("111", "Orwell", 1949, true)
        bibliotheque.ajouter(livre)
        bibliotheque.emprunter("111")

        bibliotheque.rendre("111")

        assertTrue(livre.disponible)
    }

    // Test 8 : rendre un livre déjà disponible → IllegalStateException
    @Test
    fun `rendre un livre deja disponible leve IllegalStateException`() {
        bibliotheque.ajouter(Livre("111", "Orwell", 1949, true))

        assertFailsWith<IllegalStateException> {
            bibliotheque.rendre("111")
        }
    }

    // Test 9 : livresDe("HERBERT") trouve les livres de « Herbert » (insensible à la casse)
    @Test
    fun `livresDe en majuscules trouve les livres de Herbert`() {
        val dune = Livre("111", "Herbert", 1965, true)
        val messie = Livre("222", "Herbert", 1969, true)
        bibliotheque.ajouter(dune)
        bibliotheque.ajouter(messie)
        bibliotheque.ajouter(Livre("333", "Orwell", 1949, true))

        assertEquals(listOf(dune, messie), bibliotheque.livresDe("HERBERT"))
    }

    // Test 10 : disponible() est trié par année et exclut les livres empruntés
    @Test
    fun `disponible est trie par annee et exclut les livres empruntes`() {
        val dune = Livre("111", "Herbert", 1965, true)
        val orwell = Livre("222", "Orwell", 1949, true)
        val fondation = Livre("333", "Asimov", 1951, true)
        bibliotheque.ajouter(dune)
        bibliotheque.ajouter(orwell)
        bibliotheque.ajouter(fondation)
        bibliotheque.emprunter("333")

        assertEquals(listOf(orwell, dune), bibliotheque.disponible())
    }

    // Test 11 (bonus) : nombresEmprunts() après 2 emprunts et 1 retour = 1
    @Test
    fun `nombresEmprunts apres 2 emprunts et 1 retour vaut 1`() {
        bibliotheque.ajouter(Livre("111", "Orwell", 1949, true))
        bibliotheque.ajouter(Livre("222", "Herbert", 1965, true))
        bibliotheque.emprunter("111")
        bibliotheque.emprunter("222")

        bibliotheque.rendre("111")

        assertEquals(1, bibliotheque.nombresEmprunts())
    }
}
