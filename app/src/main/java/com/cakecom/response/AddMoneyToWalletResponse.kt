package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class AddMoneyToWalletResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?, // Money added to wallet successfully.
    @SerializedName("success")
    val success: Boolean? // true
) {
    data class Data(
        @SerializedName("balance")
        val balance: Int?, // 150
        @SerializedName("transaction")
        val transaction: Transaction?
    ) {
        data class Transaction(
            @SerializedName("amount")
            val amount: Int?, // 150
            @SerializedName("date")
            val date: String?, // 2025-02-04T13:42:04.586Z
            @SerializedName("_id")
            val id: String?, // 67a2192ce267ec701bb78830
            @SerializedName("paymentMethod")
            val paymentMethod: String?, // card
            @SerializedName("transactionId")
            val transactionId: Int?, // 5979751
            @SerializedName("transactionType")
            val transactionType: String? // credit
        )
    }
}