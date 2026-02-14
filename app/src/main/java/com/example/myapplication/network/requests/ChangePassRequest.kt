package com.example.myapplication.network.requests

data class ChangePassRequest(
    val oldpass : String,
    val newpass : String
)