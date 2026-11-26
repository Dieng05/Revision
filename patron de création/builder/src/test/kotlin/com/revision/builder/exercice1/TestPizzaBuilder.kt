package com.revision.builder.exercice1

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TestPizzaBuilder {

    @Test
    fun `margherita construite par le directeur`() {
        val pizza = Directeur(PizzaBuilderConcret()).construireMargherita()

        assertEquals(Taille.MOYENNE, pizza.taille)
        assertEquals(Pate.FINE, pizza.pate)
        assertEquals(Sauce.TOMATE, pizza.sauce)
        assertEquals(listOf("fromage"), pizza.garnitures)
        assertEquals(11.5, pizza.prix())
    }

    @Test
    fun `grande pizza avec quatre garnitures`() {
        val pizza = PizzaBuilderConcret()
            .taille(Taille.GRANDE)
            .pate(Pate.EPAISSE)
            .sauce(Sauce.CREME)
            .ajouterGarniture("fromage")
            .ajouterGarniture("jambon")
            .ajouterGarniture("champignons")
            .ajouterGarniture("olives")
            .construire()

        assertEquals(4, pizza.garnitures.size)
        assertEquals(12.0 + 4 * 1.5, pizza.prix())
    }

    @Test
    fun `pizza sans garniture a le prix de base`() {
        val pizza = PizzaBuilderConcret()
            .taille(Taille.PETITE)
            .pate(Pate.FINE)
            .sauce(Sauce.TOMATE)
            .construire()

        assertTrue(pizza.garnitures.isEmpty())
        assertEquals(Taille.PETITE.prixBase, pizza.prix())
    }

    @Test
    fun `pizza sans sauce leve une exception`() {
        assertThrows<IllegalStateException> {
            PizzaBuilderConcret()
                .taille(Taille.MOYENNE)
                .pate(Pate.FINE)
                .construire()
        }
    }
}
