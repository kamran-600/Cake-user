package com.cakecom.response
import com.google.gson.annotations.SerializedName

data class UploadFileResponse(
    val data: ArrayList<String>?,
    val message: String?
)