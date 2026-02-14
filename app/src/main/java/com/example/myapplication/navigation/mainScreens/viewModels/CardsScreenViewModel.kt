package com.example.myapplication.navigation.mainScreens.viewModels

import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.App
import com.example.myapplication.classes.CardUiModel
import com.example.myapplication.navigation.mainScreens.CardStatus
import com.example.myapplication.network.API
import com.example.myapplication.network.requests.ChangeNameRequest
import com.example.myapplication.network.requests.ChangePINRequest
import com.example.myapplication.network.responses.CardResponse
import kotlinx.coroutines.launch

class CardsScreenViewModel: ViewModel() {
    val isRefreshing = mutableStateOf(false)

    var cards = mutableStateListOf<CardResponse>()
    var cardsUI = mutableStateListOf<CardUiModel>()
    var isSuccess = mutableStateOf<Boolean>(false)
    fun getCards()
    {
        viewModelScope.launch {
            val response = API.retrofitSerivce.getcards()
            if(response.isSuccessful)
            {
                val ApiCards = response.body()
//                for (card in ApiCards!!) {
//                    if(cards.contains(card) && isRefreshing.value) {
//                        cards.removeFirst()
//                        cardsUI.removeFirst()
//                    }
//                    cards.add(card)
//                    cardsUI.add(CardUiModel())
                cards.clear()
                cardsUI.clear()
                for(card in ApiCards!!){
                    cards.add(card)
                    cardsUI.add(CardUiModel())
                }

            isSuccess.value = true
            }
        }
    }


    fun getNumbers(index : Int){
        if(cardsUI[index].isNumbersShowed.value == CardStatus.Hidden)
        {
            cardsUI[index].isNumbersShowed.value = CardStatus.Loading

            (viewModelScope.launch {
                val response = API.retrofitSerivce.getnums(cards[index].card_id)
                if (response.isSuccessful) {
                    cards[index].numbers = response.body()!!.number
                    cardsUI[index].isNumbersShowed.value = CardStatus.Showed
                }
            })
        }
        else{
            cardsUI[index].isNumbersShowed.value = CardStatus.Hidden
        }
    }
    fun getCvc(index : Int)
    {
        viewModelScope.launch {
            val response = API.retrofitSerivce.getcvc(cards[index].card_id)
            if (response.isSuccessful) {
                cards[index].cvc = response.body()!!.cvc
                cardsUI[index].isCvcShowed.value = !cardsUI[index].isCvcShowed.value
            }
        }
    }
    fun BlockCard(index: Int){
        viewModelScope.launch {
            val response = API.retrofitSerivce.blockCard(cards[index].card_id)
            if (response.isSuccessful) {
                Toast.makeText(App.appContext, "Card blocked", Toast.LENGTH_SHORT).show()
                cards.removeAt(index)
                cardsUI.removeAt(index)
            }
            else
                Toast.makeText(App.appContext, "Oops, we have a problem", Toast.LENGTH_SHORT).show()
        }
    }
    fun AddCard(){
        viewModelScope.launch {
            val response = API.retrofitSerivce.createCard()
            if (response.isSuccessful) {
                Toast.makeText(
                    App.appContext,
                    "Card added, please refresh screen",
                    Toast.LENGTH_SHORT
                ).show()
                getCards()
            }
            else
                Toast.makeText(App.appContext, "Oops, we have a problem", Toast.LENGTH_SHORT).show()
        }
    }
    fun changePinCode(pinRequest: ChangePINRequest, index: Int){
        viewModelScope.launch {
            val response = API.retrofitSerivce.changePin(cards[index].card_id, pinRequest)
            if(response.isSuccessful)
                Toast.makeText(App.appContext, "PIN-Code changed", Toast.LENGTH_SHORT).show()
            else
                Toast.makeText(App.appContext, "Oops, we have a problem", Toast.LENGTH_SHORT).show()
        }
    }
    fun nameCard(name : String, index: Int) {
        viewModelScope.launch {
            val response = API.retrofitSerivce.changeName(
                cards[index].card_id,
                ChangeNameRequest(name)
            )
            if(response.isSuccessful)
                Toast.makeText(App.appContext, "Name changed", Toast.LENGTH_SHORT)
            else
                Toast.makeText(App.appContext, "Oops, we have a problem", Toast.LENGTH_SHORT).show()

        }
    }

}