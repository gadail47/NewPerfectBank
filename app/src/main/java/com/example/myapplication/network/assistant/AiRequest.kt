package com.example.myapplication.network.assistant

data class AiRequest(
    val model: String = "llama-3.1-8b-instant",
    val messages: List<Message>,
    val temperature: Double = 1.0,
    val stream : Boolean = false,
    //val response_format : ResponseFormat = ResponseFormat()

)
data class Message(
    val role: String,
    val content: String

)
data class ResponseFormat(
    val type : String = "json_object"
)