package com.example.myapplication.network

import retrofit2.create

object API {
    val retrofitSerivce: APIService by lazy{
        retrofit.create(APIService::class.java)
    }

}