package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class getSubCategoryByCategoryResponse(
    @SerializedName("data")
    val `data`: ArrayList<Data?>?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("category")
        val category: Category?,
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
    }
}