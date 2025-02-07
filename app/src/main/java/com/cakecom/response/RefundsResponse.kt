package com.cakecom.response

data class RefundsResponse(
    val `data`: List<Data?>?,
    val message: String?,
    val success: Boolean?
) {
    data class Data(
        val __v: Int?,
        val _id: String?,
        val amount: Int?,
        val createdAt: Long?,
        val orderId: OrderId?,
        val status: String?,
        val transactionId: String?,
        val updatedAt: Long?,
        val userId: String?
    ) {
        data class OrderId(
            val _id: String?,
            val address: String?,
            val canceledOn: String?,
            val canceledReason: String?,
            val cardMessage: CardMessage?,
            val cartItems: List<String?>?,
            val createdAt: String?,
            val deliveryDate: String?,
            val deliveryFee: Int?,
            val isRated: Boolean?,
            val isRefunded: Boolean?,
            val loyaltyPoints: Int?,
            val loyaltyPointsEarned: Int?,
            val orderId: String?,
            val paymentOption: String?,
            val paymentResponse: List<Any?>?,
            val price: Int?,
            val promoDiscount: Int?,
            val status: Int?,
            val timeSlot: String?,
            val transactionId: String?,
            val updatedAt: String?,
            val userId: String?
        ) {
            data class CardMessage(
                val additionalMessage: String?,
                val from: String?,
                val to: String?
            )
        }
    }
}