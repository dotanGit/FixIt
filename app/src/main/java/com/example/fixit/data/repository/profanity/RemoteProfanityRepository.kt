package com.example.fixit.data.repository.profanity

import com.example.fixit.data.networking.NetworkClient
import com.example.fixit.model.profanity.ProfanityResponse

class RemoteProfanityRepository : ProfanityRepository {

    companion object {
        val shared = RemoteProfanityRepository()
    }

    override fun checkText(text: String): ProfanityResponse {
        val request = NetworkClient.profanityAppClient.checkText(text)
        val response = request.execute()

        return when (response.isSuccessful) {
            true -> {
                response.body() ?: ProfanityResponse(
                    original = text,
                    censored = text,
                    hasProfanity = false
                )
            }
            false -> {
                ProfanityResponse(
                    original = text,
                    censored = text,
                    hasProfanity = false
                )
            }
        }
    }
}

