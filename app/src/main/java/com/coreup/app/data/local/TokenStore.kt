package com.coreup.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("coreup_prefs")

@Singleton
class TokenStore @Inject constructor(@ApplicationContext private val context: Context) {
    private val TOKEN_KEY       = stringPreferencesKey("auth_token")
    private val SAVED_EMAIL_KEY = stringPreferencesKey("saved_email")
    private val REMEMBER_KEY    = booleanPreferencesKey("remember_me")
    private val USER_ID_KEY     = intPreferencesKey("user_id")

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[TOKEN_KEY] }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { it[TOKEN_KEY] = token }
    }

    suspend fun clearToken() {
        context.dataStore.edit { it.remove(TOKEN_KEY) }
    }

    suspend fun savedEmail(): String = context.dataStore.data.first()[SAVED_EMAIL_KEY] ?: ""
    suspend fun rememberMe(): Boolean = context.dataStore.data.first()[REMEMBER_KEY] ?: false

    suspend fun saveRememberMe(email: String, remember: Boolean) {
        context.dataStore.edit {
            it[REMEMBER_KEY] = remember
            if (remember) it[SAVED_EMAIL_KEY] = email
            else it.remove(SAVED_EMAIL_KEY)
        }
    }

    suspend fun saveUserId(id: Int) {
        context.dataStore.edit { it[USER_ID_KEY] = id }
    }

    suspend fun getUserId(): Int = context.dataStore.data.first()[USER_ID_KEY] ?: 0
}
