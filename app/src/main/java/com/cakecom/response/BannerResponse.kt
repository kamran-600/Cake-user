package com.cakecom.response

data class BannerResponse(
    val `data`: List<Data?>?,
    val message: String?, // Offer Banners fetched successfully
    val success: Boolean? // true
) {
    data class Data(
        val __v: Int?, // 0
        val _id: String?, // 6748b03cb67fe5ff6fd4caae
        val bannerImage: String?, // https://cakecom-bucket.s3.me-south-1.amazonaws.com/Uploads/Admin/1732816888710_Screenshot 2024-10-18 162705.png
        val category: Category?,
        val createdAt: String?, // 2024-11-28T18:02:36.200Z
        val endDate: String?, // 2024-12-11T18:30:00.000Z
        val products: List<Any?>?,
        val startDate: String?, // 2024-11-28T18:30:00.000Z
        val subCategory: SubCategory?,
        val titleAr: String?,
        val titleEn: String?, // new offer hai g
        val type: String?, // cake
        val updatedAt: String? // 2024-11-29T09:34:05.398Z
    ) {
        data class Category(
            val _id: String?, // 67444d69ad431152c77fe475
            val nameAr: String?, // كعك الفواكه
            val nameEn: String?, // Fruit Cakes
            val status: Boolean?, // true
            val type: String? // cake
        )

        data class SubCategory(
            val _id: String?, // 674806a1640b98fef699d74b
            val category: String?, // 67444d69ad431152c77fe475
            val nameAr: String?, // نوتيلا
            val nameEn: String?, // Nutella
            val status: Boolean? // true
        )
    }
}