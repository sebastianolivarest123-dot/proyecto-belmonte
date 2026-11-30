package com.example.belmonte_app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class PreferenciasLocalStore(private val context: Context) {

    companion object {
        private val KEY_MODO_OSCURO = booleanPreferencesKey("es_modo_oscuro")
    }

    val esModoOscuroFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_MODO_OSCURO] ?: false
    }

    suspend fun guardarModoOscuro(esOscuro: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_MODO_OSCURO] = esOscuro
        }
    }
}
