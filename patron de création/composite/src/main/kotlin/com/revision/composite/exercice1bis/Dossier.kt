package com.revision.composite.exercice1bis

class Dossier(private val nom : String) : ElementSysteme {

    private val elemets: MutableList<ElementSysteme> = mutableListOf()

    override fun getNom(): String {
        return nom
    }
    fun ajoutElement(element: ElementSysteme)  {
        elemets.add(element)
    }
    fun supprimerElement(element: ElementSysteme)  {
        elemets.remove(element)
    }
    override fun getTaille(): Double {
        var taille = elemets.sumOf { it.getTaille() }
        return taille
    }

    fun afficher(){
        for (elem in elemets){
            println(elem.getNom())
        }
    }

}