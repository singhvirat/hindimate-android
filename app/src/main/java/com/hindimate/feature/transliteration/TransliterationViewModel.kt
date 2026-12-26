package com.hindimate.feature.transliteration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.InputScriptMode
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.usecase.ConvertHinglishTextUseCase
import com.hindimate.domain.usecase.GetTransliterationSuggestionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransliterationUiState(
    val inputText: String = "",
    val outputText: String = "",
    val suggestions: List<TransliterationSuggestion> = emptyList(),
    val selectedSuggestionIndex: Int = 0,
    val scriptMode: InputScriptMode = InputScriptMode.HINGLISH_TO_HINDI,
    val indicLanguage: IndicLanguage = IndicLanguage.HINDI,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(FlowPreview::class)
@HiltViewModel
class TransliterationViewModel @Inject constructor(
    private val getSuggestionsUseCase: GetTransliterationSuggestionsUseCase,
    private val convertTextUseCase: ConvertHinglishTextUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransliterationUiState())
    val uiState: StateFlow<TransliterationUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private val modeFlow = MutableStateFlow(InputScriptMode.HINGLISH_TO_HINDI)
    private val languageFlow = MutableStateFlow(IndicLanguage.HINDI)
    private var convertJob: Job? = null

    init {
        viewModelScope.launch {
            combine(
                queryFlow.debounce(90),
                modeFlow,
                languageFlow
            ) { input, mode, language -> Triple(input, mode, language) }
                .collectLatest { (input, mode, language) ->
                    runLiveTransliteration(input, mode, language)
                }
        }
    }

    fun onInputChanged(newText: String) {
        _uiState.update {
            it.copy(
                inputText = newText,
                errorMessage = null,
                selectedSuggestionIndex = 0
            )
        }
        queryFlow.value = newText
    }

    fun onScriptModeChanged(mode: InputScriptMode) {
        _uiState.update { it.copy(scriptMode = mode, errorMessage = null) }
        modeFlow.value = mode
    }

    fun onIndicLanguageChanged(language: IndicLanguage) {
        _uiState.update {
            it.copy(
                indicLanguage = language,
                scriptMode = InputScriptMode.HINGLISH_TO_HINDI,
                errorMessage = null,
                selectedSuggestionIndex = 0
            )
        }
        modeFlow.value = InputScriptMode.HINGLISH_TO_HINDI
        languageFlow.value = language
    }

    fun onSuggestionSelected(index: Int) {
        val currentSuggestions = _uiState.value.suggestions
        val chosen = currentSuggestions.getOrNull(index) ?: return
        _uiState.update {
            it.copy(
                selectedSuggestionIndex = index,
                outputText = chosen.converted
            )
        }
    }

    fun onConvertNow() {
        val current = _uiState.value
        convertJob?.cancel()
        convertJob = viewModelScope.launch {
            runLiveTransliteration(current.inputText, current.scriptMode, current.indicLanguage)
        }
    }

    fun onClear() {
        convertJob?.cancel()
        queryFlow.value = ""
        _uiState.update {
            TransliterationUiState(
                scriptMode = it.scriptMode,
                indicLanguage = it.indicLanguage
            )
        }
    }

    fun onApplySample(sample: String) {
        onInputChanged(sample)
        onConvertNow()
    }

    private suspend fun runLiveTransliteration(
        input: String,
        mode: InputScriptMode,
        language: IndicLanguage
    ) {
        if (input.isBlank()) {
            _uiState.update {
                it.copy(
                    outputText = "",
                    suggestions = emptyList(),
                    selectedSuggestionIndex = 0,
                    isLoading = false,
                    errorMessage = null
                )
            }
            return
        }

        if (mode == InputScriptMode.ENGLISH) {
            when (
                val converted = convertTextUseCase(
                    input = input,
                    mode = InputScriptMode.ENGLISH,
                    targetLanguage = language
                )
            ) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        outputText = converted.data,
                        suggestions = listOf(
                            TransliterationSuggestion(
                                original = input,
                                converted = converted.data,
                                confidence = 1.0f
                            )
                        ),
                        selectedSuggestionIndex = 0,
                        isLoading = false,
                        errorMessage = null
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = converted.message)
                }
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        when (val result = getSuggestionsUseCase(input = input, targetLanguage = language)) {
            is AppResult.Success -> {
                val list = result.data
                _uiState.update {
                    it.copy(
                        suggestions = list,
                        outputText = list.firstOrNull()?.converted.orEmpty(),
                        selectedSuggestionIndex = 0,
                        isLoading = false,
                        errorMessage = null
                    )
                }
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
