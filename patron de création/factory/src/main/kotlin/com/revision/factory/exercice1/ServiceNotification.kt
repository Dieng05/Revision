package com.revision.factory.exercice1

abstract class ServiceNotification {
    abstract fun creerNotification(): Notification

    fun notifier(destinataire: String, message: String): String {
        val notification = creerNotification()
        return notification.envoyer(destinataire, message)
    }
}
