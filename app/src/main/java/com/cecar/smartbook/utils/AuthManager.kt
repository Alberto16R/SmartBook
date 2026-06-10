package com.cecar.smartbook.utils

import android.content.Context
import com.auth0.android.jwt.JWT
import com.cecar.smartbook.domain.model.UserRole
import java.util.Date

class AuthManager(
    private val context: Context
) {

    private val tokenManager =
        TokenManager(context)

    suspend fun isLoggedIn(): Boolean {

        val token =
            tokenManager.getToken()

        if (
            token.isNullOrBlank()
        ) {

            return false
        }

        return try {

            val jwt =
                JWT(token)

            val expiresAt =
                jwt.expiresAt

            if (
                expiresAt == null
            ) {

                tokenManager.clearToken()

                false

            } else {

                val isExpired =
                    expiresAt.before(
                        Date()
                    )

                if (isExpired) {

                    tokenManager.clearToken()

                    false

                } else {

                    true
                }
            }

        } catch (e: Exception) {

            tokenManager.clearToken()

            false
        }
    }

    suspend fun logout() {

        tokenManager.clearToken()
    }

    suspend fun getUserRole(): UserRole {

        val token =
            tokenManager.getToken()

        if (
            token.isNullOrBlank()
        ) {

            return UserRole.UNKNOWN
        }

        return try {

            val jwt =
                JWT(token)

            val role =
                jwt.getClaim(
                    "http://schemas.microsoft.com/ws/2008/06/identity/claims/role"
                ).asString()

            when (
                role?.uppercase()
            ) {

                "ADMIN" -> {

                    UserRole.ADMIN
                }

                "VENDEDOR" -> {

                    UserRole.VENDEDOR
                }

                else -> {

                    UserRole.UNKNOWN
                }
            }

        } catch (e: Exception) {

            UserRole.UNKNOWN
        }
    }

    suspend fun isAdmin(): Boolean {

        return getUserRole() ==
                UserRole.ADMIN
    }

    suspend fun getUserName(): String {
        val token = tokenManager.getToken()
        if (token.isNullOrBlank()) return ""
        return try {
            val jwt = JWT(token)
            jwt.getClaim("unique_name").asString() ?: jwt.getClaim("name").asString() ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}