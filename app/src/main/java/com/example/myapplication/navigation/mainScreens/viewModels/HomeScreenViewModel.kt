package com.example.myapplication.navigation.mainScreens.viewModels

import android.content.Context
import android.util.Log
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.App
import com.example.myapplication.dataStore.CurrencyOfUser
import com.example.myapplication.network.API
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class HomeScreenViewModel : ViewModel() {

    val currency = CurrencyOfUser.getDefaultCurrency()
    var status by mutableStateOf<Status>(Status.None)
    var bankAccount by mutableStateOf<String?>("0")
    var balance by mutableStateOf<Double?>(0.0)
    val isRefreshing = mutableStateOf(false)

    fun refresh() {
        viewModelScope.launch{
            isRefreshing.value = true
            getBankAccount(App.appContext)
            getBalance(App.appContext)
            status = Status.Success
            delay(1500)
            isRefreshing.value = false
        }
    }

    fun getBankAccount(context: Context) {
        viewModelScope.launch {
            status = Status.Load
            try {
                val response = API.retrofitSerivce.getAccount()
                bankAccount = response.body()?.bank_account
                Log.d("API", "getBankAccount: ${response.body()?.bank_account}")
            } catch (e: Exception) {
                status = Status.Error
                Log.e("API", e.message.toString())
            }

        }
    }

    fun getBalance(context: Context) {

        viewModelScope.launch {
            status = Status.Load
            try {
                val currentCurrency = CurrencyOfUser.getDefaultCurrency().first()
                val response = API.retrofitSerivce.getBalance(currentCurrency.name)
                balance = response.body()?.balance
                Log.d("API", "getBalance: ${response.body()?.balance}")
            } catch (e: Exception) {
                Log.e("API", e.message.toString())
            }
        }
    }
    fun getBalanceAndAccount(){
        status = Status.Load
            viewModelScope.launch {
                val balanceResponse = API.retrofitSerivce.getBalance(CurrencyOfUser.getDefaultCurrency().first().name)
                Log.d("API", "SLI: ${balanceResponse.raw().request.isHttps}")
                balance = balanceResponse.body()?.balance
                Log.d("API", "getBalance: ${balanceResponse.body()?.balance}")
                val bankAccountResonse = API.retrofitSerivce.getAccount()
                bankAccount = bankAccountResonse.body()?.bank_account
                Log.d("API", "getBankAccount: ${bankAccountResonse.body()?.bank_account}")
                Log.d("API", "SLI: ${balanceResponse.raw().request.isHttps}")
            }
    }
}