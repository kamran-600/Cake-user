package com.cakecom.request


import com.google.gson.annotations.SerializedName

data class RaiseComplaintRequest(
    val type : String?,
    @SerializedName("orderId")
    val orderId: String?, // 675a9c040414a216ab31d292
    @SerializedName("query")
    val query: String? // this is my query
)