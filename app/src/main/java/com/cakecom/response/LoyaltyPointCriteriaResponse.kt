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
        val earnPercent: Int?, // 10
        @SerializedName("maxEarn")
        val maxEarn: Int?, // 3
        @SerializedName("maxRedeem")
        val maxRedeem: Int?, // 10
        @SerializedName("minRedeem")
        val minRedeem: Int?, // 5
        @SerializedName("pointValue")
        val pointValue: Int? // 10
    )
}