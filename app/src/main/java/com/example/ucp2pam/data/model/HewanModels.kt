package com.example.ucp2pam.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    @SerializedName("id")
    val id: Int,
    @SerializedName("nama")
    val nama: String,
    @SerializedName("jenis")
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    @SerializedName("harga")
    val harga: Int,
    @SerializedName("status")
    val status: String
)

data class HewanRequest(
    @SerializedName("nama")
    val nama: String,
    @SerializedName("jenis")
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    @SerializedName("harga")
    val harga: Int,
    @SerializedName("status")
    val status: String
)

data class HewanListResponse(
    @SerializedName("success")
    val success: Boolean? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: List<Hewan> = emptyList()
)

data class HewanSingleResponse(
    @SerializedName("success")
    val success: Boolean? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: Hewan? = null
)

data class BaseResponse(
    @SerializedName("success")
    val success: Boolean? = null,
    @SerializedName("message")
    val message: String? = null
)
