package com.cakecom.response

import com.google.gson.annotations.SerializedName

data class ToppingsCategoryResponse(
    @SerializedName("data")
    val `data`: ArrayList<Data?>?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("createdAt")
        val createdAt: String?,
        @SerializedName("_id")
        val id: String?,
        @SerializedName("nameAr")
        val nameAr: String?,
        @SerializedName("nameEn")
        val nameEn: String?,
        @SerializedName("status")
        val status: Boolean?,
        @SerializedName("type")
        val type: String?,
        @SerializedName("updatedAt")
        val updatedAt: String?,
        @SerializedName("__v")
        val v: Int?
    )
}


