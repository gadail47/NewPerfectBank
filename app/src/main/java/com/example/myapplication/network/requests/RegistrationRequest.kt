package com.example.myapplication.network.requests

data class RegistrationRequest(
    val name : String,
    val surname : String,
    val mail : String,
    val phone : String,
    val password : String,

)