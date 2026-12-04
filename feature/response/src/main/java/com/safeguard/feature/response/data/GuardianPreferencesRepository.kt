package com.safeguard.feature.response.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.safeguard.core.model.GuardianContact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

private val Context.guardianDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "safeguard_guardians"
)

/**
 * Placeholder Zero-Cloud repository backed by Jetpack DataStore Preferences
 * for storing guardian contacts locally on-device.
 */
class GuardianPreferencesRepository(
    private val context: Context
) {
    val guardians: Flow<List<GuardianContact>> = flowOf(emptyList())

    suspend fun saveGuardian(contact: GuardianContact) {
        // TODO: Persist guardian contact in context.guardianDataStore.
    }

    suspend fun removeGuardian(contactId: String) {
        // TODO: Remove guardian contact from context.guardianDataStore.
    }
}
