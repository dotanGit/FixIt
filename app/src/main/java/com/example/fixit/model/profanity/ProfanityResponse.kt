package com.example.fixit.model.profanity

import com.google.gson.annotations.SerializedName

data class ProfanityResponse(
    @SerializedName("original")
    val original: String?,

    @SerializedName("censored")
    val censored: String?,

    @SerializedName("has_profanity")
    val hasProfanity: Boolean?
)

