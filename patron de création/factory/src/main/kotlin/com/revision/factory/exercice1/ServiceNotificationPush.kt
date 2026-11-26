package com.revision.factory.exercice1

class ServiceNotificationPush : ServiceNotification() {
    override fun creerNotification(): Notification {
        return NotificationPush()
    }
}
