package com.example.myapplication.navigation.mainScreens.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.classes.Currency
import com.example.myapplication.dataStore.CurrencyOfUser
import com.example.myapplication.network.API
import com.example.myapplication.network.JWTToken
import com.example.myapplication.network.requests.ChangeMailRequest
import com.example.myapplication.network.requests.ChangePassRequest
import com.example.myapplication.network.requests.ChangePhoneRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class SettingsScreenViewModel : ViewModel() {
    init{
        getPhone()
        getPhoto()
        getMail()
        getName()
    }
    var isPhoneLoading = MutableStateFlow<Status>(Status.None)
    var isMailLoading = MutableStateFlow<Status>(Status.None)
    var isNameLoading = MutableStateFlow<Status>(Status.None)
    var isSurnameLoading = MutableStateFlow<Status>(Status.None)

    var mail = MutableStateFlow<String?>("random123@mail.com")
    var name = MutableStateFlow<String?>("Random")
    var surname = MutableStateFlow<String?>("Random Surname")
    var isRefreshing by  mutableStateOf(false)
    val currency = CurrencyOfUser.getDefaultCurrency()
    fun setCurrency(currency : Currency)
    {
        viewModelScope.launch{
            CurrencyOfUser.setDefaultCurrency(currency)
        } // Changing the currency in the view model will change the currency in the data store in another thread
    }
    var isPhotoLoaded = MutableStateFlow<Boolean>(false)
    var bytes = MutableStateFlow<ByteArray?>(null)
    var phone = MutableStateFlow<String?>("+79677465356")

    fun getPhoto(){
        viewModelScope.launch {
            val result = API.retrofitSerivce.getImg()
            if(result.isSuccessful){
                bytes.value = result.body()?.bytes()
                isPhotoLoaded.value = true
            }
            else{
                isPhotoLoaded.value = false
            }
        }
    }

    fun onRefresh() {
        viewModelScope.launch {
            isRefreshing = true
            delay(1500)
            getPhone()
            getPhoto()
            getMail()
            getName()
            isRefreshing = false

        }
    }
    fun getPhone(){
        viewModelScope.launch {
            val result = API.retrofitSerivce.getPhone()
            if(result.isSuccessful && result.body() != null) {
                phone.value = result.body()!!.phone
//                CurrencyOfUser.DefaultVariables.setPhone(result.body()!!.phone) // saving phone in data store
                isPhoneLoading.value = Status.Success
            }
        }
    }
    fun getMail()
    {
        viewModelScope.launch {
            val result = API.retrofitSerivce.getMail()
            if(result.isSuccessful && result.body() != null) {
                mail.value = result.body()!!.mail
//                CurrencyOfUser.DefaultVariables.setMail(result.body()!!.mail)
            }
            isMailLoading.value = Status.Success

        }
    }
    fun getName(){
        viewModelScope.launch {
            val result = API.retrofitSerivce.getName()
            if(result.isSuccessful && result.body() != null) {
                name.value = result.body()!!.name
                surname.value = result.body()!!.surname
                isNameLoading.value = Status.Success
                isSurnameLoading.value = Status.Success
            }
        }

    }
    fun changeMail(newmail : String){
        viewModelScope.launch {
            val result = API.retrofitSerivce.changeMail(
                ChangeMailRequest(
                    newmail = newmail
                )
            )

        }
    }
    fun changePhone(newphone : String){
        viewModelScope.launch {
            API.retrofitSerivce.changePhone(
                ChangePhoneRequest(
                    newphone = newphone
                )
            )
        }
    }
    fun changePassword(oldPass : String, newPass : String){
        viewModelScope.launch {
            val response = API.retrofitSerivce.changePass(
                ChangePassRequest(
                    oldpass = oldPass,
                    newpass = newPass
                )
            )
        }
    }
    fun globalLogOut(){
        viewModelScope.launch {
            val response  = API.retrofitSerivce.globalLogOut()
            delay(1500)
            if(response.isSuccessful)
                JWTToken.access.value = null
        }
    }

}