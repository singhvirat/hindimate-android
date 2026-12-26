package com.hindimate.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.hindimate.core.common.AppDispatchers
import com.hindimate.core.common.AppResult
import com.hindimate.core.preferences.AppFoundationPreferences
import com.hindimate.core.preferences.AppPreferencesRepository
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.usecase.TranslateTextUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Opt-in NotificationListenerService for translating incoming notifications
 * from user-selected apps strictly in memory (zero persistent storage).
 */
@AndroidEntryPoint
class HindiMateNotificationListenerService : NotificationListenerService() {

    @Inject
    lateinit var preferencesRepository: AppPreferencesRepository

    @Inject
    lateinit var translateTextUseCase: TranslateTextUseCase

    @Inject
    lateinit var transientStore: TransientNotificationStore

    @Inject
    lateinit var notifier: TranslatedNotificationNotifier

    @Inject
    lateinit var dispatchers: AppDispatchers

    private var serviceScope: CoroutineScope? = null

    @Volatile
    private var latestPrefs: AppFoundationPreferences? = null

    private val firstPrefsLoaded = CompletableDeferred<AppFoundationPreferences>()
    private val recentProcessedKeys = ConcurrentHashMap<String, String>()

    override fun onCreate() {
        super.onCreate()
        val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
        serviceScope = scope
        scope.launch {
            preferencesRepository.foundationPreferences.collectLatest { prefs ->
                latestPrefs = prefs
                if (!firstPrefsLoaded.isCompleted) {
                    firstPrefsLoaded.complete(prefs)
                }
                if (!prefs.notificationTranslationEnabled) {
                    recentProcessedKeys.clear()
                    transientStore.clear()
                    notifier.cancelAll()
                }
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBarNotification = sbn ?: return
        val pkg = statusBarNotification.packageName ?: return
        if (pkg == packageName) return

        val extracted = NotificationPayloadExtractor.extract(statusBarNotification)
        if (extracted !is NotificationExtractionResult.Extracted) return

        val notificationKey = statusBarNotification.key ?: pkg
        val signature = "${extracted.senderTitle.orEmpty()}|${extracted.messageText}"
        if (recentProcessedKeys[notificationKey] == signature) return

        serviceScope?.launch {
            val prefs = latestPrefs ?: runCatching {
                firstPrefsLoaded.await()
            }.getOrElse {
                preferencesRepository.foundationPreferences.first()
            }

            if (!prefs.notificationTranslationEnabled) return@launch
            if (pkg !in prefs.notificationAllowedPackages) return@launch

            val result = translateNotificationTextToHindi(extracted.messageText) ?: return@launch
            when (result) {
                is AppResult.Success -> {
                    if (result.data.translatedText.isBlank()) return@launch
                    recentProcessedKeys[notificationKey] = signature
                    val appName = SupportedNotificationApps.displayNameFor(pkg)
                    transientStore.add(
                        packageName = pkg,
                        appName = appName,
                        senderTitle = extracted.senderTitle,
                        originalSnippet = extracted.messageText,
                        translatedText = result.data.translatedText,
                        detectedSourceLanguage = result.data.detectedSourceLanguage
                    )
                    if (prefs.notificationShowAlert) {
                        notifier.showTranslatedNotification(
                            appName = appName,
                            senderTitle = extracted.senderTitle,
                            originalSnippet = extracted.messageText,
                            translatedText = result.data.translatedText,
                            notificationKey = notificationKey
                        )
                    }
                }
                is AppResult.Error -> {
                    transientStore.recordDiagnostic(result.message)
                }
            }
        }
    }

    /**
     * Skips messages already written in Devanagari script.
     * For Latin-script messages (like short WhatsApp English phrases that ML Kit Language ID
     * sometimes misclassifies as another Latin language), falls back cleanly to English -> Hindi.
     */
    internal suspend fun translateNotificationTextToHindi(messageText: String): AppResult<com.hindimate.domain.model.TranslationResult>? {
        val hasDevanagari = messageText.any { it in '\u0900'..'\u097F' }
        val hasLatin = messageText.any { it in 'a'..'z' || it in 'A'..'Z' }
        if (hasDevanagari && !hasLatin) return null

        val autoResult = translateTextUseCase(
            text = messageText,
            sourceLanguage = TranslationLanguage.AUTO.code,
            targetLanguage = TranslationLanguage.HINDI.code
        )
        if (autoResult is AppResult.Success) {
            if (autoResult.data.sourceLanguage == TranslationLanguage.HINDI.code) {
                return null
            }
            return autoResult
        }

        if (hasLatin) {
            return translateTextUseCase(
                text = messageText,
                sourceLanguage = TranslationLanguage.ENGLISH.code,
                targetLanguage = TranslationLanguage.HINDI.code
            )
        }
        return autoResult
    }

    override fun onDestroy() {
        recentProcessedKeys.clear()
        transientStore.clear()
        notifier.cancelAll()
        serviceScope?.cancel()
        serviceScope = null
        super.onDestroy()
    }
}
