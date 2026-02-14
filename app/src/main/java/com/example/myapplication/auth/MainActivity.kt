package com.example.myapplication.auth

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.coroutineScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.myapplication.dataStore.TokenKeyStore
import com.example.myapplication.keys.KeyStoreInit
import com.example.myapplication.navigation.NavHosts
import com.example.myapplication.navigation.mainScreens.viewModels.Status
import com.example.myapplication.network.API
import com.example.myapplication.network.JWTToken
import com.example.myapplication.ui.theme.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.util.concurrent.Executor

class MainActivity : FragmentActivity() {
    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo



    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        KeyStoreInit().generateSecretKeyIfNeeded()
        enableEdgeToEdge()
        setContent {
            LaunchedEffect(IsLoad.load.value) {
                if (IsLoad.load.value is Status.Success)
                    AuthSucces()
            }

                MyApplicationTheme {
                    when (IsLoad.load.value) {
                        is Status.Load -> Load().LoadScreen()
                        is Status.Success -> AuthSucces()
                        else -> {
                            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                                val backstack = rememberNavBackStack(AuthKey)
                                NavDisplay(
                                    backStack = backstack,
                                    entryProvider = entryProvider {
                                        entry<AuthKey> {
                                            Auth().AuthScreen(
                                                onBiometricAuthClick = {
                                                    BiometricLoader(this@MainActivity.mainExecutor)
                                                    biometricPrompt.authenticate(promptInfo)
                                                },
                                                changeScreen = { backstack.add(RegiKey) }
                                            )
                                        }
                                        entry<RegiKey> {
                                            Registration().Registration { backstack.remove(RegiKey) }
                                        }
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }


                        }
                    }
                    }
               }
            }






    @RequiresApi(Build.VERSION_CODES.P)
    private fun BiometricLoader(authSucces1: Executor) {
        executor = mainExecutor //BIOMETRY
        biometricPrompt = BiometricPrompt(
            this as FragmentActivity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    val cipher= TokenKeyStore(this@MainActivity).getRefresh()
                    val iv= TokenKeyStore(this@MainActivity).getIv()
                    val decrypted = KeyStoreInit().decryptRefreshToken(KeyStoreInit.EncryptedData(cipher, iv))
                    lifecycle.coroutineScope.launch {
                        val response = API.retrofitSerivce.refresh("Bearer ${decrypted}")
                        if(response.isSuccessful){
                            JWTToken.saveRefreshedTokens(response.body()!!)
                            AuthSucces()
                        }
                        else{
                            Toast.makeText(applicationContext, "Error: HERE", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Toast.makeText(applicationContext, "Error: $errString", Toast.LENGTH_SHORT)
                        .show()
                }
                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(applicationContext, " Error auth", Toast.LENGTH_SHORT).show()
                }
            })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biomimetic")
            .setSubtitle("Use Fingerprint")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()
    }
    private fun AuthSucces() {
        intent = Intent(this, NavHosts::class.java)
        startActivity(intent)
        finish()
    }
    @Serializable
    data object AuthKey : NavKey
    @Serializable
    data object RegiKey: NavKey
    data object LoadKey: NavKey
}

