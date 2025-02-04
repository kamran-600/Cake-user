package com.cakecom.request
import com.google.gson.annotations.SerializedName


data class RateProductRequest(
    @SerializedName("orderId")
    val orderId: String?, // 675a9c040414a216ab31d292
    @SerializedName("productId")
    val productId: String?, // 67471a000c70c08ea9d7c372
    @SerializedName("rating")
    val rating: Double?, // 3
    @SerializedName("review")
    val review: String? // The cake was delicious and well-decorated!
)