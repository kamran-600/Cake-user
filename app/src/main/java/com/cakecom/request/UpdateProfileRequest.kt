package com.cakecom.request

data class UpdateProfileRequest(
    val email: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val notification: Boolean? = null,
    val profileImg : String? = null
)