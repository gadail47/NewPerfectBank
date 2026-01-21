package com.example.myapplication.network.responses

data class CardResponse(
    val card_id : Int,
    val exp_month : Int,
    val exp_year : Int,
    val card_number : String,
    val card_name : String,
    var isVisible : Boolean? = false,
    var cvc : String? = "",
    var numbers : String? = "**** **** **** ****"
)