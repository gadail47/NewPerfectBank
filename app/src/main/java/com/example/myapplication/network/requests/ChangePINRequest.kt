package com.example.myapplication.network.requests

data class ChangePINRequest(
    val newpin : String,
    val oldpin : String
)