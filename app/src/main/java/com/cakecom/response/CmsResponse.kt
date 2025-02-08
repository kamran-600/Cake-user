package com.cakecom.response
import com.google.gson.annotations.SerializedName


data class CmsResponse(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?, // Contact details fetched successfully
    @SerializedName("success")
    val success: Boolean? // true
) {
    data class Data(
        @SerializedName("arabic")
        val arabic: String?, // new arabic data used 
        @SerializedName("english")
        val english: String?, // new english data to uesd 


        // only for contactDetails
        @SerializedName("email")
        val email: String?, // sk1@gmail.com
        @SerializedName("phoneNumber")
        val phoneNumber: String? // 964325789
    )
}