package com.revision.factory.exercice1

class ServiceNotificationSms : ServiceNotification() {
    override fun creerNotification(): Notification {
        return NotificationSms()
    }
}
