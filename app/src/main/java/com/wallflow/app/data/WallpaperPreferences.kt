package com.wallflow.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wallflow_prefs")

data class WallFlowState(
    val autoEnabled: Boolean = false,
    val intervalMinutes: Long = WallpaperInterval.HOUR_1.minutes,
    val target: WallpaperTarget = WallpaperTarget.BOTH,
    val shuffle: Boolean = true,
    val currentId: String = BuiltInWallpapers.items.first().id,
    val favorites: Set<String> = setOf("aurora_night", "obsidian_eclipse"),
    val queue: Set<String> = setOf("misty_ridge", "aurora_night", "obsidian_eclipse", "saturn_rings"),
    val customUris: Set<String> = emptySet()
)

class WallpaperPreferences(private val context: Context) {

    private object Keys {
        val AUTO_ENABLED = booleanPreferencesKey("auto_enabled")
        val INTERVAL_MINUTES = longPreferencesKey("interval_minutes")
        val TARGET = stringPreferencesKey("target")
        val SHUFFLE = booleanPreferencesKey("shuffle")
        val CURRENT_ID = stringPreferencesKey("current_id")
        val FAVORITES = stringSetPreferencesKey("favorites")
        val QUEUE = stringSetPreferencesKey("queue")
        val CUSTOM_URIS = stringSetPreferencesKey("custom_uris")
    }

    val stateFlow: Flow<WallFlowState> = context.dataStore.data.map { prefs ->
        WallFlowState(
            autoEnabled = prefs[Keys.AUTO_ENABLED] ?: false,
            intervalMinutes = prefs[Keys.INTERVAL_MINUTES] ?: WallpaperInterval.HOUR_1.minutes,
            target = runCatching {
                WallpaperTarget.valueOf(prefs[Keys.TARGET] ?: WallpaperTarget.BOTH.name)
            }.getOrDefault(WallpaperTarget.BOTH),
            shuffle = prefs[Keys.SHUFFLE] ?: true,
            currentId = prefs[Keys.CURRENT_ID] ?: BuiltInWallpapers.items.first().id,
            favorites = prefs[Keys.FAVORITES] ?: setOf("aurora_night", "obsidian_eclipse"),
            queue = prefs[Keys.QUEUE] ?: setOf("misty_ridge", "aurora_night", "obsidian_eclipse", "saturn_rings"),
            customUris = prefs[Keys.CUSTOM_URIS] ?: emptySet()
        )
    }

    suspend fun getSnapshot(): WallFlowState = stateFlow.first()

    suspend fun setAutoEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_ENABLED] = enabled }
    }

    suspend fun setIntervalMinutes(minutes: Long) {
        context.dataStore.edit { it[Keys.INTERVAL_MINUTES] = minutes }
    }

    suspend fun setTarget(target: WallpaperTarget) {
        context.dataStore.edit { it[Keys.TARGET] = target.name }
    }

    suspend fun setShuffle(shuffle: Boolean) {
        context.dataStore.edit { it[Keys.SHUFFLE] = shuffle }
    }

    suspend fun setCurrentId(id: String) {
        context.dataStore.edit { it[Keys.CURRENT_ID] = id }
    }

    suspend fun toggleFavorite(id: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITES] ?: setOf("aurora_night", "obsidian_eclipse")).toMutableSet()
            if (!current.add(id)) current.remove(id)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun toggleQueue(id: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.QUEUE] ?: setOf("misty_ridge", "aurora_night", "obsidian_eclipse", "saturn_rings")).toMutableSet()
            if (!current.add(id)) current.remove(id)
            prefs[Keys.QUEUE] = current
        }
    }

    suspend fun addCustomUris(uris: List<String>) {
        context.dataStore.edit { prefs ->
            val currentUris = (prefs[Keys.CUSTOM_URIS] ?: emptySet()).toMutableSet()
            val currentQueue = (prefs[Keys.QUEUE] ?: emptySet()).toMutableSet()
            uris.forEach { uri ->
                currentUris.add(uri)
                currentQueue.add("uri:$uri")
            }
            prefs[Keys.CUSTOM_URIS] = currentUris
            prefs[Keys.QUEUE] = currentQueue
        }
    }
}
