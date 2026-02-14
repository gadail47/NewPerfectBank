package com.example.myapplication.network

import android.os.Looper
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.myapplication.App
import com.example.myapplication.network.requests.ChangeMailRequest
import com.example.myapplication.network.requests.ChangeNameRequest
import com.example.myapplication.network.requests.ChangePINRequest
import com.example.myapplication.network.requests.ChangePassRequest
import com.example.myapplication.network.requests.ChangePhoneRequest
import com.example.myapplication.network.requests.GetUserRequest
import com.example.myapplication.network.requests.LoginRequest
import com.example.myapplication.network.requests.RegistrationRequest
import com.example.myapplication.network.requests.SendRequestRequest
import com.example.myapplication.network.requests.TransferRequest
import com.example.myapplication.network.responses.BalanceResponse
import com.example.myapplication.network.responses.Bank_AccountResponse
import com.example.myapplication.network.responses.CardResponse
import com.example.myapplication.network.responses.CheckResponse
import com.example.myapplication.network.responses.GetCvcResponse
import com.example.myapplication.network.responses.GetMailResponse
import com.example.myapplication.network.responses.GetNameResponse
import com.example.myapplication.network.responses.GetNumsResponse
import com.example.myapplication.network.responses.GetPhoneResponse
import com.example.myapplication.network.responses.GetUserResponse
import com.example.myapplication.network.responses.HistoryList
import com.example.myapplication.network.responses.LoginResponse
import com.example.myapplication.network.responses.RegistrationResponse
import com.example.myapplication.network.responses.RequestListResponse
import okhttp3.ConnectionSpec
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

private const val BASE_URL = "https://myprojectbagrut.online/"
    val client = OkHttpClient().newBuilder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS, ConnectionSpec.COMPATIBLE_TLS,
            ConnectionSpec.CLEARTEXT))
        .addInterceptor(
            HttpLoggingInterceptor().apply{

            level = HttpLoggingInterceptor.Level.BODY
            }
            )
        .addInterceptor { chain ->
            try{
            val request = chain.request()
            if(request.headers.get("Authorization")!= null) // if Header Authorization is not null so do nothing and return request
                return@addInterceptor chain.proceed(request)
            val requestWithToken = if (JWTToken.access.value != null) {
                request.newBuilder().addHeader(
                    "Authorization",
                    "Bearer ${JWTToken.access.value.toString()}"
                ) // adding token to header
                    .method(request.method, request.body)
                    .build()
            } else
                request
            val a = chain.proceed(requestWithToken)
//            if (a.code == 401) {
//                a.close()
//                Log.d("API", "the access token is expired, trying to get new")
//                return@addInterceptor runBlocking {
//                    val response = API.retrofitSerivce.refresh(TokenHolder.access.toString())
//
//                    if (response.isSuccessful) {
//                        RefreshTokens().refreshtokens(
//                            LoginResponse(
//                                access = response.body()!!.access,
//                                refresh = response.body()!!.refresh
//                            )
//                        )
//                        Log.d("API", "tokens are refreshed")
//                    } else {
//                        Log.e("API", "tokens are not refreshed")
//                        Log.e("API", response.message())
//                        // реализую чуть позже
//                        Log.d("API", "Log Out")
//                    }
//                    return@runBlocking chain.proceed(requestWithToken)
//                }
//            }

                return@addInterceptor a
        }
           catch (e: Exception){
               ContextCompat.getMainExecutor(App.appContext).execute {
                   Toast.makeText(App.appContext, "Network connection error", Toast.LENGTH_SHORT).show()
               }
               Looper.getMainLooper()
               e.printStackTrace()
               okhttp3.Response.Builder()
                   .request(chain.request())
                   .protocol(okhttp3.Protocol.HTTP_1_1)
                   .code(408)
                   .message("Socket Timeout Exception")
                   .body("{}".toResponseBody())
                   .build()
           }

        }
        .authenticator { retrofit, response ->
            JWTToken.authenticate(retrofit, response)
        }
        .build()


    val retrofit = Retrofit.Builder()
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(BASE_URL)
        .client(client)

        .build()
interface APIService {
    @POST("check")
    suspend fun check(): CheckResponse
    @POST("login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>
    @POST("getaccount")
    suspend fun getAccount(): Response<Bank_AccountResponse>
    @GET("getbalance")
    suspend fun getBalance(@Query("currency") currency: String): Response<BalanceResponse>
    @POST("refresh")
    suspend fun refresh(@Header("Authorization") token: String): Response<LoginResponse>
    @POST("register")
    suspend fun register(@Body registrationRequest: RegistrationRequest): Response<RegistrationResponse>
    @POST("cards")
    suspend fun getcards() : Response<List<CardResponse>>
    @GET("cards/getnums/{card_id}")
    suspend fun getnums(@Path("card_id") cardId : Int) : Response<GetNumsResponse>
    @POST("cards/getcvc/{card_id}")
    suspend fun getcvc(@Path("card_id") cardId : Int) : Response<GetCvcResponse>
    @POST("create/card")
    suspend fun createCard() : Response<CheckResponse>
    @DELETE("cards/block/{card_id}")
    suspend fun blockCard(@Path("card_id") cardId : Int) : Response<CheckResponse>
    @POST("cards/changepin/{card_id}")
    suspend fun changePin(@Path("card_id") cardId : Int, @Body changePINRequest: ChangePINRequest) : Response<CheckResponse>
    @PATCH("changename/{card_id}")
    suspend fun changeName(@Path("card_id") cardId : Int, @Body changeNameRequest: ChangeNameRequest) : Response<CheckResponse>
    @POST("getuser")
    suspend fun getUserId(@Body request : GetUserRequest) : Response<GetUserResponse>
    @POST("transfer")
    suspend fun transfer(@Body request : TransferRequest, @Query("currency") currency: String) : Response<CheckResponse>
    @Multipart
    @POST("sendimg")
    suspend fun sendImg(@Part img : MultipartBody.Part) : Response<CheckResponse>
    @GET("getimg")
    suspend fun getImg() : Response<ResponseBody>
    @GET("getphone")
    suspend fun getPhone() : Response<GetPhoneResponse>
    @GET("getmail")
    suspend fun getMail() : Response<GetMailResponse>
    @GET("getname")
    suspend fun getName() : Response<GetNameResponse>
    @PATCH("changemail")
    suspend fun changeMail(@Body request : ChangeMailRequest) : Response<CheckResponse>
    @PATCH("changephone")
    suspend fun changePhone(@Body request: ChangePhoneRequest)
    @PATCH("changepass")
    suspend fun changePass(@Body request: ChangePassRequest) : Response<CheckResponse>
    @DELETE("globalexit")
    suspend fun globalLogOut( ) : Response<CheckResponse>
    @POST("history")
    suspend fun history(@Query("page") page: Int, @Query("currency") currency: String,) : Response<HistoryList>
    @DELETE("deleterequest/{request_id}")
    suspend fun deleteRequest(@Path("request_id") id : String) : Response<CheckResponse>
    @POST("getrequests")
    suspend fun getRequests() : Response<RequestListResponse>
    @POST("acceptrequest/{request_id}")
    suspend fun acceptRequest(@Path("request_id") id : String) : Response<CheckResponse>
    @POST("sendrequest")
    suspend fun sendRequest(@Body request : SendRequestRequest) : Response<RequestListResponse>
}

