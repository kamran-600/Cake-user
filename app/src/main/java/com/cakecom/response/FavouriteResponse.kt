package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class FavouriteResponse(
    @SerializedName("data")
    val `data`: List<String?>?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)