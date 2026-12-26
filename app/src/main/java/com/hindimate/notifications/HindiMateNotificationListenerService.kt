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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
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
    private var latestPrefs: AppFoundationPreferences = AppFoundationPreferences()

    override fun onCreate() {
        super.onCreate()
        val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
        serviceScope = scope
        scope.launch {
            preferencesRepository.foundationPreferences.collectLatest { prefs ->
                latestPrefs = prefs
                if (!prefs.notificationTranslationEnabled) {
                    transientStore.clear()
                    notifier.cancelAll()
                }
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBarNotification = sbn ?: return
        val prefs = latestPrefs

        if (!prefs.notificationTranslationEnabled) return
        val pkg = statusBarNotification.packageName ?: return
        if (pkg == packageName) return
        if (pkg !in prefs.notificationAllowedPackages) return

        val extracted = NotificationPayloadExtractor.extract(statusBarNotification)
        if (extracted !is NotificationExtractionResult.Extracted) return

        serviceScope?.launch {
            val result = translateTextUseCase(
                text = extracted.messageText,
                sourceLanguage = TranslationLanguage.AUTO.code,
                targetLanguage = TranslationLanguage.HINDI.code
            )
            if (result is AppResult.Success &&
                result.data.sourceLanguage != TranslationLanguage.HINDI.code &&
                result.data.translatedText.isNotBlank()
            ) {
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
                        translatedText = result.data.translatedText
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        transientStore.clear()
        notifier.cancelAll()
        serviceScope?.cancel()
        serviceScope = null
        super.onDestroy()
    }
}
