package com.cakecom.response
import com.google.gson.annotations.SerializedName

data class UploadFileResponse(
    @SerializedName("files")
    val files: ArrayList<String?>?,
    @SerializedName("message")
    val message: String?
)


