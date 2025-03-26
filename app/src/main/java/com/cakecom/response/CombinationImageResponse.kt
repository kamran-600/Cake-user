package com.cakecom.response

import com.google.gson.annotations.SerializedName

data class CombinationImageResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("colour")
        val colour: String?,
        @SerializedName("createdAt")
        val createdAt: String?,
        @SerializedName("flavour")
        val flavour: String?,
        @SerializedName("_id")
        val id: String?,
        @SerializedName("imageUrl")
        val imageUrl: String?,
        @SerializedName("shape")
        val shape: String?,
        @SerializedName("toppings")
        val toppings: ArrayList<String?>?,
        @SerializedName("updatedAt")
        val updatedAt: String?,
        @SerializedName("__v")
        val v: Int?,
        val combinedPrice : Double
    )
}