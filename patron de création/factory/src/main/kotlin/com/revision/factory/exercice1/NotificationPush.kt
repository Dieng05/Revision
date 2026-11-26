package com.revision.factory.exercice1

class NotificationPush : Notification {
    override fun envoyer(destinataire: String, message: String): String {
        return "Push envoye a $destinataire : $message"
    }
}
