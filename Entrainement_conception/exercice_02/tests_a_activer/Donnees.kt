package com.revision.conception.exercice02

import com.revision.conception.exercice02.Argent.Companion.euros

/** Jeu de données commun aux tests des étapes 2 à 6. */
object Donnees {
    val RIZ = Produit(Sku("RIZ-001"), "Riz parfume 5kg", euros(8, 50), Categorie.EPICERIE, 5000)
    val HUILE = Produit(Sku("HUI-002"), "Huile 1L", euros(2, 90), Categorie.EPICERIE, 1000)
    val LAIT = Produit(Sku("LAI-003"), "Lait frais", euros(1, 20), Categorie.FRAIS, 1000)
    val JUS = Produit(Sku("JUS-004"), "Jus de bissap", euros(1, 50), Categorie.BOISSON, 500)
    val SAVON = Produit(Sku("SAV-005"), "Savon", euros(0, 99), Categorie.HYGIENE, 100)
}
