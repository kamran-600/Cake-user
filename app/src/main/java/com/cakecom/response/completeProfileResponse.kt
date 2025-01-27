package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class completeProfileResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("accessToken")
        val accessToken: String?
    )
}