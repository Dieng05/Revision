package com.revision.factory.exercice1

fun main() {
    val services: List<ServiceNotification> = listOf(
        ServiceNotificationEmail(),
        ServiceNotificationSms(),
        ServiceNotificationPush()
    )

    for (service in services) {
        println(service.notifier("bamba", "Votre commande est en route"))
    }
}
