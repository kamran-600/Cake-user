package com.cakecom.response
import com.google.gson.annotations.SerializedName


data class FaqResponse(
    @SerializedName("data")
    val `data`: List<Data?>?,
    @SerializedName("message")
    val message: String?, // CMS data fetched successfully
    @SerializedName("success")
    val success: Boolean? // true
) {
    data class Data(
        @SerializedName("answer")
        val answer: Answer?,
        @SerializedName("_id")
        val id: String?, // 678e47b763a87c84a20791ec
        @SerializedName("question")
        val question: Question?
    ) {
        data class Answer(
            @SerializedName("arabic")
            val arabic: String?, // non
            @SerializedName("english")
            val english: String? // anwers
        )

        data class Question(
            @SerializedName("arabic")
            val arabic: String?, // araic data
            @SerializedName("english")
            val english: String? // english content tttttt
        )
    }
}