package com.cakecom.request


import com.google.gson.annotations.SerializedName

data class OtpResquest(
    @SerializedName("otp")
    val otp: Int?,
    @SerializedName("deviceToken")
    val deviceToken: String?,
    @SerializedName("deviceType")
    val deviceType: Int?,

    )

data class OtpRequest(val otp: Int)