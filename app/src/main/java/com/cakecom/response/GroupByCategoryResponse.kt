package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class GroupByCategoryResponse(
    @SerializedName("data")
    val `data`: List<Data?>?,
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
        @SerializedName("products")
        val products: List<Product?>?
    ) {
        data class Product(
            @SerializedName("averageRating")
            val averageRating: String?,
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
            val price: Double?,
            @SerializedName("titleAr")
            val titleAr: String?,
            @SerializedName("titleEn")
            val titleEn: String?
        )
    }
}