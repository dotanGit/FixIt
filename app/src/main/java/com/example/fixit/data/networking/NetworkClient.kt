package com.example.fixit.data.networking

import retrofit2.Retrofit


object NetworkClient {


    val diceBearClient: DiceBearClient by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.dicebear.com/")
            .build()
        retrofit.create(DiceBearClient::class.java)
    }

}