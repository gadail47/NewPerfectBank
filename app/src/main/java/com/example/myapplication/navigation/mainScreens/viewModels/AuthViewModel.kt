package com.example.myapplication.navigation.mainScreens.viewModels

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.auth.IsLoad
import com.example.myapplication.network.API
import com.example.myapplication.network.JWTToken
import com.example.myapplication.network.requests.LoginRequest
import com.example.myapplication.network.responses.ErrorResponse
import com.example.myapplication.network.responses.LoginResponse
import com.google.gson.Gson
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val _login = mutableStateOf<String>("")
    private val _password = mutableStateOf<String>("")
    private val _isPasswordVisible = mutableStateOf<Boolean>(true)
    var password by _password
    var isPasswordVisible by _isPasswordVisible
    var login by _login
    var errorDetails by mutableStateOf<String>(ErrorCode.None)

    fun isError() : Boolean{
        return (password!="" && password.length !in (7..17)) ||errorDetails==ErrorCode.IncorrectPassword
    }

    object ErrorCode{
        val None = ""
        val IncorrectPassword = "Incorrect password"
        val UserDoesntExist = "User doesn't exist"
    }
    fun checking() {


        viewModelScope.launch {
            IsLoad.load.value = Status.Load // setting Load Status
            if(login.isNotEmpty() && password.isNotEmpty()) {
                val response = API.retrofitSerivce
                    .login(
                        LoginRequest(
                            mail = login,
                            password = password
                        )
                    )

                if (response.isSuccessful) {
                    JWTToken.saveRefreshedTokens(
                        LoginResponse(
                            access = response.body()!!.access,
                            refresh = response.body()!!.refresh
                        )
                    )
                    IsLoad.load.value = Status.Success
                } else {
                    val gson = Gson()
                    val errorResponse = gson.fromJson(response.errorBody()!!.string(), ErrorResponse::class.java)
                    when(errorResponse.detail){
                        ErrorCode.UserDoesntExist -> errorDetails = ErrorCode.UserDoesntExist
                        ErrorCode.IncorrectPassword -> errorDetails = ErrorCode.IncorrectPassword
                        else -> Log.e("API", errorResponse.detail)
                    }
                    IsLoad.load.value = Status.Error
                    Log.e("API", errorResponse.detail)
                    Log.e("API", response.code().toString())
                }
            }
            else{
                IsLoad.load.value = Status.Error
            }
        }
    }
}



sealed class Status{
    object None : Status()
    object Load : Status()
    object Success : Status()
    object Error : Status()
}