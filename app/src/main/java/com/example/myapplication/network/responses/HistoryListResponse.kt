package com.example.myapplication.network.responses

data class HistoryList(
    val history: List<HistoryItem?>
)
data class HistoryItem(
    val id : Int,
    val amount : Double,
    val date : String
)