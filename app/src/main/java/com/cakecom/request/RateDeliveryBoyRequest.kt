package com.cakecom.request


import com.google.gson.annotations.SerializedName

data class RateDeliveryBoyRequest(
    @SerializedName("deliveryBoyId")
    val deliveryBoyId: String?, // 6748211a640b98fef699ef57
    @SerializedName("orderId")
    val orderId: String?, // 675a9c040414a216ab31d292
    @SerializedName("rating")
    val rating: Double?, // 4
    @SerializedName("review")
    val review: String? // It was quick!
)