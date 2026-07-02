package com.cakecom.response




data class AllOrderOrderResponse(
    val `data`: List<AllOrderOrderData>,
    val message: String,
    val success: Boolean
)

data class AllOrderOrderData(
    val _id: String,
    val acceptedToPickupOn: String,
    val address: Address,
    val cardMessage: AllOrderCardMessage,
    val cartItems: List<AllOrderCartItem>,
    val confirmedOn: String,
    val createdAt: String,
    val deliveredOn: String,
    val deliveryBoyAssignedOn: String,
    val deliveryDate: String,
    val deliveryFee: Double,
    val deliveryPartnerId: String,
    val isRated: Boolean,
    val isRefunded: Boolean,
    val loyaltyPoints: Double,
    val loyaltyPointsEarned: Double,
    val orderId: String,
    val paymentOption: String,
    val paymentResponse: List<Any>,
    val pickedForDeliveryOn: String,
    val price: String,
    val promoCode: String,
    val promoDiscount: String,
    val status: Int,
    val timeSlot: String,
    val transactionId: String,
    val updatedAt: String,
    val userId: String
)

data class AllOrderAddress(
    val _id: String,
    val additionalInfo: String,
    val area: String,
    val countryCode: String,
    val houseNo: String,
    val isDeleted: Boolean,
    val latitude: Double,
    val location: AllOrderLocation,
    val longitude: Double,
    val mobileNumber: String,
    val recipientName: String,
    val residenceNumber: String,
    val save: Boolean,
    val street: String,
    val type: Int,
    val userId: String
)

data class AllOrderCardMessage(
    val additionalMessage: String,
    val from: String,
    val to: String
)

data class AllOrderCartItem(
    val _id: String,
    val colour: AllOrderColour,
    val createdAt: String,
    val flavour: AllOrderFlavour,
    val orderPlaced: Boolean,
    val printOnCake: String,
    val product: AllOrderProduct,
    val quantity: Int,
    val shape: AllOrderShape,
    val toppings: List<AllOrderTopping>,
    val totalPrice: Double,
    val unitPrice: Double,
    val updatedAt: String,
    val user: String,
    val writeOnCake: String
)

data class AllOrderLocation(
    val coordinates: List<Double>,
    val type: String
)

data class AllOrderColour(
    val _id: String,
    val colourCode: String
)

data class AllOrderFlavour(
    val _id: String,
    val image: String,
    val nameAr: String,
    val nameEn: String,
    val price: Double
)

data class AllOrderProduct(
    val _id: String,
    val availableQuantity: Int,
    val averageRating: Double,
    val category: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val discount: Int,
    val images: List<String>,
    val inStock: Boolean,
    val price: Int,
    val ratings: List<AllOrderRating>,
    val skuLimit: Int,
    val subcategories: List<String>,
    val titleAr: String,
    val titleEn: String,
    val type: String
)

data class AllOrderShape(
    val _id: String,
    val dimensions: AllOrderDimensions,
    val image: String,
    val nameAr: String,
    val nameEn: String,
    val people: Int,
    val price: Int,
    val weight: Int
)

data class AllOrderTopping(
    val _id: String,
    val category: String,
    val image: String,
    val nameAr: String,
    val nameEn: String,
    val price: Int
)

data class AllOrderRating(
    val _id: String,
    val rating: Double,
    val review: String,
    val userId: String
)

data class AllOrderDimensions(
    val height: Int,
    val length: Int,
    val width: Int
)
