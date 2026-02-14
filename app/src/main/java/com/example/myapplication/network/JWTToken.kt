package com.example.myapplication.network

import com.example.myapplication.App
import com.example.myapplication.dataStore.TokenKeyStore
import com.example.myapplication.keys.KeyStoreInit
import com.example.myapplication.network.responses.LoginResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

object JWTToken: Authenticator
{
    private var _access = MutableStateFlow<String?>(null)
    val access = _access
    override fun authenticate(route: Route?, response: Response): Request? {
        if(
            response.code == 401
        ) {
            val failedToken = response.request.header("Authorization")?.replace("Bearer ", "")

            synchronized(this) {
                if (_access.value != failedToken)
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer ${access.value.toString()}")
                        .method(response.request.method, response.request.body)
                        .build()
                if (response.priorResponse != null) {
                    _access.value = null
                    return null
                }
                return runBlocking {
                    val oldrefresh =
                        TokenKeyStore(App.appContext).getRefresh() // getting cipherTextBase64 and iv from dataStore
                    val iv = TokenKeyStore(App.appContext).getIv()

                    val data = KeyStoreInit().decryptRefreshToken(
                        KeyStoreInit.EncryptedData(
                            cipherTextBase64 = oldrefresh,
                            ivBase64 = iv
                        )
                    ) // decryption
                    val ans = API.retrofitSerivce.refresh("Bearer ${data}") // sending refresh token
                    if (ans.isSuccessful && ans.body() != null) {
                        val newBody = ans.body()!!
                        saveRefreshedTokens(
                            LoginResponse(
                                access = ans.body()!!.access,
                                refresh = ans.body()!!.refresh
                            )
                        )
                        return@runBlocking response.request.newBuilder()
                            .header("Authorization", "Bearer ${newBody.access}")
                            .method(response.request.method, response.request.body)
                            .build()
                    } else {
                        _access.value = null
                        return@runBlocking null
                    }

                }
            }

        }
            if (_access.value.isNullOrEmpty())
                return null
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${_access.value.toString()}")
                .method(response.request.method, response.request.body)
                .build()
    }

    fun saveRefreshedTokens(
        response: LoginResponse,
    ) {
        _access.value = response.access
        val data =
            KeyStoreInit().encryptRefreshToken(response.refresh) // encrypt refresh token and iv
        TokenKeyStore(App.appContext).setRefresh(data.cipherTextBase64) // putting cipherTextBase64 and iv in dataStore
        TokenKeyStore(App.appContext).setIv(data.ivBase64)
    }
}