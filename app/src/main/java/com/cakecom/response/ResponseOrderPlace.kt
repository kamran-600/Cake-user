package com.cakecom.response

data class ResponseOrderPlace(
    val `data`: Data?,
    val message: String?,
    val success: Boolean?
) {
    data class Data(
        val _id: String?,
        val address: Address?,
        val cardMessage: CardMessage?,
        val cartItems: ArrayList<CartItem>?,
        val createdAt: String?,
        val deliveryDate: String?,
        val deliveryFee: String?,
        val isRated: Boolean?,
        val isRefunded: Boolean?,
        val loyaltyPoints: Int?,
        val orderId: String?,
        val paymentOption: String?,
        val paymentResponse: List<Any?>?,
        val price: String?,
        val promoDiscount: String?,
        val status: Int?,
        val timeSlot: String?,
        val transactionId: String?,
        val updatedAt: String?,
        val userId: UserId?
    ) {
        data class Address(
            val _id: String?,
            val additionalInfo: String?,
            val area: String?,
            val countryCode: String?,
            val createdAt: String?,
            val houseNo: String?,
            val isDeleted: Boolean?,
            val latitude: Double?,
            val location: Location?,
            val longitude: Double?,
            val mobileNumber: String?,
            val recipientName: String?,
            val residenceNumber: String?,
            val save: Boolean?,
            val street: String?,
            val type: Int?,
            val updatedAt: String?,
            val userId: String?
        ) {
            data class Location(
                val coordinates: List<Double?>?,
                val type: String?
            )
        }

        data class CardMessage(
            val additionalMessage: String?,
            val from: String?,
            val to: String?
        )

        data class CartItem(
            val _id: String?,
            val colour: Colour?,
            val createdAt: String?,
            val flavour: Flavour?,
            val orderPlaced: Boolean?,
            val printOnCake: String?,
            val product: Product?,
            val quantity: Int?,
            val shape: Shape?,
            val toppings: List<Topping?>?,
            val totalPrice: String?,
            val unitPrice: String?,
            val updatedAt: String?,
            val user: String?,
            val writeOnCake: String?
        ) {
            data class Colour(
                val _id: String?,
                val colourCode: String?
            )

            data class Flavour(
                val _id: String?,
                val image: String?,
                val nameAr: String?,
                val nameEn: String?,
                val price: String?
            )

            data class Product(
                val _id: String?,
                val availableQuantity: Int?,
                val averageRating: Double?,
                val category: String?,
                val descriptionAr: String?,
                val descriptionEn: String?,
                val discount: Int?,
                val images: List<String?>?,
                val inStock: Boolean?,
                val price: String?,
                val ratings: List<Rating?>?,
                val skuLimit: Int?,
                val subcategories: List<String?>?,
                val titleAr: String?,
                val titleEn: String?,
                val type: String?
            ) {
                data class Rating(
                    val rating: Double?,
                    val _id: String?,

                    val review: String?,
                    val userId: String?
                )
            }

            data class Shape(
                val _id: String?,
                val dimensions: Dimensions?,
                val image: String?,
                val nameAr: String?,
                val nameEn: String?,
                val people: Int?,
                val price: String?,
                val weight: Int?
            ) {
                data class Dimensions(
                    val height: Int?,
                    val length: Int?,
                    val width: Int?
                )
            }

            data class Topping(
                val _id: String?,
                val category: String?,
                val image: String?,
                val nameAr: String?,
                val nameEn: String?,
                val price: String?
            )
        }

        data class UserId(
            val _id: String?,
            val countryCode: String?,
            val deviceToken: Any?,
            val deviceType: Int?,
            val email: String?,
            val firstName: String?,
            val id: String?,
            val language: String?,
            val lastLogin: Long?,
            val lastName: String?,
            val location: Location?,
            val loyaltyPoints: Int?,
            val mobileNumber: String?,
            val name: Any?,
            val orders: List<Any?>?,
            val phoneNumber: String?,
            val profileImg: Any?
        ) {
            data class Location(
                val coordinates: List<Int?>?,
                val type: String?
            )
        }
    }
}