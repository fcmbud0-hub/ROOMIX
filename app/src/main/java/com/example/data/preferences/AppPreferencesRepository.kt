package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.MeasureUnit
import com.example.model.PerformanceQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.roomixDataStore: DataStore<Preferences> by preferencesDataStore(name = "roomix_prefs")

data class AppPreferences(
    val onboardingCompleted: Boolean = false,
    val performanceQuality: PerformanceQuality = PerformanceQuality.BALANCED,
    val showGrid: Boolean = true,
    val snapToGrid: Boolean = false,
    val measureUnit: MeasureUnit = MeasureUnit.METERS,
    val autoSave: Boolean = true
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PERFORMANCE_QUALITY = stringPreferencesKey("performance_quality")
        val SHOW_GRID = booleanPreferencesKey("show_grid")
        val SNAP_TO_GRID = booleanPreferencesKey("snap_to_grid")
        val MEASURE_UNIT = stringPreferencesKey("measure_unit")
        val AUTO_SAVE = booleanPreferencesKey("auto_save")
    }

    val preferences: Flow<AppPreferences> = context.roomixDataStore.data.map { prefs ->
        AppPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            performanceQuality = prefs[Keys.PERFORMANCE_QUALITY]
                ?.let { name -> PerformanceQuality.entries.firstOrNull { it.name == name } }
                ?: PerformanceQuality.BALANCED,
            showGrid = prefs[Keys.SHOW_GRID] ?: true,
            snapToGrid = prefs[Keys.SNAP_TO_GRID] ?: false,
            measureUnit = prefs[Keys.MEASURE_UNIT]
                ?.let { name -> MeasureUnit.entries.firstOrNull { it.name == name } }
                ?: MeasureUnit.METERS,
            autoSave = prefs[Keys.AUTO_SAVE] ?: true
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.roomixDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setPerformanceQuality(quality: PerformanceQuality) {
        context.roomixDataStore.edit { it[Keys.PERFORMANCE_QUALITY] = quality.name }
    }

    suspend fun setShowGrid(show: Boolean) {
        context.roomixDataStore.edit { it[Keys.SHOW_GRID] = show }
    }

    suspend fun setSnapToGrid(snap: Boolean) {
        context.roomixDataStore.edit { it[Keys.SNAP_TO_GRID] = snap }
    }

    suspend fun setMeasureUnit(unit: MeasureUnit) {
        context.roomixDataStore.edit { it[Keys.MEASURE_UNIT] = unit.name }
    }

    suspend fun setAutoSave(autoSave: Boolean) {
        context.roomixDataStore.edit { it[Keys.AUTO_SAVE] = autoSave }
    }
}
