package com.revision.factoryabstract.exercice1

interface FabriqueTheme {
    fun creerBouton(): Bouton
    fun creerCaseACocher(): CaseACocher
    fun creerChampTexte(): ChampTexte
}
