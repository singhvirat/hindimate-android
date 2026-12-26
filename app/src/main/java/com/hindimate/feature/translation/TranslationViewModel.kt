package com.hindimate.feature.translation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.app.share.SharedTextEvent
import com.hindimate.app.share.SharedTextPayload
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationLanguage
import com.hindimate.domain.repository.TranslationRepository
import com.hindimate.domain.usecase.SaveTranslationHistoryUseCase
import com.hindimate.domain.usecase.TranslateTextUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TranslationUiState(
    val sourceText: String = "",
    val translatedText: String = "",
    val sourceLanguage: TranslationLanguage = TranslationLanguage.AUTO,
    val targetLanguage: TranslationLanguage = TranslationLanguage.HINDI,
    val detectedSourceLanguage: TranslationLanguage? = null,
    val isLoading: Boolean = false,
    val isDownloadingModels: Boolean = false,
    val offlineModelsReady: Boolean? = null,
    val errorMessage: String? = null,
    val shareNotice: String? = null
)

@HiltViewModel
class TranslationViewModel @Inject constructor(
    private val translateTextUseCase: TranslateTextUseCase,
    private val translationRepository: TranslationRepository,
    private val saveTranslationHistoryUseCase: SaveTranslationHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TranslationUiState())
    val uiState: StateFlow<TranslationUiState> = _uiState.asStateFlow()

    private var translateJob: Job? = null
    private var currentInputFromShare: Boolean = false

    init {
        refreshOfflineModelStatus()
    }

    fun onSourceTextChanged(text: String) {
        currentInputFromShare = false
        _uiState.update {
            it.copy(
                sourceText = text,
                errorMessage = null,
                shareNotice = null
            )
        }
    }

    fun onSharedTextReceived(event: SharedTextEvent) {
        when (val payload = event.payload) {
            is SharedTextPayload.Valid -> {
                currentInputFromShare = true
                val notice = if (payload.wasTruncated) {
                    "Shared message trimmed from ${payload.originalLength} to ${TranslateTextUseCase.MAX_INPUT_LENGTH} characters. Shared text is not saved automatically."
                } else {
                    "Shared message loaded — not saved automatically."
                }
                _uiState.update {
                    it.copy(
                        sourceText = payload.text,
                        translatedText = "",
                        sourceLanguage = TranslationLanguage.AUTO,
                        targetLanguage = TranslationLanguage.HINDI,
                        detectedSourceLanguage = null,
                        errorMessage = null,
                        shareNotice = notice
                    )
                }
                translateInternal(saveToHistory = false)
            }
            is SharedTextPayload.Invalid -> {
                currentInputFromShare = false
                translateJob?.cancel()
                _uiState.update {
                    it.copy(
                        sourceText = "",
                        translatedText = "",
                        detectedSourceLanguage = null,
                        isLoading = false,
                        errorMessage = payload.reason,
                        shareNotice = null
                    )
                }
            }
        }
    }

    fun onSourceLanguageSelected(language: TranslationLanguage) {
        _uiState.update { current ->
            val adjustedTarget = if (language == current.targetLanguage) {
                if (language == TranslationLanguage.ENGLISH) {
                    TranslationLanguage.HINDI
                } else {
                    TranslationLanguage.ENGLISH
                }
            } else {
                current.targetLanguage
            }
            current.copy(
                sourceLanguage = language,
                targetLanguage = adjustedTarget,
                errorMessage = null
            )
        }
        refreshOfflineModelStatus()
    }

    fun onTargetLanguageSelected(language: TranslationLanguage) {
        if (language == TranslationLanguage.AUTO) return
        _uiState.update { current ->
            val adjustedSource = if (current.sourceLanguage == language) {
                if (language == TranslationLanguage.ENGLISH) {
                    TranslationLanguage.HINDI
                } else {
                    TranslationLanguage.ENGLISH
                }
            } else {
                current.sourceLanguage
            }
            current.copy(
                sourceLanguage = adjustedSource,
                targetLanguage = language,
                errorMessage = null
            )
        }
        refreshOfflineModelStatus()
    }

    fun onSwapLanguages() {
        _uiState.update { current ->
            val newSource = current.targetLanguage
            val newTarget = when (current.sourceLanguage) {
                TranslationLanguage.AUTO -> {
                    if (current.targetLanguage == TranslationLanguage.HINDI) {
                        TranslationLanguage.ENGLISH
                    } else {
                        TranslationLanguage.HINDI
                    }
                }
                else -> current.sourceLanguage
            }
            val swappedInput = current.translatedText.ifBlank { current.sourceText }
            val swappedOutput = if (current.translatedText.isNotBlank()) current.sourceText else ""
            current.copy(
                sourceLanguage = newSource,
                targetLanguage = newTarget,
                sourceText = swappedInput,
                translatedText = swappedOutput,
                detectedSourceLanguage = null,
                errorMessage = null
            )
        }
    }

    fun onTranslate() {
        translateInternal(saveToHistory = !currentInputFromShare)
    }

    private fun translateInternal(saveToHistory: Boolean) {
        val current = _uiState.value
        if (current.sourceText.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter text to translate.") }
            return
        }

        translateJob?.cancel()
        translateJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            when (
                val result = translateTextUseCase(
                    text = current.sourceText,
                    sourceLanguage = current.sourceLanguage.code,
                    targetLanguage = current.targetLanguage.code
                )
            ) {
                is AppResult.Success -> {
                    val data = result.data
                    val detected = data.detectedSourceLanguage?.let { TranslationLanguage.fromCode(it) }
                    val resolvedTarget = TranslationLanguage.fromCode(data.targetLanguage)
                        ?: current.targetLanguage
                    _uiState.update {
                        it.copy(
                            translatedText = data.translatedText,
                            targetLanguage = resolvedTarget,
                            detectedSourceLanguage = detected,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    if (saveToHistory) {
                        saveTranslationHistoryUseCase(data)
                    }
                    refreshOfflineModelStatus()
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onRetry() = onTranslate()

    fun onApplySample(sample: String, source: TranslationLanguage, target: TranslationLanguage) {
        currentInputFromShare = false
        _uiState.update {
            it.copy(
                sourceText = sample,
                sourceLanguage = source,
                targetLanguage = target,
                errorMessage = null,
                shareNotice = null
            )
        }
        onTranslate()
    }

    fun onClear() {
        currentInputFromShare = false
        translateJob?.cancel()
        _uiState.update {
            it.copy(
                sourceText = "",
                translatedText = "",
                detectedSourceLanguage = null,
                isLoading = false,
                errorMessage = null,
                shareNotice = null
            )
        }
    }

    fun onDownloadOfflineModels() {
        val (sourceCode, targetCode) = effectiveOfflinePair()
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloadingModels = true, errorMessage = null) }
            when (
                val result = translationRepository.downloadOfflineModels(sourceCode, targetCode)
            ) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isDownloadingModels = false, offlineModelsReady = true) }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isDownloadingModels = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun refreshOfflineModelStatus() {
        val (sourceCode, targetCode) = effectiveOfflinePair()
        viewModelScope.launch {
            val sourceReady = translationRepository.isOfflineModelReady(sourceCode)
            val targetReady = translationRepository.isOfflineModelReady(targetCode)
            _uiState.update { it.copy(offlineModelsReady = sourceReady && targetReady) }
        }
    }

    private fun effectiveOfflinePair(
        source: TranslationLanguage = _uiState.value.sourceLanguage,
        target: TranslationLanguage = _uiState.value.targetLanguage
    ): Pair<String, String> {
        val effSource = if (source == TranslationLanguage.AUTO) {
            if (target == TranslationLanguage.ENGLISH) {
                TranslationLanguage.HINDI
            } else {
                TranslationLanguage.ENGLISH
            }
        } else {
            source
        }
        return effSource.code to target.code
    }
}
