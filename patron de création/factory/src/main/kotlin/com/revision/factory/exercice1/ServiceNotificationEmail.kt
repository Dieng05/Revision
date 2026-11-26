package com.revision.factory.exercice1

class ServiceNotificationEmail : ServiceNotification() {
    override fun creerNotification(): Notification {
        return NotificationEmail()
    }
}
