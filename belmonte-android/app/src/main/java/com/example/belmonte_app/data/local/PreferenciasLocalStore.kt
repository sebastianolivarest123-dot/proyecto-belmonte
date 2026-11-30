package com.example.belmonte_app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

interface ThemePreferences {
    val esModoOscuroFlow: Flow<Boolean>
    suspend fun guardarModoOscuro(esOscuro: Boolean)
}

class InMemoryThemePreferences(inicial: Boolean = false) : ThemePreferences {
    private val state = MutableStateFlow(inicial)
    override val esModoOscuroFlow: Flow<Boolean> = state.asStateFlow()
    override suspend fun guardarModoOscuro(esOscuro: Boolean) {
        state.value = esOscuro
    }
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class PreferenciasLocalStore(private val context: Context) : ThemePreferences {

    companion object {
        private val KEY_MODO_OSCURO = booleanPreferencesKey("es_modo_oscuro")
    }

    override val esModoOscuroFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_MODO_OSCURO] ?: false }

    override suspend fun guardarModoOscuro(esOscuro: Boolean) {
        context.dataStore.edit { it[KEY_MODO_OSCURO] = esOscuro }
    }
}
