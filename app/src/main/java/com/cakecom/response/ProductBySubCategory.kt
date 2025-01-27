package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class ProductBySubCategory(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("products")
        val products: ArrayList<Product>?,
        @SerializedName("subcategories")
        val subcategories: ArrayList<Subcategory?>?
    ) {
        data class Product(
            var wishlisted: Boolean?,
            @SerializedName("averageRating")
            val averageRating: String?,
            @SerializedName("category")
            val category: Category?,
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
            @SerializedName("subcategories")
            val subcategories: List<Subcategory?>?,
            @SerializedName("titleAr")
            val titleAr: String?,
            @SerializedName("titleEn")
            val titleEn: String?,
            @SerializedName("type")
            val type: String?,
            @SerializedName("__v")
            val v: Int?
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
}