package com.cakecom.response

data class GetPromoCodeList(
    val `data`: List<Data?>?,
    val message: String?, // Promo codes retrieved successfully.
    val success: Boolean? // true
) {
    data class Data(
        val __v: Int?, // 0
        val _id: String?, // 6756abf58e39d299374cab5a
        val active: Boolean?, // true
        val createdAt: String?, // 2024-12-09T08:36:05.259Z
        val descAr: String?, // good
        val descEn: String?, // الرمز الترويجي
        val discountPercentage: Double?, // 20
        val discountUpTo: Double?, // 6.734645756867978e+22
        val endDate: String?, // 2024-12-20T18:30:00.000Z
        val minValue: Double?, // 7.64987594875476e+42
        val promoCode: String?, // AA2012
        val startDate: String?, // 2024-11-30T18:30:00.000Z
        val updatedAt: String? // 2024-12-09T08:37:55.752Z
    )
}