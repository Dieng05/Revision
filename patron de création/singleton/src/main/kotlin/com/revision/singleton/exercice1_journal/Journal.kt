package com.revision.singleton.exercice1_journal

class Journal private constructor() {

    private val messages = mutableListOf<Message>()

    fun ajouter(niveau: Niveau, texte: String) {
        require(texte.isNotBlank()) { "Le texte du message ne peut pas être vide" }
        messages.add(Message(niveau, texte))
    }

    fun getMessages(): List<Message> = messages.toList()

    fun afficher(): String =
        if (messages.isEmpty()) "Journal vide"
        else messages.joinToString(separator = "\n")

    fun compter(niveau: Niveau): Int = messages.count { it.niveau == niveau }

    fun vider() = messages.clear()

    companion object {
        private var instance: Journal? = null

        fun getInstance(): Journal {
            if (instance == null) {
                instance = Journal()
            }
            return instance!!
        }
    }
}
