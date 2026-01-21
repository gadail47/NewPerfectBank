package com.example.myapplication.network.responses

import com.google.gson.annotations.SerializedName

data class CheckResponse(
    @SerializedName("status")
    val status : String,
    @SerializedName("message")
    val message: String
)