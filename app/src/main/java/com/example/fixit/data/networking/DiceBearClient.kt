package com.example.fixit.data.networking

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DiceBearClient {
    @GET("9.x/{style}/png")
    fun getAvatar(
        @Path("style") style: String,
        @Query("seed") seed: String
    ): Call<ResponseBody>
}

