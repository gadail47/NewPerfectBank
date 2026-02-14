package com.example.myapplication.navigation.mainScreens.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.classes.Currency
import com.example.myapplication.network.API
import com.example.myapplication.network.requests.GetUserRequest
import com.example.myapplication.network.requests.SendRequestRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class RequestScreenViewModel : ViewModel() {
    var amount by mutableStateOf<String>("")
    var currencyInScreen by mutableStateOf<Currency>(Currency.USD)

    val status = mutableStateOf<userStatus>(userStatus.None)
    var selectedUser = MutableStateFlow<String?>(null)

    var phone = mutableStateOf<String>("")
    var isContactsListShow by mutableStateOf(false)
    var isCurrencyListShow by mutableStateOf(false)
    val description = MutableStateFlow<String>("")
    fun getUser(onSuccess: () -> Boolean) {
        viewModelScope.launch {
            status.value = userStatus.Loading
            val response = API.retrofitSerivce.getUserId(
                request = GetUserRequest(
                    data = phone.value
                )
            )
            if(response.isSuccessful)
            {
                status.value = userStatus.Success
                selectedUser.value = response.body()?.id
                delay(300)
                onSuccess()
            }
            else{
                status.value = userStatus.Error
            }
        }
    }
    fun sendRequest(bank_account_receiver : String)
    {
        viewModelScope.launch {
            val response = API.retrofitSerivce.sendRequest(
                SendRequestRequest(
                    id_sender = selectedUser.value!!.toInt(),
                    amount = amount.toDouble(),
                    description = description.value,
                    bank_account_receiver = bank_account_receiver
                )
            )
        }
    }
}