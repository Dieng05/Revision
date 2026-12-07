package com.revision.conception.exercice01

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * VOS tests (partie 5 du README). Structure Arrange / Act / Assert.
 * Exemple à compléter puis à dupliquer :
 */
class MesTestsTest {

    @Test
    fun `exemple - un livre rendu le jour meme ne coute rien`() {
        // Arrange
        val media = Mediatheque()
        media.ajouter(Livre("L1", "Titre", "Auteur"))
        val adherent = Adherent("A1", "Fatou", Abonnement.STANDARD)
        val jour = LocalDate.of(2026, 3, 2)
        media.emprunter(adherent, "L1", jour)
        // Act
        val penalite = media.rendre("L1", jour)
        // Assert
        assertEquals(0.0, penalite, 0.001)
    }

    // TODO : écrivez ici vos 5 tests
}
