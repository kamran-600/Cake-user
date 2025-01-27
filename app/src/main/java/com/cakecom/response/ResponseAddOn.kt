package com.cakecom.response

data class ResponseAddOn(
    val `data`: ArrayList<Data>?,
    val message: String?,
    val success: Boolean?
) {
    data class Data(
        val __v: Int?,
        val _id: String?,
        val createdAt: String?,
        val nameAr: String?,
        var selected: Boolean?,
        val nameEn: String?,
        val status: Boolean?,
        val type: String?,
        val updatedAt: String?
    )
}