package com.cecar.smartbook.data.remote.api

import android.annotation.SuppressLint
import com.cecar.smartbook.utils.SessionManager
import com.cecar.smartbook.utils.TokenManager
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.HttpHeaders

@SuppressLint("StaticFieldLeak")
lateinit var tokenManager:
        TokenManager

val AuthInterceptor = createClientPlugin(
    name = "AuthInterceptor"
) {

    onRequest { request, _ ->

        if (::tokenManager.isInitialized) {

            val token =
                tokenManager.getCachedToken()

            if (!token.isNullOrBlank()) {

                request.headers.append(
                    HttpHeaders.Authorization,
                    "Bearer $token"
                )
            }
        }
    }

    onResponse { response ->

        if (
            response.status.value == 401
        ) {

            if (::tokenManager.isInitialized) {

                tokenManager.clearToken()
            }

            SessionManager
                .onSessionExpired
                ?.invoke()
        }
    }
}