package com.example.myapplication.network.assistant // Убедитесь, что пакет правильный

import com.google.gson.annotations.SerializedName

/**
 * Основной класс ответа, соответствующий корневой структуре JSON от Groq API.
 */
data class AiResponse(
    // @SerializedName используется, если имя поля в Kotlin отличается от имени в JSON
    @SerializedName("choices")
    val choices: List<Choice>
)

/**
 * Представляет один элемент в списке "choices".
 */
data class Choice(
    @SerializedName("message")
    val message: MessageContent
)

/**
 * Представляет объект "message" внутри "choice".
 */
data class MessageContent(
    @SerializedName("role")
    val role: String,

    @SerializedName("content")
    val content: String // Здесь будет строка, содержащая JSON: "{\"response\":\"...\"}"
)

/**
 * Класс для парсинга вложенного JSON из поля "content".
 */
data class FinalResponse(
    @SerializedName("response")
    val response: String
)
