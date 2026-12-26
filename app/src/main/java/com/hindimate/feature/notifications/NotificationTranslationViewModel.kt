package com.hindimate.feature.notifications

import androidx.lifecycle.ViewModel
import com.hindimate.notifications.TransientNotificationStore
import com.hindimate.notifications.TransientNotificationTranslation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class NotificationTranslationViewModel @Inject constructor(
    private val transientStore: TransientNotificationStore
) : ViewModel() {

    val translations: StateFlow<List<TransientNotificationTranslation>> = transientStore.items

    fun onClearTransientTranslations() {
        transientStore.clear()
    }
}
