package com.cakecom.response

data class ResponseActiveTabs(
    val `data`: Data?,
    val message: String?,
    val success: Boolean?
) {
    data class Data(
        val cake: Boolean?,
        val flower: Boolean?
    )
}