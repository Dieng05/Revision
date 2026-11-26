package com.revision.singleton.exercice1_journal

data class Message(val niveau: Niveau, val texte: String) {
    override fun toString(): String = "[$niveau] $texte"
}
