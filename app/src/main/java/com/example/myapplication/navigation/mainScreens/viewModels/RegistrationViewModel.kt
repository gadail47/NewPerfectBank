package com.example.myapplication.navigation.mainScreens.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.auth.IsLoad
import com.example.myapplication.network.API
import com.example.myapplication.network.requests.RegistrationRequest
import kotlinx.coroutines.launch

class RegistrationViewModel : ViewModel() {
    var name by mutableStateOf<String>("")
    var surname by mutableStateOf<String>("")
    var phonenumber by mutableStateOf<String>("+")
    var email by mutableStateOf<String>("")
    var password by mutableStateOf<String>("")
    var repeatpassword by mutableStateOf<String>("")
    fun isPasswordError() : Boolean{
        return password.length !in(7..17) && password.length != 0
    }
    fun isNameError() : Boolean{
        return name.length == 0
    }
    fun isSurnameError() : Boolean{
        return surname.length == 0
    }
    fun isEmailError() : Boolean{
        return email.length == 0 && !email.contains("@") && !email.contains(".")
    }
    fun isPhoneError() : Boolean{
        return phonenumber.length == 1
    }

    fun registrate(){
        if(!isPasswordError())
        {
            IsLoad.load.value = Status.Load
            viewModelScope.launch {
                val response = API.retrofitSerivce.register(
                    RegistrationRequest(
                        name = name,
                        surname = surname,
                        phone = phonenumber,
                        mail = email,
                        password = password
                    )
                )
                if(response.isSuccessful)
                {
                    IsLoad.load.value = Status.None
                }
                else{
                    IsLoad.load.value = Status.Error
                }
            }
        }
    }

}