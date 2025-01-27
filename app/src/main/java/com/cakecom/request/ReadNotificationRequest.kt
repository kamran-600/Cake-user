package com.cakecom.request


import com.google.gson.annotations.SerializedName

data class ReadNotificationRequest(
    @SerializedName("_id")
    val id: String?
)