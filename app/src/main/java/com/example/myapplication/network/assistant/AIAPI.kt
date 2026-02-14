package com.example.myapplication.network.assistant

object AIAPI {
    val retrofitSerivce: AIAPIService by lazy{
        aiRetrofit.create(AIAPIService::class.java)
    }
}