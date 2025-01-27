package com.user.busbooking.utils


data class ErrorBean(
    val success: Boolean,
    val message: String,
    val data: List<Any> // or replace with the correct type
)