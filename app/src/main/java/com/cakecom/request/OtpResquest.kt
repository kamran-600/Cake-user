package com.cakecom.request


import com.google.gson.annotations.SerializedName

data class OtpResquest(
    @SerializedName("otp")
    val otp: Int?
)