package com.cakecom.response

data class CreateAddressResponse(
    val `data`: Data?,
    val message: String?, // Address created successfully
    val success: Boolean? // true
) {
    data class Data(
        val _id: String?, // 6752921c69fb1c425b7ca094
        val additionalInfo: String?, // gxggxgxggfyfy
        val area: String?, // chgcgx
        val countryCode: String?, // +965
        val createdAt: String?, // 2024-12-06T05:56:44.506Z
        val isDeleted: Boolean?, // false
        val latitude: Double?, // 28.614576
        val location: Location?,
        val longitude: Double?, // 77.3867275
        val mobileNumber: String?, // 855554
        val recipientName: String?, // anki
        val residenceNumber: String?, // 855554
        val save: Boolean?, // true
        val houseNo: String?, // chgcgx
        val street: String?, // chgcgx
        val type: Int?, // 1
        val updatedAt: String?, // 2024-12-06T05:56:44.506Z
        val userId: String? // 67188375c25d5953ac1bfccc
    ) {
        data class Location(
            val coordinates: List<Double?>?,
            val type: String? // Point
        )
    }
}
data class CreateAddressRequest(
    val additionalInfo: String?, // Some additional Info
    val area: String?, // area
    val countryCode: String?, // +91
    val lat: Double?, // 1
    val long: Double?, // 1
    val houseNo: String?, // 7082533099
    val mobileNumber: String?, // 7082533099
    val recipientName: String?, // Ankit
    val residenceNumber: String?, // Complete address
    val save: Boolean?, // true
    val street: String?, // street
    val type: Int? // 1
)