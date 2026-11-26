package com.revision.factory.exercice1

interface Notification {
    fun envoyer(destinataire: String, message: String): String
}
