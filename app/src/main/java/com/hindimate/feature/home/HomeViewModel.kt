package com.hindimate.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.domain.model.TranslationHistoryItem
import com.hindimate.domain.usecase.ObserveRecentTranslationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeRecentTranslationsUseCase: ObserveRecentTranslationsUseCase
) : ViewModel() {

    val recentTranslations: StateFlow<List<TranslationHistoryItem>> =
        observeRecentTranslationsUseCase(limit = 3).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}
