package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class NotificationListRespone(
    @SerializedName("data")
    val `data`: Data?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
) {
    data class Data(
        @SerializedName("count")
        val count: Int?,
        @SerializedName("notifications")
        val notifications: ArrayList<Notification?>?
    ) {
        data class Notification(
            @SerializedName("adminId")
            val adminId: List<Any?>?,
            @SerializedName("body")
            val body: String?,
            @SerializedName("createdAt")
            val createdAt: String?,
            @SerializedName("deliveryPartnerId")
            val deliveryPartnerId: List<Any?>?,
            @SerializedName("_id")
            val id: String?,
            @SerializedName("isRead")
            val isRead: Boolean?,
            @SerializedName("messageSentBy")
            val messageSentBy: Int?,
            @SerializedName("messageSentTo")
            val messageSentTo: Int?,
            @SerializedName("title")
            val title: String?,
            @SerializedName("updatedAt")
            val updatedAt: String?,
            @SerializedName("userId")
            val userId: List<String?>?
        )
    }
}