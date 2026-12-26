package com.hindimate.feature.privacy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.core.common.AppResult
import com.hindimate.domain.usecase.ClearTranslationHistoryUseCase
import com.hindimate.domain.usecase.ObserveHistoryCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PrivacyUiState(
    val savedHistoryCount: Int = 0,
    val message: String? = null
)

@HiltViewModel
class PrivacyViewModel @Inject constructor(
    observeHistoryCountUseCase: ObserveHistoryCountUseCase,
    private val clearTranslationHistoryUseCase: ClearTranslationHistoryUseCase
) : ViewModel() {

    private val feedbackMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PrivacyUiState> = combine(
        observeHistoryCountUseCase(),
        feedbackMessage
    ) { count, msg ->
        PrivacyUiState(savedHistoryCount = count, message = msg)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PrivacyUiState()
    )

    fun onDeleteAllHistory() {
        viewModelScope.launch {
            feedbackMessage.value = when (val result = clearTranslationHistoryUseCase()) {
                is AppResult.Success -> "All translation history deleted."
                is AppResult.Error -> result.message
            }
        }
    }

    fun clearFeedback() {
        feedbackMessage.value = null
    }
}
