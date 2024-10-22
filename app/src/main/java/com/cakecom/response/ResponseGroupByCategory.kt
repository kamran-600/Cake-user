package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class ResponseGroupByCategory(
    @SerializedName("data")
    val `data`: List<Any?>?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)