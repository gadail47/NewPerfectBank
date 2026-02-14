package com.example.myapplication.navigation.mainScreens.viewModels

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.network.API
import com.example.myapplication.network.responses.Request
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MailScreenViewModel : ViewModel() {
    val isScreenRefresh = MutableStateFlow(false)
    var list = mutableStateListOf<Request>()
    init {
    getRequests()
    }

    fun refresh(){
        viewModelScope.launch {
            isScreenRefresh.value = true
            getRequests()
            delay(1000)
            isScreenRefresh.value = false
        }
    }
    fun getRequests() {
        viewModelScope.launch {
            val response = API.retrofitSerivce.getRequests()
                if(response.isSuccessful)
                {
                    list.clear()
                    list.addAll(response.body()!!.requests)
                }

        }
    }
    fun acceptRequest(id : Int){
        viewModelScope.launch {
            val response = API.retrofitSerivce.acceptRequest(
                id = id.toString()
            )
            if (response.isSuccessful)
                list.removeIf { it.id == id.toString() } // delete from list

        }
    }
    fun deleteRequest(id : Int){
        viewModelScope.launch {
            val response = API.retrofitSerivce.deleteRequest(
                id = id.toString()
            )
            if (response.isSuccessful)
                list.removeIf { it.id == id.toString() } // delete from list

        }
    }

}