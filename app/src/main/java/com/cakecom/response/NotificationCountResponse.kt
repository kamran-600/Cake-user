package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class NotificationCountResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("count")
        val count: Int?
    )
}