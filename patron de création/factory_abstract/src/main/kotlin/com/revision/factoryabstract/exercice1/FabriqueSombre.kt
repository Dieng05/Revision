package com.revision.factoryabstract.exercice1

class FabriqueSombre : FabriqueTheme {
    override fun creerBouton(): Bouton {
        return BoutonSombre()
    }

    override fun creerCaseACocher(): CaseACocher {
        return CaseACocherSombre()
    }

    override fun creerChampTexte(): ChampTexte {
        return ChampTexteSombre()
    }
}
