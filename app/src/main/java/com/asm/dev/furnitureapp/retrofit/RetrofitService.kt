package com.asm.dev.furnitureapp.retrofit

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitService {
    private val retrofit: Retrofit =
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val service: IRetrofitService by lazy {
        retrofit.create(IRetrofitService::class.java)
    }
}
