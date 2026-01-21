package com.example.myapplication.navigation.mainScreens.viewModels

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.classes.Currency
import com.example.myapplication.dataStore.CurrencyOfUser
import com.example.myapplication.network.API
import com.example.myapplication.network.requests.GetUserRequest
import com.example.myapplication.network.requests.TransferRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TransferScreenViewModel : ViewModel() {
    var currency = CurrencyOfUser.getDefaultCurrency()
    var amount by mutableStateOf<String>("")
    var balance by mutableStateOf("0.00")
    var phone = mutableStateOf<String>("")
    var isContactsListShow by mutableStateOf(false)
    var isCurrencyListShow by mutableStateOf(false)
    var currencyInScreen by mutableStateOf<Currency>(Currency.USD)

    val status = mutableStateOf<userStatus>(userStatus.None)
    val screenStatus = mutableStateOf<Status>(Status.None)
    val isRefreshing = mutableStateOf<Boolean>(false)
    var selectedUser : String? = null
    @OptIn(ExperimentalMaterial3Api::class)
    val state = PullToRefreshState()
    @OptIn(ExperimentalMaterial3Api::class)
    fun refresh(){
        if(!isRefreshing.value)
            screenStatus.value = Status.Load
        viewModelScope.launch {
            isRefreshing.value = true
            val response = API.retrofitSerivce.getBalance(currencyInScreen.name)
            if(response.isSuccessful)
            {
                screenStatus.value = Status.Success
                balance = response.body()?.balance.toString()
            }
            else
            {
                screenStatus.value = Status.Error
            }
            delay(1500)
            isRefreshing.value = false
        }
    }
    fun getBalance(){
        screenStatus.value = Status.Load
        viewModelScope.launch {
            val response = API.retrofitSerivce.getBalance(currency.first().name)
            if(response.isSuccessful)
            {
                screenStatus.value = Status.Success
                balance = response.body()?.balance.toString()
            }
            else
            {
                screenStatus.value = Status.Error
            }
        }
    }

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
                selectedUser = response.body()?.id
                delay(300)
                onSuccess()
            }
            else{
                status.value = userStatus.Error
            }
        }
    }
    fun
            transfer(): TransferRequest
    {
        val user = TransferRequest(
            id = selectedUser!!,
            money = amount.toDouble()
        )
        viewModelScope.launch {
            val response = API.retrofitSerivce.transfer(
                request = user,
                currency = currencyInScreen.name
            )
            if(response.isSuccessful)
            {
                status.value = userStatus.Success
            }
            else{
                status.value = userStatus.Error
            }
        }
        return user
    }
}
sealed class userStatus(text : String){
    data object Success : userStatus("Success")
    data object Error : userStatus("Error")
    data object Loading : userStatus("Loading")
    data object None : userStatus("None")
}