package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.model.BaseResponse
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.model.HewanSingleResponse
import com.example.ucp2pam.data.remote.ApiService
import org.json.JSONArray
import org.json.JSONObject

class HewanRepository(private val apiService: ApiService) {

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body.data)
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

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.isSuccessful) {
                val body = response.body()
                val hewan = body?.data
                if (hewan != null) {
                    Result.success(hewan)
                } else {
                    Result.failure(Exception("Data hewan tidak ditemukan"))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createHewan(hewanRequest: HewanRequest): Result<HewanSingleResponse> {
        return try {
            val response = apiService.createHewan(hewanRequest)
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

    suspend fun updateHewan(id: Int, hewanRequest: HewanRequest): Result<HewanSingleResponse> {
        return try {
            val response = apiService.updateHewan(id, hewanRequest)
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

    suspend fun deleteHewan(id: Int): Result<BaseResponse> {
        return try {
            val response = apiService.deleteHewan(id)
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
