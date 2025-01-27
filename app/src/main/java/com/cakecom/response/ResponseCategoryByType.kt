package com.cakecom.response

data class ResponseCategoryByType(
    val `data`: ArrayList<Data>?,
    val message: String?,
    val success: Boolean?
) {
    data class Data(
        val __v: Int?,
        val _id: String?,
        val availableQuantity: Int?,
        val averageRating: String?,
        val category: Category?,
        val createdAt: String?,
        val descriptionAr: String?,
        val descriptionEn: String?,
        val discount: Int?,
        val images: List<String?>?,
        val inStock: Boolean?,
        val price: String?,
        val ratings: List<Any?>?,
        val skuLimit: Int?,
        val subcategories: List<Any?>?,
        val titleAr: String?,
        val titleEn: String?,
        val type: String?,
        val updatedAt: String?
    ) {
        data class Category(
            val _id: String?,
            val nameAr: String?,
            val nameEn: String?,
            val status: Boolean?,
            val type: String?
        )
    }
}