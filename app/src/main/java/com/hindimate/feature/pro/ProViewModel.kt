package com.hindimate.feature.pro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hindimate.domain.model.EntitlementStatus
import com.hindimate.domain.model.ProPlan
import com.hindimate.domain.repository.EntitlementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProViewModel @Inject constructor(
    private val entitlementRepository: EntitlementRepository
) : ViewModel() {

    val entitlement: StateFlow<EntitlementStatus> = entitlementRepository.entitlement
    val plans: List<ProPlan> = entitlementRepository.availablePlans()

    fun refreshEntitlements() {
        viewModelScope.launch {
            entitlementRepository.refreshEntitlements()
        }
    }
}
