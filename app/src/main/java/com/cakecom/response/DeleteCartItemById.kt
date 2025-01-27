package com.cakecom.response

data class DeleteCartItemById(
    val `data`: Any?, // null
    val message: String?, // Cart item deleted successfully
    val success: Boolean? // true
)