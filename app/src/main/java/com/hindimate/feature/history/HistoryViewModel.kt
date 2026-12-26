package com.hindimate.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.TranslationHistoryItem
import com.hindimate.domain.usecase.ClearTranslationHistoryUseCase
import com.hindimate.domain.usecase.DeleteHistoryItemUseCase
import com.hindimate.domain.usecase.ObserveTranslationHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val searchQuery: String = "",
    val items: List<TranslationHistoryItem> = emptyList(),
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val observeHistoryUseCase: ObserveTranslationHistoryUseCase,
    private val deleteHistoryItemUseCase: DeleteHistoryItemUseCase,
    private val clearHistoryUseCase: ClearTranslationHistoryUseCase
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val errorMessage = MutableStateFlow<String?>(null)

    private val itemsFlow = searchQuery.flatMapLatest { query ->
        observeHistoryUseCase(query)
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        searchQuery,
        itemsFlow,
        errorMessage
    ) { query, items, error ->
        HistoryUiState(
            searchQuery = query,
            items = items,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
        errorMessage.value = null
    }

    fun onDeleteItem(id: Long) {
        viewModelScope.launch {
            when (val result = deleteHistoryItemUseCase(id)) {
                is AppResult.Success -> errorMessage.value = null
                is AppResult.Error -> errorMessage.value = result.message
            }
        }
    }

    fun onClearAll() {
        viewModelScope.launch {
            when (val result = clearHistoryUseCase()) {
                is AppResult.Success -> errorMessage.value = null
                is AppResult.Error -> errorMessage.value = result.message
            }
        }
    }
}
