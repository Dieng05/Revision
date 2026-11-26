package com.revision.factoryabstract.exercice1

class
Fenetre(fabrique: FabriqueTheme) {
    private val bouton: Bouton = fabrique.creerBouton()
    private val caseACocher: CaseACocher = fabrique.creerCaseACocher()
    private val champTexte: ChampTexte = fabrique.creerChampTexte()

    fun afficher(): String {
        return bouton.afficher() + "\n" + caseACocher.afficher() + "\n" + champTexte.afficher()
    }
}
