package com.cakecom.response

data class AddToCartResponse(
    val `data`: Data?,
    val message: String?, // Item added to cart
    val success: Boolean? // true
) {
    data class Data(
        val _id: String?, // 6752ec68258fadbdfbe95b4d
        val colour: String?, // 67443c7bad431152c77fd136
        val createdAt: String?, // 2024-12-06T12:22:00.391Z
        val flavour: String?, // 67443b63ad431152c77fd09c
        val orderPlaced: Boolean?, // false
        val printOnCake: String?, // Print something
        val product: String?, // 674711ca0c70c08ea9d78f25
        val quantity: Int?, // 1
        val shape: String?, // 67443aabad431152c77fd053
        val toppings: List<String?>?,
        val totalPrice: String?, // 1119
        val unitPrice: String?, // 1119
        val updatedAt: String?, // 2024-12-06T12:22:00.391Z
        val user: String?, // 672234f4328f813637d617c4
        val writeOnCake: String? // Write anything
    )
}
data class AddToCartRequest(
    val colour: String?, // 67443c7bad431152c77fd136
    val flavour: String?, // 67443b63ad431152c77fd09c
    val message: String?, // just a message
    val printOnCake: String?, // Print something
    val productId: String?, // 674711ca0c70c08ea9d78f25
    val shape: String?, // 67443aabad431152c77fd053
    val toppings: ArrayList<String>,
    val writeOnCake: String?, // Write anything
    val combinationImage : String? // last combination image
)
data class RequestDeliveryCharge(
 val addressId:String
)

data class RequestCalculateCharge(
    val addressId: String?,
    val useLoyaltyPoints: Boolean?,
    val promoCodeId: String?,
)


data class RequestPlaceOrder(
    val addressId: String?,
    val cardMessage: CardMessage?,
    val deliveryDate: String?,
    var paymentOption: String?,
    val promoCodeId: String?,
    val timeSlot: String?,
    var transactionId: String?,
    val useLoyaltyPoints: Boolean?
) {
    data class CardMessage(
        val additionalMessage: String?,
        val from: String?,
        val to: String?
    )
}

data class UpdateToCartRequest(
    val colour: String?, // 67443c7bad431152c77fd136
    val flavour: String?, // 67443b63ad431152c77fd09c
    val message: String?, // just a message
    val printOnCake: String?, // Print something
    val productId: String?, // 674711ca0c70c08ea9d78f25
    val shape: String?, // 67443aabad431152c77fd053
    val toppings: ArrayList<String>,
    val writeOnCake: String?, // Write anything
    val quantity: Int?, // Write anything
    val combinationImage : String? // last combination image
)

data class MessageModel(var message: String?)