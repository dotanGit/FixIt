package com.example.fixit.data.networking

import com.example.fixit.model.profanity.ProfanityResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface ProfanityClient {
        @GET("profanityfilter")
        fun checkText(
            @Query("text") text: String
        ): Call<ProfanityResponse>
    }
