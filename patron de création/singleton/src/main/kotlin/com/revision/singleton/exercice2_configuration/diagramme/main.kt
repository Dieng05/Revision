package com.revision.singleton.exercice2_configuration.diagramme

fun main(){
    val ges1 = GestionnaireConfiguration.getInstance()
    val ges2 = GestionnaireConfiguration.getInstance()

    println (ges1)
    println ("-------")
    println (ges2)
    println (ges1 === ges2)
}
