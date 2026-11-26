package com.revision.factory.exercice1

class NotificationSms : Notification {
    override fun envoyer(destinataire: String, message: String): String {
        return "SMS envoye a $destinataire : $message"
    }
}
