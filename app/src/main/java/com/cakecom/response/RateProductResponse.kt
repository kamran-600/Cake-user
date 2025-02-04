package com.cakecom.response
import com.google.gson.annotations.SerializedName


data class RateProductResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?, // Product rated successfully.
    @SerializedName("success")
    val success: Boolean? // true
) {
    data class Data(
        @SerializedName("active")
        val active: Boolean?, // true
        @SerializedName("createdAt")
        val createdAt: String?, // 2025-02-03T09:01:26.843Z
        @SerializedName("_id")
        val id: String?, // 67a085e6eb727a3b607f8553
        @SerializedName("orderId")
        val orderId: String?, // 675a9c040414a216ab31d292
        @SerializedName("productId")
        val productId: String?, // 67471a000c70c08ea9d7c372
        @SerializedName("rating")
        val rating: Double?, // 3
        @SerializedName("review")
        val review: String?, // The cake was delicious and well-decorated!
        @SerializedName("updatedAt")
        val updatedAt: String?, // 2025-02-03T09:01:26.843Z
        @SerializedName("userId")
        val userId: String?, // 679775a7c89e9a3af176e8ff
        @SerializedName("__v")
        val v: Int? // 0
    )
}