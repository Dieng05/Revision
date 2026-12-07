package com.revision.conception.exercice01

import java.time.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests FOURNIS : ils fixent le contrat. Ne les modifiez pas, faites-les passer au vert.
 */
class MediathequeTest {

    private lateinit var media: Mediatheque
    private val lundi = LocalDate.of(2026, 1, 5)
    private val awa = Adherent("A1", "Awa", Abonnement.DECOUVERTE)
    private val moussa = Adherent("A2", "Moussa", Abonnement.STANDARD)

    @BeforeTest
    fun preparer() {
        media = Mediatheque().apply {
            ajouter(Livre("L1", "Une si longue lettre", "Mariama Ba"))
            ajouter(Livre("L2", "L'Aventure ambigue", "Cheikh Hamidou Kane"))
            ajouter(Livre("L3", "Les Bouts de bois de Dieu", "Ousmane Sembene"))
            ajouter(Dvd("D1", "Atlantique", 105))
            ajouter(Magazine("M1", "Jeune Afrique", 3120))
        }
    }

    // ---------- 1. Création des objets (init + require) ----------

    @Test
    fun `un livre sans code est refuse`() {
        val e = assertFailsWith<IllegalArgumentException> { Livre(" ", "Titre", "Auteur") }
        assertEquals("code vide", e.message)
    }

    @Test
    fun `un dvd de duree nulle est refuse`() {
        assertFailsWith<IllegalArgumentException> { Dvd("D9", "Vide", 0) }
    }

    @Test
    fun `deux documents ne peuvent pas avoir le meme code`() {
        val e = assertFailsWith<IllegalArgumentException> { media.ajouter(Dvd("L1", "Doublon", 90)) }
        assertEquals("code déjà utilisé : L1", e.message)
    }

    // ---------- 2. Polymorphisme : chaque document connaît ses règles ----------

    @Test
    fun `un livre suit la duree de l abonnement`() {
        val livre = Livre("X", "Titre", "Auteur")
        assertEquals(14, livre.dureeMaxJours(Abonnement.DECOUVERTE))
        assertEquals(30, livre.dureeMaxJours(Abonnement.PREMIUM))
    }

    @Test
    fun `un dvd est plafonne a 7 jours`() {
        val dvd = Dvd("Y", "Film", 90)
        assertEquals(7, dvd.dureeMaxJours(Abonnement.DECOUVERTE))
        assertEquals(7, dvd.dureeMaxJours(Abonnement.PREMIUM))
    }

    // ---------- 3. Emprunter ----------

    @Test
    fun `emprunter un livre fixe la date de retour prevue`() {
        val emprunt = media.emprunter(moussa, "L1", lundi)
        assertEquals(LocalDate.of(2026, 1, 26), emprunt.retourPrevu)
        assertFalse(media.estDisponible("L1"))
        assertTrue(emprunt.enCours())
    }

    @Test
    fun `un magazine se consulte sur place`() {
        assertFalse(media.estDisponible("M1"))
        val e = assertFailsWith<IllegalArgumentException> { media.emprunter(awa, "M1", lundi) }
        assertEquals("consultation sur place uniquement : M1", e.message)
    }

    @Test
    fun `un code inconnu est refuse`() {
        assertFailsWith<IllegalArgumentException> { media.emprunter(awa, "ZZZ", lundi) }
    }

    @Test
    fun `un document deja emprunte ne peut pas l etre une seconde fois`() {
        media.emprunter(awa, "L1", lundi)
        val e = assertFailsWith<IllegalStateException> { media.emprunter(moussa, "L1", lundi) }
        assertEquals("déjà emprunté : L1", e.message)
    }

    @Test
    fun `l abonnement decouverte limite a deux emprunts`() {
        media.emprunter(awa, "L1", lundi)
        media.emprunter(awa, "L2", lundi)
        assertFalse(media.peutEmprunter(awa, lundi))
        assertFailsWith<IllegalStateException> { media.emprunter(awa, "L3", lundi) }
    }

    @Test
    fun `un adherent en retard ne peut plus emprunter`() {
        media.emprunter(moussa, "D1", lundi)               // retour prévu le 12/01
        val plusTard = LocalDate.of(2026, 1, 13)
        assertFalse(media.peutEmprunter(moussa, plusTard))
        assertEquals(setOf("Moussa"), media.adherentsEnRetard(plusTard))
    }

    // ---------- 4. Rendre et pénalités ----------

    @Test
    fun `rendre a l heure ne coute rien`() {
        media.emprunter(moussa, "L1", lundi)
        assertEquals(0.0, media.rendre("L1", lundi.plusDays(21)), 0.001)
        assertTrue(media.estDisponible("L1"))
    }

    @Test
    fun `retard d un livre 0,20 par jour et d un dvd 0,50 par jour`() {
        media.emprunter(moussa, "L1", lundi)               // prévu le 26/01
        media.emprunter(moussa, "D1", lundi)               // prévu le 12/01
        assertEquals(0.60, media.rendre("L1", LocalDate.of(2026, 1, 29)), 0.001)
        assertEquals(2.00, media.rendre("D1", LocalDate.of(2026, 1, 16)), 0.001)
    }

    @Test
    fun `rendre un document qui n est pas emprunte est une erreur`() {
        assertFailsWith<IllegalStateException> { media.rendre("L2", lundi) }
    }

    // ---------- 5. Composition : changer d'abonnement sans recréer l'adhérent ----------

    @Test
    fun `passer premium debloque des emprunts sans changer les dates deja fixees`() {
        val premier = media.emprunter(awa, "L1", lundi)
        media.emprunter(awa, "L2", lundi)
        awa.abonnement = Abonnement.PREMIUM
        assertTrue(media.peutEmprunter(awa, lundi))
        val troisieme = media.emprunter(awa, "L3", lundi)
        assertEquals(LocalDate.of(2026, 1, 19), premier.retourPrevu)
        assertEquals(LocalDate.of(2026, 2, 4), troisieme.retourPrevu)
    }

    // ---------- 6. Requêtes (boucles fonctionnelles) ----------

    @Test
    fun `les disponibles sont tries par titre sans magazine ni document emprunte`() {
        media.emprunter(awa, "L1", lundi)
        assertEquals(
            listOf("Atlantique", "L'Aventure ambigue", "Les Bouts de bois de Dieu"),
            media.disponibles().map { it.titre }
        )
    }

    @Test
    fun `tout est rendu seulement quand aucun emprunt n est en cours`() {
        assertTrue(media.toutEstRendu())
        media.emprunter(awa, "D1", lundi)
        assertFalse(media.toutEstRendu())
        media.rendre("D1", lundi)
        assertTrue(media.toutEstRendu())
    }
}
