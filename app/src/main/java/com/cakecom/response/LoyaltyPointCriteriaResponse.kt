package com.cakecom.response
import com.google.gson.annotations.SerializedName


data class  LoyaltyPointCriteriaResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?, // Loyalty Points Criteria retrieved successfully
    @SerializedName("success")
    val success: Boolean? // true
) {
    data class Data(
        @SerializedName("earnPercent")
        val earnPercent: Double?, // 10
        @SerializedName("maxEarn")
        val maxEarn: Double?, // 3
        @SerializedName("maxRedeem")
        val maxRedeem: Double?, // 10
        @SerializedName("minRedeem")
        val minRedeem: Double?, // 5
        @SerializedName("pointValue")
        val pointValue: Double? // 10
    )
}