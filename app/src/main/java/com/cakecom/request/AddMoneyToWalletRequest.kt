package com.cakecom.request


import com.google.gson.annotations.SerializedName

data class AddMoneyToWalletRequest(
    @SerializedName("amount")
    val amount: Int?, // 150
    @SerializedName("paymentMethod")
    val paymentMethod: String? // card
)