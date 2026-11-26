package com.revision.composite.exercice1

class Dossier(private val nom: String) : ElementSysteme {
    private val elements: MutableList<ElementSysteme> = mutableListOf()

    fun ajouter(element: ElementSysteme) {
        elements.add(element)
    }

    fun retirer(element: ElementSysteme) {
        elements.remove(element)
    }

    override fun nom(): String {
        return nom
    }

    override fun taille(): Int {
        return elements.sumOf { it.taille() }
    }

    override fun afficher(indentation: Int): String {
        val lignes = mutableListOf("  ".repeat(indentation) + "$nom/")
        elements.forEach { lignes.add(it.afficher(indentation + 1)) }
        return lignes.joinToString("\n")
    }
}
