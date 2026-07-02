package com.cakecom.response
import com.google.gson.annotations.SerializedName


data class LoyaltyPointsHistoryResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?, // Transactions fetched successfully
    @SerializedName("success")
    val success: Boolean? // true
) {
    data class Data(
        @SerializedName("availablePoints")
        val availablePoints: Double?, // 0
        @SerializedName("transactions")
        val transactions: List<Transaction?>?
    ) {
        data class Transaction(
            @SerializedName("createdAt")
            val createdAt: String?, // 2025-01-30T06:37:33.836Z
            @SerializedName("_id")
            val id: String?, // 679b1e2d1a01a10c275357ff
            @SerializedName("orderId")
            val orderId: String?, // 679b1e2d1a01a10c275357f2
            @SerializedName("points")
            val points: Double?, // 0
            @SerializedName("transactionType")
            val transactionType: Int?, // 1
            @SerializedName("updatedAt")
            val updatedAt: String?, // 2025-01-30T06:37:33.836Z
            @SerializedName("userId")
            val userId: String?, // 679775a7c89e9a3af176e8ff
            @SerializedName("__v")
            val v: Int? // 0
        )
    }
}