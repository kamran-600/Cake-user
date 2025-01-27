package com.cakecom.response

import com.google.gson.annotations.SerializedName

data class ShapesResponse(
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
        @SerializedName("dimensions")
        val dimensions: Dimensions?,
        @SerializedName("_id")
        val id: String?,
        @SerializedName("image")
        val image: String?,
        @SerializedName("nameAr")
        val nameAr: String?,
        @SerializedName("nameEn")
        val nameEn: String?,
        @SerializedName("people")
        val people: Int?,
        @SerializedName("price")
        val price: Double?,
        @SerializedName("updatedAt")
        val updatedAt: String?,
        @SerializedName("__v")
        val v: Int?,
        @SerializedName("weight")
        val weight: Float?
    ) {
        data class Dimensions(
            @SerializedName("height")
            val height: Int?,
            @SerializedName("length")
            val length: Int?,
            @SerializedName("width")
            val width: Int?
        )
    }
}