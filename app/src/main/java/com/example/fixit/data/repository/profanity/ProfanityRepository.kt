package com.example.fixit.data.repository.profanity

import com.example.fixit.model.profanity.ProfanityResponse

interface ProfanityRepository {
    fun checkText(text: String): ProfanityResponse
}