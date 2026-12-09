package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.SessionManager
import com.example.ucp2pam.data.model.AuthResponse
import com.example.ucp2pam.data.model.LoginRequest
import com.example.ucp2pam.data.model.RegisterRequest
import com.example.ucp2pam.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    val tokenFlow: Flow<String?> = sessionManager.tokenFlow
    val usernameFlow: Flow<String?> = sessionManager.usernameFlow

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = apiService.login(LoginRequest(email = email, password = password))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val token = body.token
                    val username = body.user?.username ?: ""
                    if (!token.isNullOrEmpty()) {
                        sessionManager.saveSession(token, username)
                    }
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response body kosong"))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<AuthResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(username = username, email = email, password = password)
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response body kosong"))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getToken(): String? = sessionManager.getToken()

    suspend fun getUsername(): String? = sessionManager.getUsername()

    private fun parseErrorMessage(errorBody: String?): String {
        if (errorBody.isNullOrEmpty()) return "Terjadi kesalahan pada server"
        return try {
            val jsonObject = JSONObject(errorBody)

            // 1. Cek key "message"
            if (jsonObject.has("message") && !jsonObject.isNull("message")) {
                val msg = jsonObject.optString("message")
                if (msg.isNotBlank()) return msg
            }

            // 2. Cek key "error"
            if (jsonObject.has("error") && !jsonObject.isNull("error")) {
                val errorOpt = jsonObject.opt("error")
                if (errorOpt is String && errorOpt.isNotBlank()) {
                    return errorOpt
                } else if (errorOpt is JSONObject) {
                    val msg = errorOpt.optString("msg", errorOpt.optString("message"))
                    if (msg.isNotBlank()) return msg
                }
            }

            // 3. Cek key "errors" (Array atau Object)
            if (jsonObject.has("errors") && !jsonObject.isNull("errors")) {
                val errorsOpt = jsonObject.opt("errors")
                if (errorsOpt is JSONArray && errorsOpt.length() > 0) {
                    val firstError = errorsOpt.get(0)
                    if (firstError is JSONObject) {
                        val msg = firstError.optString("msg", firstError.optString("message"))
                        if (msg.isNotBlank()) return msg
                    } else if (firstError is String && firstError.isNotBlank()) {
                        return firstError
                    }
                } else if (errorsOpt is JSONObject) {
                    val keys = errorsOpt.keys()
                    if (keys.hasNext()) {
                        val key = keys.next()
                        val valOpt = errorsOpt.get(key)
                        if (valOpt is String && valOpt.isNotBlank()) return valOpt
                        if (valOpt is JSONArray && valOpt.length() > 0) {
                            return valOpt.getString(0)
                        } else if (valOpt is JSONObject) {
                            val msg = valOpt.optString("msg", valOpt.optString("message"))
                            if (msg.isNotBlank()) return msg
                        }
                    }
                }
            }

            "Terjadi kesalahan pada server"
        } catch (e: Exception) {
            "Terjadi kesalahan pada server"
        }
    }
}
