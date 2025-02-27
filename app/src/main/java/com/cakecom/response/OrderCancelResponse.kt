package com.cakecom.response




data class OrderCancelResponse(
    val success: Boolean,
    val message: String,
    val data: OrderCancelOrderData
)

data class OrderCancelOrderData(
    val cardMessage: OrderCancelCardMessage,
    val loyaltyPointsEarned: Double,
    val _id: String,
    val userId: OrderCancelUser,
    val address: Address,
    val cartItems: List<OrderCancelCartItem>,
    val loyaltyPoints: Double,
    val deliveryDate: String,
    val timeSlot: String,
    val promoCode: OrderCancelPromoCode,
    val promoDiscount: Double,
    val price: Double,
    val deliveryFee: Double,
    val transactionId: String,
    val paymentOption: String,
    val isRefunded: Boolean,
    val isRated: Boolean,
    val status: Int,
    val paymentResponse: List<Any>,
    val createdAt: String,
    val updatedAt: String,
    val orderId: String,
    val confirmedOn: String,
    val deliveryBoyAssignedOn: String,
    val deliveryPartnerId: String,
    val canceledOn: String,
    val canceledReason: String
)

data class OrderCancelCardMessage(
    val from: String,
    val to: String,
    val additionalMessage: String
)

data class OrderCancelUser(
    val location: OrderCancelLocation,
    val _id: String,
    val profileImg: String?,
    val name: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val countryCode: String,
    val phoneNumber: String,
    val language: String,
    val loyaltyPoints: Int,
    val wallet: Int,
    val orders: List<Any>,
    val otpExpTime: String,
    val isOtpVerified: Boolean,
    val lastLogin: Long,
    val otpVerified: Boolean,
    val deviceToken: String,
    val deviceType: Int,
    val mobileNumber: String,
    val id: String
)

data class OrderCancelLocation(
    val type: String,
    val coordinates: List<Double>
)

data class Address(
    val location: OrderCancelLocation,
    val _id: String,
    val userId: String,
    val recipientName: String,
    val type: Int,
    val residenceNumber: String,
    val street: String,
    val area: String,
    val houseNo: String,
    val additionalInfo: String,
    val countryCode: String,
    val mobileNumber: String,
    val latitude: Double,
    val longitude: Double,
    val save: Boolean,
    val isDeleted: Boolean
)

data class OrderCancelCartItem(
    val _id: String,
    val user: String,
    val product: OrderCancelProduct,
    val shape: OrderCancelShape,
    val flavour: OrderCancelFlavour,
    val colour: OrderCancelColour,
    val toppings: List<OrderCancelTopping>,
    val writeOnCake: String,
    val printOnCake: String,
    val quantity: Int,
    val orderPlaced: Boolean,
    val unitPrice: Int,
    val totalPrice: Int,
    val createdAt: String,
    val updatedAt: String
)

data class OrderCancelProduct(
    val _id: String,
    val type: String,
    val titleEn: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val price: Int,
    val discount: Int,
    val images: List<String>,
    val category: String,
    val subcategories: List<String>,
    val inStock: Boolean,
    val skuLimit: Int,
    val availableQuantity: Int,
    val averageRating: Double,
    val ratings: List<Any>
)

data class OrderCancelShape(
    val dimensions: OrderCancelDimensions,
    val weight: Int,
    val people: Int,
    val _id: String,
    val image: String,
    val nameEn: String,
    val nameAr: String,
    val price: Int
)

data class OrderCancelDimensions(
    val length: Int,
    val width: Int,
    val height: Int
)

data class OrderCancelFlavour(
    val _id: String,
    val image: String,
    val nameEn: String,
    val nameAr: String,
    val price: Int
)

data class OrderCancelColour(
    val _id: String,
    val colourCode: String
)

data class OrderCancelTopping(
    val _id: String,
    val image: String,
    val nameEn: String,
    val nameAr: String,
    val category: String,
    val price: Int
)

data class OrderCancelPromoCode(
    val _id: String,
    val promoCode: String,
    val descEn: String,
    val descAr: String,
    val discountPercentage: Int,
    val discountUpTo: Int,
    val minValue: Int,
    val startDate: String,
    val endDate: String,
    val active: Boolean
)
