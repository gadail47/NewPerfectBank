package com.example.myapplication.navigation.mainScreens.viewModels

import android.content.Context
import android.util.Log
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.App
import com.example.myapplication.dataStore.CurrencyOfUser
import com.example.myapplication.network.API
import com.example.myapplication.network.responses.HistoryItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class HomeScreenViewModel : ViewModel() {

    val historyPage = MutableStateFlow<Int>(0)
    val historyListStatus = MutableStateFlow<ListStatus>(ListStatus.None)
    val historyList = mutableStateListOf<HistoryItem?>()
    val currency = CurrencyOfUser.getDefaultCurrency()
    val status = MutableStateFlow<Status>(Status.None)
    val bankAccount = MutableStateFlow<String?>("0")
    val balance = MutableStateFlow<Double?>(0.0)
    val isScreenRefresh = MutableStateFlow(false)
    val isHistoryListRefresh = MutableStateFlow(false)

    init {
        getBankAccount(App.appContext)
        getBalance(App.appContext)
        history(historyPage.value)
    }

    fun refreshScreen() {
        viewModelScope.launch{
            isScreenRefresh.value = true
            getBankAccount(App.appContext)
            getBalance(App.appContext)
            status.value = Status.Success
            delay(1500)
            isScreenRefresh.value = false
        }
    }
    fun refreshHistoryList() {
        viewModelScope.launch {
            isHistoryListRefresh.value = true
            historyPage.value = 0 // reset page
            history(0) // request new page
            delay(1500) // wait for animation
            isHistoryListRefresh.value = false
        }
    }

    fun getBankAccount(context: Context) {
        viewModelScope.launch {
            status.value = Status.Load
            try {
                val response = API.retrofitSerivce.getAccount()
                bankAccount.value = response.body()?.bank_account
                Log.d("API", "getBankAccount: ${response.body()?.bank_account}")
            } catch (e: Exception) {
                status.value = Status.Error
                Log.e("API", e.message.toString())
            }

        }
    }

    fun getBalance(context: Context) {

        viewModelScope.launch {
            status.value = Status.Load
            try {
                val currentCurrency = CurrencyOfUser.getDefaultCurrency().first()
                val response = API.retrofitSerivce.getBalance(currentCurrency.name)
                balance.value = response.body()?.balance
                Log.d("API", "getBalance: ${response.body()?.balance}")
            } catch (e: Exception) {
                Log.e("API", e.message.toString())
            }
        }
    }
    fun getBalanceAndAccount(){
        status.value = Status.Load
            viewModelScope.launch {
                val balanceResponse = API.retrofitSerivce.getBalance(CurrencyOfUser.getDefaultCurrency().first().name)
                Log.d("API", "SLI: ${balanceResponse.raw().request.isHttps}")
                balance.value = balanceResponse.body()?.balance
                Log.d("API", "getBalance: ${balanceResponse.body()?.balance}")
                val bankAccountResonse = API.retrofitSerivce.getAccount()
                bankAccount.value = bankAccountResonse.body()?.bank_account
                Log.d("API", "getBankAccount: ${bankAccountResonse.body()?.bank_account}")
                Log.d("API", "SLI: ${balanceResponse.raw().request.isHttps}")
            }
    }
    fun history(page : Int){
        if(historyListStatus.value != ListStatus.End && historyListStatus.value != ListStatus.Load)
            viewModelScope.launch {
                historyListStatus.value = ListStatus.Load
                val response = API.retrofitSerivce.history(page, CurrencyOfUser.getDefaultCurrency().first().name)
                if (response.isSuccessful) {
                    historyListStatus.value = ListStatus.Success
                    if(page == 0)
                        historyList.clear()
                    historyList.addAll(response.body()!!.history)
                        if(response.body()!!.history.size < 20)
                            historyListStatus.value = ListStatus.End
                }
                else {
                    Log.e("API", response.message())
                }
            }
    }
}
sealed class ListStatus{
    data object None : ListStatus() // no data
    data object Load : ListStatus() // in progress
    data object Success : ListStatus() // we have a data can use it and probably have continue on server
    data object End : ListStatus() // we have full data from server
}