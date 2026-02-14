package com.example.myapplication.network.responses

data class RequestListResponse(
    val requests : List<Request>
)
data class Request(
    val id : String,
    val id_sender : String,
    val id_receiver : String,
    val amount : Double,
    val description : String,
    val bankaccount_receiver : String
)