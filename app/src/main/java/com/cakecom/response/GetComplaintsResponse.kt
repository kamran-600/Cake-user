package com.cakecom.response


import com.google.gson.annotations.SerializedName

data class GetComplaintsResponse(
    @SerializedName("data")
    val `data`: Data,
    @SerializedName("message")
    val message: String?, // Complaints retrieved successfully
    @SerializedName("success")
    val success: Boolean? // true
) {
    data class Data(
        @SerializedName("data")
        val `data`: List<Data>,
        @SerializedName("pagination")
        val pagination: Pagination?
    ) {
        data class Data(
            @SerializedName("createdAt")
            val createdAt: String?, // 2025-02-03T10:47:22.688Z
            @SerializedName("_id")
            val id: String?, // 67a09ebab6126a9ea421899c
            @SerializedName("orderId")
            val orderId: String?, // 679b1e2d1a01a10c275357f2
            @SerializedName("query")
            val query: String?, // this is my query
            @SerializedName("status")
            val status: Int?, // 0
            @SerializedName("ticketId")
            val ticketId: String?, // 463CC6B
            @SerializedName("type")
            val type: String?, // Online
            @SerializedName("updatedAt")
            val updatedAt: String?, // 2025-02-03T10:47:22.688Z
            @SerializedName("userId")
            val userId: String?, // 679775a7c89e9a3af176e8ff
            @SerializedName("__v")
            val v: Int? // 0
        )

        data class Pagination(
            @SerializedName("currentPage")
            val currentPage: Int?, // 1
            @SerializedName("pageSize")
            val pageSize: Int?, // 10
            @SerializedName("totalData")
            val totalData: Int?, // 1
            @SerializedName("totalPages")
            val totalPages: Int? // 1
        )
    }
}