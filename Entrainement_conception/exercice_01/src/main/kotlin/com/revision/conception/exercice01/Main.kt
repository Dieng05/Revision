package com.revision.conception.exercice01

import java.time.LocalDate

fun main() {
    val media = Mediatheque().apply {
        ajouter(Livre("L1", "Une si longue lettre", "Mariama Ba"))
        ajouter(Livre("L2", "L'Aventure ambigue", "Cheikh Hamidou Kane"))
        ajouter(Dvd("D1", "Atlantique", 105))
        ajouter(Magazine("M1", "Jeune Afrique", 3120))
    }
    val awa = Adherent("A1", "Awa", Abonnement.DECOUVERTE)
    val lundi = LocalDate.of(2026, 1, 5)

    val e = media.emprunter(awa, "D1", lundi)
    println("Awa emprunte ${e.document.titre}, retour prévu le ${e.retourPrevu}")
    println("Disponibles : " + media.disponibles().joinToString { it.titre })
    println("Awa peut encore emprunter ? ${media.peutEmprunter(awa, lundi)}")
    println("Pénalité au retour le 16/01 : ${media.rendre("D1", lundi.plusDays(11))} €")
    println("Tout est rendu ? ${media.toutEstRendu()}")
}
