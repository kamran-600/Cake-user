package com.cakecom.response

import com.google.gson.annotations.SerializedName

data class ResponseGroupByCategory(
    @SerializedName("data")
    val `data`: ArrayList<Data?>?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("categoryId")
        val categoryId: String?,
        @SerializedName("categoryName")
        val categoryName: String?,
        @SerializedName("categoryNameAr")
        val categoryNameAr: String?,
        @SerializedName("categoryNameEn")
        val categoryNameEn: String?,
        @SerializedName("products")
        val products: ArrayList<ResponseCategoryByType.Data>?
    ) {
        data class Product(
            @SerializedName("averageRating")
            val averageRating: String?,
            @SerializedName("descriptionAr")
            val descriptionAr: String?,
            @SerializedName("descriptionEn")
            val descriptionEn: String?,
            @SerializedName("type")
            val type: String?,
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
            val ratings: List<Rating?>?,
            @SerializedName("titleAr")
            val titleAr: String?,
            @SerializedName("titleEn")
            val titleEn: String?,
            @SerializedName("wishlisted")
            val wishListed: Boolean?
        ) {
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
        }
    }
}