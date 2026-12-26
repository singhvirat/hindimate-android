package com.hindimate.feature.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.repository.TranslationRepository
import com.hindimate.domain.usecase.ConvertHinglishTextUseCase
import com.hindimate.domain.usecase.TranslateTextUseCase
import com.hindimate.notifications.TransientNotificationStore
import com.hindimate.notifications.TransientNotificationTranslation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class QuickReplyMode {
    HINGLISH_TO_INDIC,
    TO_ENGLISH
}

data class QuickReplyUiState(
    val activeNotification: TransientNotificationTranslation? = null,
    val draftInput: String = "",
    val mode: QuickReplyMode = QuickReplyMode.HINGLISH_TO_INDIC,
    val targetIndicLanguage: IndicLanguage = IndicLanguage.HINDI,
    val preparedOutput: String = "",
    val isPreparing: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class NotificationTranslationViewModel @Inject constructor(
    private val transientStore: TransientNotificationStore,
    private val translationRepository: TranslationRepository,
    private val convertHinglishTextUseCase: ConvertHinglishTextUseCase,
    private val translateTextUseCase: TranslateTextUseCase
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

    private val _quickReplyState = MutableStateFlow(QuickReplyUiState())
    val quickReplyState: StateFlow<QuickReplyUiState> = _quickReplyState.asStateFlow()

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
        _quickReplyState.value = QuickReplyUiState()
    }

    fun openQuickReply(
        item: TransientNotificationTranslation,
        targetIndicLanguage: IndicLanguage = IndicLanguage.HINDI
    ) {
        _quickReplyState.value = QuickReplyUiState(
            activeNotification = item,
            draftInput = "",
            mode = QuickReplyMode.HINGLISH_TO_INDIC,
            targetIndicLanguage = targetIndicLanguage,
            preparedOutput = ""
        )
    }

    fun closeQuickReply() {
        _quickReplyState.value = QuickReplyUiState()
    }

    fun onQuickReplyDraftChanged(text: String) {
        _quickReplyState.update { it.copy(draftInput = text, errorMessage = null) }
        if (text.isBlank()) {
            _quickReplyState.update { it.copy(preparedOutput = "", isPreparing = false) }
            return
        }
        if (_quickReplyState.value.mode == QuickReplyMode.HINGLISH_TO_INDIC) {
            prepareQuickReply()
        }
    }

    fun onQuickReplyModeChanged(mode: QuickReplyMode) {
        _quickReplyState.update { it.copy(mode = mode, errorMessage = null) }
        if (_quickReplyState.value.draftInput.isNotBlank()) {
            prepareQuickReply()
        }
    }

    fun onQuickReplyLanguageChanged(language: IndicLanguage) {
        _quickReplyState.update { it.copy(targetIndicLanguage = language, errorMessage = null) }
        if (_quickReplyState.value.draftInput.isNotBlank() &&
            _quickReplyState.value.mode == QuickReplyMode.HINGLISH_TO_INDIC
        ) {
            prepareQuickReply()
        }
    }

    fun onQuickReplyTemplateSelected(templateDraft: String) {
        _quickReplyState.update { it.copy(draftInput = templateDraft, errorMessage = null) }
        prepareQuickReply()
    }

    fun prepareQuickReply() {
        val current = _quickReplyState.value
        val trimmed = current.draftInput.trim()
        if (trimmed.isEmpty()) {
            _quickReplyState.update { it.copy(preparedOutput = "", errorMessage = null) }
            return
        }
        viewModelScope.launch {
            _quickReplyState.update { it.copy(isPreparing = true, errorMessage = null) }
            when (current.mode) {
                QuickReplyMode.HINGLISH_TO_INDIC -> {
                    when (
                        val result = convertHinglishTextUseCase(
                            input = trimmed,
                            mode = InputScriptMode.HINGLISH_TO_HINDI,
                            targetLanguage = current.targetIndicLanguage
                        )
                    ) {
                        is AppResult.Success -> {
                            _quickReplyState.update {
                                it.copy(
                                    preparedOutput = result.data,
                                    isPreparing = false,
                                    errorMessage = null
                                )
                            }
                        }
                        is AppResult.Error -> {
                            _quickReplyState.update {
                                it.copy(
                                    isPreparing = false,
                                    errorMessage = result.message
                                )
                            }
                        }
                    }
                }
                QuickReplyMode.TO_ENGLISH -> {
                    when (
                        val result = translateTextUseCase(
                            text = trimmed,
                            sourceLanguage = TranslationLanguage.AUTO.code,
                            targetLanguage = TranslationLanguage.ENGLISH.code
                        )
                    ) {
                        is AppResult.Success -> {
                            _quickReplyState.update {
                                it.copy(
                                    preparedOutput = result.data.translatedText,
                                    isPreparing = false,
                                    errorMessage = null
                                )
                            }
                        }
                        is AppResult.Error -> {
                            _quickReplyState.update {
                                it.copy(
                                    isPreparing = false,
                                    errorMessage = result.message
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
