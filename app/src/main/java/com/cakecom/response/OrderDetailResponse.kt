package com.cakecom.response

import com.google.gson.annotations.SerializedName


data class OrderDetailResponse(
    val success: Boolean,
    val message: String,
    val data: OrderDetaiOrderData
)

data class OrderDetaiOrderData(
    val cardMessage: OrderDetailCardMessage,
    val _id: String,
    val userId: String,
    val address: OrderDetailAddress,
    val cartItems: List<OrderDetailCartItem>,
    val loyaltyPoints: Double,
    val loyaltyPointsEarned: Double,
    val deliveryDate: String,
    val timeSlot: String,
    val promoCode: String?,
    val promoDiscount: Double,
    val price: Double,
    val deliveryFee: Double,
    val transactionId: String,
    val paymentOption: String,
    val isRefunded: Boolean,
    val isRated: Boolean,
    val status: Int,
    val paymentResponse: List<Any>, // Define structure if known
    val createdAt: String,
    val updatedAt: String,
    val orderId: String,
    val confirmedOn: String?,
    val deliveryBoyAssignedOn: String?,
    val acceptedToPickupOn: String?,
    val pickedForDeliveryOn: String?,
    val deliveredOn: String?,
    val deliveryPartnerId: String?,
    val productRatings: List<ProductRating>,
    val deliveryBoyRating: DeliveryBoyRating?

)


data class ProductRating(
    val active: Boolean?,
    val createdAt: String?,
    val _id: String?,
    val orderId: String?,
    val productId: String?,
    val rating: Double?,
    val review: String?,
    val updatedAt: String?,
    val userId: String?,
    val __v: Int?
)


data class DeliveryBoyRating(
    val active: Boolean?,
    val createdAt: String?,
    val deliveryBoyId: String?,
    val _id: String?,
    val orderId: String?,
    val rating: Double?,
    val review: String?,
    val updatedAt: String?,
    val userId: String?,
    val __v: Int?
)


data class OrderDetailCardMessage(
    val from: String,
    val to: String,
    val additionalMessage: String
)

data class OrderDetailAddress(
    val location: OrderDetailLocation,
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

data class OrderDetailLocation(
    val type: String,
    val coordinates: List<Double>
)

data class OrderDetailCartItem(
    val _id: String,
    val user: String,
    val product: OrderDetailProduct,
    val shape: OrderDetailShape,
    val flavour: OrderDetailFlavour,
    val colour: OrderDetailColour,
    val toppings: List<OrderDetailTopping>,
    val writeOnCake: String,
    val printOnCake: String,
    val quantity: Int,
    val orderPlaced: Boolean,
    val unitPrice: Double,
    val totalPrice: Double,
    val createdAt: String,
    val updatedAt: String
)

data class OrderDetailProduct(
    val _id: String,
    val type: String,
    val titleEn: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val price: Double,
    val discount: Double,
    val images: List<String>,
    val category: String,
    val subcategories: List<String>,
    val inStock: Boolean,
    val skuLimit: Int,
    val availableQuantity: Int,
    val averageRating: Double,
    val ratings: List<Rating>?
)

data class Rating(
    @SerializedName("_id")
    val id: String?, // 6749733eedf1198324fc1780
    @SerializedName("rating")
    val rating: Double?, // 4.5
    @SerializedName("review")
    val review: String?, // The cake was delicious and well-decorated!
    @SerializedName("userId")
    val userId: String? // 674444b8ad431152c77fdd2a
)

data class OrderDetailShape(
    val dimensions: OrderDetailDimensions,
    val weight: Int,
    val people: Int,
    val _id: String,
    val image: String,
    val nameEn: String,
    val nameAr: String,
    val price: Double
)

data class OrderDetailDimensions(
    val length: Int,
    val width: Int,
    val height: Int
)

data class OrderDetailFlavour(
    val _id: String,
    val image: String,
    val nameEn: String,
    val nameAr: String,
    val price: Double
)

data class OrderDetailColour(
    val _id: String,
    val colourCode: String
)

data class OrderDetailTopping(
    val _id: String,
    val image: String,
    val nameEn: String,
    val nameAr: String,
    val category: String,
    val price: Double
)

