package com.hindimate.feature.writing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.WritingAction
import com.hindimate.domain.model.WritingAssistantResult
import com.hindimate.domain.usecase.RunWritingAssistantUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WritingAssistantUiState(
    val inputText: String = "",
    val selectedAction: WritingAction = WritingAction.FORMAL_TONE,
    val targetLanguage: IndicLanguage = IndicLanguage.HINDI,
    val result: WritingAssistantResult? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class WritingAssistantViewModel @Inject constructor(
    private val runWritingAssistantUseCase: RunWritingAssistantUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WritingAssistantUiState())
    val uiState: StateFlow<WritingAssistantUiState> = _uiState.asStateFlow()

    fun onInputChanged(text: String) {
        _uiState.update { it.copy(inputText = text, errorMessage = null) }
    }

    fun onActionSelected(action: WritingAction) {
        _uiState.update { it.copy(selectedAction = action, errorMessage = null) }
        if (_uiState.value.inputText.isNotBlank()) {
            onRunAssistant()
        }
    }

    fun onLanguageSelected(language: IndicLanguage) {
        _uiState.update { it.copy(targetLanguage = language, errorMessage = null) }
        if (_uiState.value.inputText.isNotBlank()) {
            onRunAssistant()
        }
    }

    fun onApplySample(sample: String, action: WritingAction) {
        _uiState.update {
            it.copy(
                inputText = sample,
                selectedAction = action,
                errorMessage = null
            )
        }
        onRunAssistant()
    }

    fun onClear() {
        _uiState.update {
            WritingAssistantUiState(
                selectedAction = it.selectedAction,
                targetLanguage = it.targetLanguage
            )
        }
    }

    fun onRunAssistant() {
        val current = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val outcome = runWritingAssistantUseCase(
                    text = current.inputText,
                    action = current.selectedAction,
                    targetLanguage = current.targetLanguage
                )
            ) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        result = outcome.data,
                        isLoading = false,
                        errorMessage = null
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = outcome.message
                    )
                }
            }
        }
    }
}
