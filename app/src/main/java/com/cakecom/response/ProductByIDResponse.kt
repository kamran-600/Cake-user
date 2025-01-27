package com.cakecom.response

import com.google.gson.annotations.SerializedName

data class ProductByIDResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("product")
        val product: Product?,
        @SerializedName("suggestions")
        val suggestions: ArrayList<Suggestion>?,
        val suggestedProducts: ArrayList<Suggestion>?
    ) {
        data class Product(
            @SerializedName("availableQuantity")
            val availableQuantity: Int?,
            @SerializedName("averageRating")
            val averageRating: String?,
            @SerializedName("category")
            val category: Category?,
            @SerializedName("createdAt")
            val createdAt: String?,
            @SerializedName("descriptionAr")
            val descriptionAr: String?,
            @SerializedName("descriptionEn")
            val descriptionEn: String?,
            @SerializedName("discount")
            val discount: Float?,
            @SerializedName("_id")
            val id: String?,
            @SerializedName("images")
            val images: ArrayList<String>?,
            @SerializedName("inStock")
            val inStock: Boolean?,
            @SerializedName("price")
            val price: Float?,
            @SerializedName("ratings")
            val ratings: List<Rating?>?,
            @SerializedName("skuLimit")
            val skuLimit: Int?,
            @SerializedName("subcategories")
            val subcategories: List<Subcategory?>?,
            @SerializedName("titleAr")
            val titleAr: String?,
            @SerializedName("titleEn")
            val titleEn: String?,
            @SerializedName("type")
            val type: String?,
            @SerializedName("updatedAt")
            val updatedAt: String?,
            @SerializedName("__v")
            val v: Int?,
            @SerializedName("wishlisted")
            val wishlisted: Boolean?
        ) {
            data class Category(
                @SerializedName("createdAt")
                val createdAt: String?,
                @SerializedName("_id")
                val id: String?,
                @SerializedName("nameAr")
                val nameAr: String?,
                @SerializedName("nameEn")
                val nameEn: String?,
                @SerializedName("status")
                val status: Boolean?,
                @SerializedName("type")
                val type: String?,
                @SerializedName("updatedAt")
                val updatedAt: String?,
                @SerializedName("__v")
                val v: Int?
            )

            data class Rating(
                @SerializedName("_id")
                val id: String?,
                @SerializedName("rating")
                val rating: Float?,
                @SerializedName("review")
                val review: String?,
                @SerializedName("userId")
                val userId: String?
            )

            data class Subcategory(
                @SerializedName("category")
                val category: String?,
                @SerializedName("createdAt")
                val createdAt: String?,
                @SerializedName("_id")
                val id: String?,
                @SerializedName("nameAr")
                val nameAr: String?,
                @SerializedName("nameEn")
                val nameEn: String?,
                @SerializedName("status")
                val status: Boolean?,
                @SerializedName("updatedAt")
                val updatedAt: String?,
                @SerializedName("__v")
                val v: Int?
            )
        }

        data class Suggestion(
            @SerializedName("availableQuantity")
            val availableQuantity: Int?,
            @SerializedName("averageRating")
            val averageRating: String?,
            @SerializedName("category")
            val category: String?,
            @SerializedName("createdAt")
            val createdAt: String?,
            @SerializedName("descriptionAr")
            val descriptionAr: String?,
            @SerializedName("descriptionEn")
            val descriptionEn: String?,
            @SerializedName("discount")
            val discount: Float?,
            @SerializedName("_id")
            val id: String?,
            @SerializedName("images")
            val images: List<String?>?,
            @SerializedName("inStock")
            val inStock: Boolean?,
            @SerializedName("price")
            val price: Float?,
            @SerializedName("ratings")
            val ratings: List<Any?>?,
            @SerializedName("skuLimit")
            val skuLimit: Int?,
            @SerializedName("subcategories")
            val subcategories: List<String?>?,
            @SerializedName("titleAr")
            val titleAr: String?,
            @SerializedName("titleEn")
            val titleEn: String?,
            @SerializedName("type")
            val type: String?,
            @SerializedName("updatedAt")
            val updatedAt: String?,
            @SerializedName("__v")
            val v: Int?
        )
    }
}


