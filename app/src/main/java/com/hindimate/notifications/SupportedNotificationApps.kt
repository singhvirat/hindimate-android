package com.hindimate.notifications

data class SupportedNotificationApp(
    val packageName: String,
    val displayName: String
)

object SupportedNotificationApps {
    val all: List<SupportedNotificationApp> = listOf(
        SupportedNotificationApp("com.whatsapp", "WhatsApp"),
        SupportedNotificationApp("com.whatsapp.w4b", "WhatsApp Business"),
        SupportedNotificationApp("org.telegram.messenger", "Telegram"),
        SupportedNotificationApp("com.instagram.android", "Instagram"),
        SupportedNotificationApp("com.google.android.apps.messaging", "Google Messages"),
        SupportedNotificationApp("org.thoughtcrime.securesms", "Signal")
    )

    /** WhatsApp is enabled out-of-the-box once the user opts into Notification Translation. */
    val defaultAllowedPackages: Set<String> = setOf(
        "com.whatsapp",
        "com.whatsapp.w4b"
    )

    fun displayNameFor(packageName: String): String {
        return all.firstOrNull { it.packageName == packageName }?.displayName ?: packageName
    }
}
