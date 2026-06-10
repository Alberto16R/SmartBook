package com.cecar.smartbook.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(
    name = Constants.TOKEN_PREFERENCES
)

class TokenManager(
    private val context: Context
) {

    companion object {

        private val TOKEN_KEY =
            stringPreferencesKey(
                Constants.JWT_TOKEN
            )

        private var cachedToken:
                String? = null
    }

    suspend fun saveToken(
        token: String
    ) {

        cachedToken = token

        context.dataStore.edit { preferences ->

            preferences[TOKEN_KEY] = token
        }
    }

    suspend fun getToken(): String? {

        return try {

            if (cachedToken != null) {

                return cachedToken
            }

            val preferences =
                context.dataStore.data.first()

            val token =
                preferences[TOKEN_KEY]

            cachedToken = token

            token

        } catch (e: Exception) {

            clearToken()

            null
        }
    }

    fun getCachedToken():
            String? {

        return cachedToken
    }

    suspend fun clearToken() {

        cachedToken = null

        context.dataStore.edit { preferences ->

            preferences.clear()
        }
    }

    suspend fun hasValidToken():
            Boolean {

        val token =
            getToken()

        return !token.isNullOrBlank()
    }
}