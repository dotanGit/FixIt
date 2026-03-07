package com.example.fixit.data.networking

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ProfanityAuthInterceptor(): Interceptor{

    companion object{
        private const val API_KEY = "JFyzFuSwc3fYWHctFU5Qz7medOg9Y6SSEyn2DlRb"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader("X-Api-Key", API_KEY)
            .addHeader("accept", "application/json")
            .build()
        return chain.proceed(request)
    }
}

object NetworkClient {

    private val okHttpClient : OkHttpClient by lazy{
        OkHttpClient.Builder()
            .addInterceptor(ProfanityAuthInterceptor())
            .build()
    }

    val profanityAppClient: ProfanityClient by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.api-ninjas.com/v1/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ProfanityClient::class.java)
    }

    val diceBearClient: DiceBearClient by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.dicebear.com/")
            .build()
        retrofit.create(DiceBearClient::class.java)
    }

}