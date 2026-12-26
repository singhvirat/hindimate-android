package com.hindimate.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

data class TransientNotificationTranslation(
    val id: Long,
    val packageName: String,
    val appName: String,
    val senderTitle: String?,
    val originalSnippet: String,
    val translatedText: String,
    val detectedSourceLanguage: String?,
    val receivedAt: Long
)

/**
 * Memory-only, bounded ring store for translated notifications.
 * Never persists notification content to disk, Room, or DataStore.
 */
@Singleton
class TransientNotificationStore @Inject constructor() {

    private val idGenerator = AtomicLong(0L)
    private val _items = MutableStateFlow<List<TransientNotificationTranslation>>(emptyList())
    val items: StateFlow<List<TransientNotificationTranslation>> = _items.asStateFlow()

    private val _lastDiagnostic = MutableStateFlow<String?>(null)
    val lastDiagnostic: StateFlow<String?> = _lastDiagnostic.asStateFlow()

    @Synchronized
    fun add(
        packageName: String,
        appName: String,
        senderTitle: String?,
        originalSnippet: String,
        translatedText: String,
        detectedSourceLanguage: String?,
        receivedAt: Long = System.currentTimeMillis()
    ) {
        _lastDiagnostic.value = null
        val entry = TransientNotificationTranslation(
            id = idGenerator.incrementAndGet(),
            packageName = packageName,
            appName = appName,
            senderTitle = senderTitle,
            originalSnippet = originalSnippet,
            translatedText = translatedText,
            detectedSourceLanguage = detectedSourceLanguage,
            receivedAt = receivedAt
        )
        _items.value = (listOf(entry) + _items.value).take(MAX_TRANSIENT_ITEMS)
    }

    fun recordDiagnostic(message: String?) {
        _lastDiagnostic.value = message
    }

    @Synchronized
    fun clear() {
        _items.value = emptyList()
        _lastDiagnostic.value = null
    }

    companion object {
        const val MAX_TRANSIENT_ITEMS = 10
    }
}
