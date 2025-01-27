package com.cakecom.response

data class ResponseLoyalty(
    val `data`: Data?,
    val message: String?,
    val success: Boolean?
) {
    data class Data(
        val earnPercent: Int?,
        val maxEarn: Int?,
        val maxRedeem: Int?,
        val minRedeem: Int?,
        val pointValue: Double?
    )
}