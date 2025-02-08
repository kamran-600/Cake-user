package com.cakecom.request


import com.google.gson.annotations.SerializedName

data class ChangeLocationRequest(
    @SerializedName("lat")
    val lat: String?, // 28.58151751602634
    @SerializedName("long")
    val long: String? // 77.39986449480055
)