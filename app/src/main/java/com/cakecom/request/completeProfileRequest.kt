package com.cakecom.request


import com.google.gson.annotations.SerializedName

data class completeProfileRequest(
    @SerializedName("email")
    val email: String?,
    @SerializedName("firstName")
    val firstName: String?,
    @SerializedName("lastName")
    val lastName: String?
)