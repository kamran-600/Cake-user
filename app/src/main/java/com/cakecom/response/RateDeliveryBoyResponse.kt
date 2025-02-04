package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class RateDeliveryBoyResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?, // Delivery boy rated successfully.
    @SerializedName("success")
    val success: Boolean? // true
) {
    data class Data(
        @SerializedName("active")
        val active: Boolean?, // true
        @SerializedName("createdAt")
        val createdAt: String?, // 2025-02-03T09:04:15.897Z
        @SerializedName("deliveryBoyId")
        val deliveryBoyId: String?, // 6748211a640b98fef699ef57
        @SerializedName("_id")
        val id: String?, // 67a0868feb727a3b607f857f
        @SerializedName("orderId")
        val orderId: String?, // 675a9c040414a216ab31d292
        @SerializedName("rating")
        val rating: Double?, // 4
        @SerializedName("review")
        val review: String?, // It was quick!
        @SerializedName("updatedAt")
        val updatedAt: String?, // 2025-02-03T09:04:15.897Z
        @SerializedName("userId")
        val userId: String?, // 679775a7c89e9a3af176e8ff
        @SerializedName("__v")
        val v: Int? // 0
    )
}