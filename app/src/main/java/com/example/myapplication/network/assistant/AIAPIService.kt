package com.example.myapplication.network.assistant

import com.example.myapplication.network.client
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

private const val BASE_URL = "https://api.groq.com"
val aiRetrofit = Retrofit.Builder()
    .addConverterFactory(GsonConverterFactory.create())
    .client(client)
    .baseUrl(BASE_URL)
    .build()

interface AIAPIService {
@POST("/openai/v1/chat/completions")
suspend fun getResponse(
    @Header("Authorization") token : String = "Bearer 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",
    @Body aiRequest: AiRequest
) : Response<AiResponse>

}