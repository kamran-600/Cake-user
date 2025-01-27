package com.cakecom.request


import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("countryCode")
    val countryCode: String?,
    @SerializedName("phoneNumber")
    val phoneNumber: String?
)