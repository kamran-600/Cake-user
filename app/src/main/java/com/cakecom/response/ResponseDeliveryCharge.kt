package com.cakecom.response

data class ResponseDeliveryCharge(
    val `data`: Int?,
    val message: String?,
    val success: Boolean?
)

data class ResponseCalculateDelivery(
    val `data`: Data?,
    val message: String?,
    val success: Boolean?
) {
    data class Data(
        val availableLoyaltyPoints: String?,
        val deliveryFee: String?,
        val loyaltyPointsEarned: String?,
        val loyaltyPointsRedeemed: String?,
        val loyaltyPointsUsedValue: String?,
        val promoDiscount: String?,
        val totalPrice: String?
    )
}