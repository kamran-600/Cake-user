package com.cakecom.response

data class GetProfileResponse(
    val `data`: Data?,
    val message: String?,
    val success: Boolean?
) {
    data class Data(
        val _id: String?,
        val accessToken: String?,
        val countryCode: String?,
        val createdAt: Long?,
        val deviceToken: String?,
        val deviceType: Int?,
        val email: String?,
        val firstName: String?,
        val isBlocked: Boolean?,
        val isDeleted: Boolean?,
        val isOtpVerified: Boolean?,
        val isProfileCompleted: Boolean?,
        val language: String?,
        val lastLogin: Long?,
        val lastName: String?,
        val location: Location?,
        val loyaltyPoints: Double?,
        val name: String?,
        val notification: Boolean?,
        val orders: List<Any?>?,
        val otp: Any?,
        val otpExpTime: String?,
        val otpVerified: Boolean?,
        val phoneNumber: String?,
        val profileImg: String?,
        val updatedAt: Long?,
        val wallet: Double?,
        val wishlist: List<String?>?
    ) {
        data class Location(
            val coordinates: List<Int?>?,
            val type: String?
        )
    }
}