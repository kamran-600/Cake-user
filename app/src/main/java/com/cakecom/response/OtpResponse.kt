package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class OtpResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("accessToken")
        val accessToken: String?,
        @SerializedName("countryCode")
        val countryCode: String?,
        @SerializedName("createdAt")
        val createdAt: Long?,
        @SerializedName("deviceToken")
        val deviceToken: Any?,
        @SerializedName("deviceType")
        val deviceType: Int?,
        @SerializedName("email")
        val email: String?,
        @SerializedName("firstName")
        val firstName: String?,
        @SerializedName("_id")
        val id: String?,
        @SerializedName("isBlocked")
        val isBlocked: Boolean?,
        @SerializedName("isDeleted")
        val isDeleted: Boolean?,
        @SerializedName("isOtpVerified")
        val isOtpVerified: Boolean?,
        @SerializedName("isProfileCompleted")
        val isProfileCompleted: Boolean?,
        @SerializedName("language")
        val language: String?,
        @SerializedName("lastLogin")
        val lastLogin: Long?,
        @SerializedName("lastName")
        val lastName: String?,
        @SerializedName("loyaltyPoints")
        val loyaltyPoints: Int?,
        @SerializedName("name")
        val name: String?,
        @SerializedName("orders")
        val orders: List<Any?>?,
        @SerializedName("otp")
        val otp: Any?,
        @SerializedName("otpExpTime")
        val otpExpTime: String?,
        @SerializedName("phoneNumber")
        val phoneNumber: String?,
        @SerializedName("profileImg")
        val profileImg: String?,
        @SerializedName("updatedAt")
        val updatedAt: Long?,
        @SerializedName("wallet")
        val wallet: Int?,
        val notification : Boolean?
    )
}