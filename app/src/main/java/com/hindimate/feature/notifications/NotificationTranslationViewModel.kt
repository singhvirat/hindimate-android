package com.hindimate.feature.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.repository.TranslationRepository
import com.hindimate.notifications.TransientNotificationStore
import com.hindimate.notifications.TransientNotificationTranslation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationTranslationViewModel @Inject constructor(
    private val transientStore: TransientNotificationStore,
    private val translationRepository: TranslationRepository
) : ViewModel() {

    val translations: StateFlow<List<TransientNotificationTranslation>> = transientStore.items
    val recentSenders: StateFlow<List<String>> = transientStore.recentSenders
    val lastDiagnostic: StateFlow<String?> = transientStore.lastDiagnostic

    private val _offlineModelsReady = MutableStateFlow<Boolean?>(null)
    val offlineModelsReady: StateFlow<Boolean?> = _offlineModelsReady.asStateFlow()

    private val _isDownloadingModels = MutableStateFlow(false)
    val isDownloadingModels: StateFlow<Boolean> = _isDownloadingModels.asStateFlow()

    private val _downloadError = MutableStateFlow<String?>(null)
    val downloadError: StateFlow<String?> = _downloadError.asStateFlow()

    init {
        refreshOfflineModelStatus()
    }

    fun refreshOfflineModelStatus() {
        viewModelScope.launch {
            val enReady = translationRepository.isOfflineModelReady(TranslationLanguage.ENGLISH.code)
            val hiReady = translationRepository.isOfflineModelReady(TranslationLanguage.HINDI.code)
            _offlineModelsReady.value = enReady && hiReady
        }
    }

    fun onDownloadOfflineModels() {
        if (_isDownloadingModels.value) return
        _isDownloadingModels.value = true
        _downloadError.value = null
        viewModelScope.launch {
            when (
                val result = translationRepository.downloadOfflineModels(
                    TranslationLanguage.ENGLISH.code,
                    TranslationLanguage.HINDI.code
                )
            ) {
                is AppResult.Success -> {
                    _isDownloadingModels.value = false
                    _offlineModelsReady.value = true
                    transientStore.recordDiagnostic(null)
                }
                is AppResult.Error -> {
                    _isDownloadingModels.value = false
                    _downloadError.value = result.message
                }
            }
        }
    }

    fun onClearTransientTranslations() {
        transientStore.clear()
    }
}
