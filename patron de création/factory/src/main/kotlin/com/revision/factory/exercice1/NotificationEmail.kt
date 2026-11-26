package com.revision.factory.exercice1

class NotificationEmail : Notification {
    override fun envoyer(destinataire: String, message: String): String {
        return "Email envoye a $destinataire : $message"
    }
}
