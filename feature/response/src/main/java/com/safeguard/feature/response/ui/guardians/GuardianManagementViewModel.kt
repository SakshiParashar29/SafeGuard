package com.safeguard.feature.response.ui.guardians

import androidx.lifecycle.ViewModel
import com.safeguard.core.model.GuardianContact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * MVVM ViewModel placeholder for local Guardian Contact Management.
 */
class GuardianManagementViewModel : ViewModel() {

    private val _guardians = MutableStateFlow<List<GuardianContact>>(emptyList())
    val guardians: StateFlow<List<GuardianContact>> = _guardians.asStateFlow()
}
