package com.revision.factoryabstract.exercice1

class FabriqueClair : FabriqueTheme {
    override fun creerBouton(): Bouton {
        return BoutonClair()
    }

    override fun creerCaseACocher(): CaseACocher {
        return CaseACocherClair()
    }

    override fun creerChampTexte(): ChampTexte {
        return ChampTexteClair()
    }
}
