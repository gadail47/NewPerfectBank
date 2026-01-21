package com.example.myapplication.classes

sealed class Currency {
    constructor(name : String){
        this.name = name
    }
    val name : String
    data object USD : Currency(name ="USD")
    data object EUR : Currency (name = "EUR")
    data object NIS : Currency(name = "NIS")
    companion object {
        fun valueOf(name: String) : Currency
        {
            return when (name) {
                "USD" -> USD
                "EUR" -> EUR
                "NIS" -> NIS
                else -> throw IllegalArgumentException("Invalid currency name: $name")
            }
        }
    }
    fun getSymbol(): Char {
        return when (this) {
            USD -> '$'
            EUR -> '€'
            NIS -> '₪'
        }
    }

}