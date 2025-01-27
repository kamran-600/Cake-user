package com.cakecom.response

data class GetAllAddressResponse(
    val `data`: List<Data?>?,
    val message: String?, // Addresses retrieved successfully
    val success: Boolean? // true
) {
    data class Data(
        val _id: String?, // 675287a769fb1c425b7ca02d
        val additionalInfo: String?, // Some additional Info
        val area: String?, // area
        val countryCode: String?, // +91
        val createdAt: String?, // 2024-12-06T05:12:07.820Z
        val houseNo: String?,
        val isDeleted: Boolean?, // false
        val latitude: Double?, // 28.6146234
        val location: Location?,
        val longitude: Double?, // 77.3867328
        val mobileNumber: String?, // 7082533099
        val recipientName: String?, // Ankit
        val residenceNumber: String?, // Complete address
        val save: Boolean?, // true
        val street: String?, // street
        val type: Int?, // 1
        val updatedAt: String?, // 2024-12-06T05:12:07.820Z
        val userId: String? // 67188375c25d5953ac1bfccc
    ) {
        data class Location(
            val coordinates: List<Double?>?,
            val type: String? // Point
        )
    }
}