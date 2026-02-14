package com.example.myapplication.network

object API {
    val retrofitSerivce: APIService by lazy{
        retrofit.create(APIService::class.java)
    }

}