package com.cakecom.response

import com.user.darb_driver.utils.Duration

data class GetAllCartAItemResponse(
    val `data`: List<Data?>?,
    val message: String?, // Cart items retrieved successfully
    val success: Boolean? // true
) {
    data class Data(
        val _id: String?, // 6752f601258fadbdfbe95cc8
        val colour: Colour?,
        val combinationImage : String, //last combination Image
        val createdAt: String?, // 2024-12-06T13:02:57.937Z
        val flavour: Flavour?,
        val orderPlaced: Boolean?, // false
        val printOnCake: String?, // https://cakecom-bucket.s3.me-south-1.amazonaws.com/Uploads/User/1733484130556_WhatsApp_Image_2024-03-19_at_10.23.35_PM_1-resized_1_100.jpg
        val product: Product?,
        val quantity: Int?, // 1
        val shape: Shape?,
        val toppings: List<Topping?>?,
        val totalPrice: Double?, // 1163
        val unitPrice: Double?, // 1163
        val updatedAt: String?, // 2024-12-06T13:02:57.937Z
        val user: String?, // 672f0022f3ea7372cd29905a
        val writeOnCake: String? // happy
    ) {
        data class Colour(
            val _id: String?, // 67443cb1ad431152c77fd142
            val colourCode: String? // #e60f3a
        )

        data class Flavour(
            val _id: String?, // 67443b63ad431152c77fd09c
            val image: String?, // https://cakecom-bucket.s3.me-south-1.amazonaws.com/Uploads/Admin/1732524869828_Vanilla1.png
            val nameAr: String?, // فانيليا
            val nameEn: String?, // Vanilla
            val price: String? // 299
        )

        data class Product(
            val _id: String?, // 674edc771fbb8463df4c2817
            val availableQuantity: Int?, // 0
            val averageRating: String?, // 0
            val category: String?, // 67444d4cad431152c77fe46f
            val descriptionAr: String?, // testing
            val descriptionEn: String?, // testing
            val discount: Double?, // 50
            val images: List<String?>?,
            val inStock: Boolean?, // true
            val price: Double?, // 100
            val ratings: List<Any?>?,
            val skuLimit: Int?, // 10
            val subcategories: List<String?>?,
            val titleAr: String?, // test
            val titleEn: String?, // Test
            val type: String?, // cake
            val isDeleted : Boolean
        )

        data class Shape(
            val _id: String?, // 67443aabad431152c77fd053
            val dimensions: Dimensions?,
            val image: String?, // https://cakecom-bucket.s3.me-south-1.amazonaws.com/Uploads/Admin/1732524714653_small standard.png
            val nameAr: String?, // معيار صغير
            val nameEn: String?, // Small Standards
            val people: Int?, // 1
            val price: String?, // 200
            val weight: Int? // 1
        ) {
            data class Dimensions(
                val height: Int?, // 1
                val length: Int?, // 1
                val width: Int? // 1
            )
        }

        data class Topping(
            val _id: String?, // 674d4f270c1717135c5993f8
            val category: String?, // 674d4d090c1717135c5992e3
            val image: String?, // https://cakecom-bucket.s3.me-south-1.amazonaws.com/Uploads/Admin/1733120139508_color-d-4.png
            val nameAr: String?, // Ribbons
            val nameEn: String?, // Ribbons
            val price: String? // 600
        )
    }
}