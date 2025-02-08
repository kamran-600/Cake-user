package com.cakecom.response
import com.google.gson.annotations.SerializedName


data class ChangeLocationResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?, // Location updated successfully
    @SerializedName("success")
    val success: Boolean? // true
) {
    data class Data(
        @SerializedName("accessToken")
        val accessToken: String?, // eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VyUGF5bG9hZCI6InJvc2hhbkBnbWFpbC5jb20iLCJpYXQiOjE3MzgzMjA4MzB9.YhYfF08RaFtcJis0jt59kf16IrZKmKTYx2yfq2u43Xg
        @SerializedName("countryCode")
        val countryCode: String?, // +965
        @SerializedName("createdAt")
        val createdAt: Long?, // 1737724609795
        @SerializedName("deviceToken")
        val deviceToken: String?, // d0NGLEC8RdeZLDudtndYkT:APA91bGhRQsHKNagMW6k6evRgzdj4d-P--rR1Q_mdboFGJ2CTk4g_eWD3MBVW9rxPyqoT8T8HDv1LR0Cf9NGzMHr3jytMAfuiSk36-lUzApLifVeaRXHSWI
        @SerializedName("deviceType")
        val deviceType: Int?, // 1
        @SerializedName("email")
        val email: String?, // roshan@gmail.com
        @SerializedName("firstName")
        val firstName: String?, // Roshan
        @SerializedName("_id")
        val _id: String?, // 679775a7c89e9a3af176e8ff
        @SerializedName("id")
        val id: String?, // 679775a7c89e9a3af176e8ff
        @SerializedName("isBlocked")
        val isBlocked: Boolean?, // false
        @SerializedName("isDeleted")
        val isDeleted: Boolean?, // false
        @SerializedName("isProfileCompleted")
        val isProfileCompleted: Boolean?, // true
        @SerializedName("language")
        val language: String?, // en
        @SerializedName("lastLogin")
        val lastLogin: Long?, // 1738320830120
        @SerializedName("lastName")
        val lastName: String?, // kumar
        @SerializedName("location")
        val location: Location?,
        @SerializedName("loyaltyPoints")
        val loyaltyPoints: Int?, // 0
        @SerializedName("mobileNumber")
        val mobileNumber: String?, // +9657767080802
        @SerializedName("name")
        val name: Any?, // null
        @SerializedName("notification")
        val notification: Boolean?, // true
        @SerializedName("otp")
        val otp: Any?, // null
        @SerializedName("otpVerified")
        val otpVerified: Boolean?, // true
        @SerializedName("phoneNumber")
        val phoneNumber: String?, // 7767080802
        @SerializedName("profileImg")
        val profileImg: Any?, // null
        @SerializedName("updatedAt")
        val updatedAt: Long?, // 1737979346691
        @SerializedName("wishlist")
        val wishlist: List<Any?>?
    ) {
        data class Location(
            @SerializedName("coordinates")
            val coordinates: List<Double?>?,
            @SerializedName("type")
            val type: String? // Point
        )
    }
}