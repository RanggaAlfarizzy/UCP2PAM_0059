package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.model.BaseResponse
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.model.HewanSingleResponse
import com.example.ucp2pam.data.remote.ApiService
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
            jsonObject.optString("message", "Terjadi kesalahan pada server")
        } catch (e: Exception) {
            "Terjadi kesalahan pada server"
        }
    }
}
