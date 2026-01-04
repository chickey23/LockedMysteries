package org.anuvar.lockedmysteries.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "test_status")

/**
 * Tracks test screen status persistently
 */
class TestStatusTracker(private val context: Context) {
    
    private val testStatusKey = stringPreferencesKey("test_status_")
    
    /**
     * Get test screen status
     */
    suspend fun getTestStatus(route: String): TestStatus {
        val key = stringPreferencesKey("test_status_$route")
        val statusString = context.dataStore.data.first()[key] ?: "UNTESTED"
        return try {
            TestStatus.valueOf(statusString)
        } catch (e: IllegalArgumentException) {
            TestStatus.UNTESTED
        }
    }
    
    /**
     * Update test screen status
     */
    suspend fun updateTestStatus(route: String, status: TestStatus, notes: String? = null) {
        val key = stringPreferencesKey("test_status_$route")
        context.dataStore.edit { preferences ->
            preferences[key] = status.name
            if (notes != null) {
                val notesKey = stringPreferencesKey("test_notes_$route")
                preferences[notesKey] = notes
            }
        }
    }
    
    /**
     * Reset all test statuses
     */
    suspend fun resetAllTests() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
