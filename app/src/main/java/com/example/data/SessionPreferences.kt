package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "maths_challenge_session")

class SessionPreferences(private val context: Context) {
    private val keyActiveUserId = longPreferencesKey("active_user_id")
    private val keyPreferredLang = stringPreferencesKey("preferred_lang")

    val activeUserIdFlow: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
        val id = prefs[keyActiveUserId] ?: -1L
        if (id > 0L) id else null
    }

    val preferredLangFlow: Flow<String> = context.sessionDataStore.data.map { prefs ->
        prefs[keyPreferredLang] ?: "en"
    }

    suspend fun setActiveUserId(userId: Long?) {
        context.sessionDataStore.edit { prefs ->
            if (userId == null || userId <= 0L) {
                prefs.remove(keyActiveUserId)
            } else {
                prefs[keyActiveUserId] = userId
            }
        }
    }

    suspend fun setPreferredLanguage(lang: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[keyPreferredLang] = if (lang == "hi") "hi" else "en"
        }
    }
}
