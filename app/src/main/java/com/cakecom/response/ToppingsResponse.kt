package com.cakecom.response

import com.google.gson.annotations.SerializedName

data class ToppingsResponse(
    @SerializedName("data")
    val `data`: ArrayList<Data?>?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("category")
        val category: String?,
        @SerializedName("createdAt")
        val createdAt: String?,
        var selected: Boolean?,
        @SerializedName("_id")
        val id: String?,
        @SerializedName("image")
        val image: String?,
        @SerializedName("nameAr")
        val nameAr: String?,
        @SerializedName("nameEn")
        val nameEn: String?,
        @SerializedName("price")
        val price: Float?,
        @SerializedName("updatedAt")
        val updatedAt: String?,
        @SerializedName("__v")
        val v: Int?
    )
}


