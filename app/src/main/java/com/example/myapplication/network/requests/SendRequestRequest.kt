package com.example.myapplication.network.requests

data class SendRequestRequest(
    val id_sender : Int,
    val amount : Double,
    val description : String,
    val bank_account_receiver : String
)