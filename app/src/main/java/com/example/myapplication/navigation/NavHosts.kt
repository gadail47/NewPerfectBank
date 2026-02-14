package com.example.myapplication.navigation


import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.myapplication.App
import com.example.myapplication.auth.MainActivity
import com.example.myapplication.dataStore.CurrencyOfUser
import com.example.myapplication.navigation.NavHosts.MainApp.MainScreens.Cards
import com.example.myapplication.navigation.NavHosts.MainApp.MainScreens.Home
import com.example.myapplication.navigation.NavHosts.MainApp.MainScreens.Settings
import com.example.myapplication.navigation.bars.BottomBar
import com.example.myapplication.navigation.bars.TopBar
import com.example.myapplication.navigation.mainScreens.CardsScreen
import com.example.myapplication.navigation.mainScreens.HomeScreen
import com.example.myapplication.navigation.mainScreens.SettingsScreen
import com.example.myapplication.navigation.mainScreens.Theme
import com.example.myapplication.navigation.mainScreens.mail.MailScreen
import com.example.myapplication.navigation.mainScreens.mail.PrivateMessage
import com.example.myapplication.navigation.mainScreens.transfersScreens.ConfirmScreen
import com.example.myapplication.navigation.mainScreens.transfersScreens.RequestScreen
import com.example.myapplication.navigation.mainScreens.transfersScreens.TransferScreen
import com.example.myapplication.network.API
import com.example.myapplication.network.JWTToken
import com.example.myapplication.network.requests.TransferRequest
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class NavHosts : FragmentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            if (JWTToken.access.collectAsState().value == null) {
                logout() // Exit if token is null
            }
            var isDarkMode = CurrencyOfUser.DefaultVariables.getTheme().collectAsState(
                initial = Theme.System
            )
            MyApplicationTheme (
                 isDarkMode.value
            )
            {
                AppNavHost {

                }
            }
        }
    }
    fun logout(){
        lifecycleScope.launch{
            startActivity(
                Intent(
                    App.appContext,
                    MainActivity::class.java
                )
            )
            delay(1500)
            finish()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    private fun AppNavHost(changeTheme: (Theme) -> Unit) {
//        NavHost(
//            navController = navHostController,
//            startDestination = "Home",
//
//
//        ) {
//
//
//
//            composable("Home")
//            {
//                HomeScreen().Home(navHostController) // mainScreen/HomeScreen.kt
//            }
//            composable("Cards") {
//                CardsScreen().CreditCards(navHostController) // mainScreen/CreditCards.kt
//            }
//            navigation(
//                startDestination = "Contacts",
//                route = "ContactsList"
//            ) {
//                composable("Contacts") { entry->
//                    val parentEntry = remember(entry){
//                        navHostController.getBackStackEntry("ContactsList")
//                    }
//                    val viewModel = viewModel<ContactsScreenViewModel>(parentEntry)
//                    ContactsScreen().Contacts(
//                        navHostController,
//                        viewModel
//                    ) // mainScreen/contactsScreen/ContactsScreen.kt
//
//                }
//                composable("Profile") {entry->
//                    val parentEntry = remember(entry){
//                        navHostController.getBackStackEntry("ContactsList")
//                    }
//                    val viewModel = viewModel<ContactsScreenViewModel>(parentEntry)
//                    ProfileScreen().Profile(navHostController,viewModel)
//                }
//            }
//            composable("Settings") {
//                SettingsScreen().Settings(navHostController)
//            }
//
//            composable("Transfer") {
//                    TransferScreen().Transfer(navHostController)
//            }
//        }
//    }
        val scroll = rememberScrollState()
        val backStack = rememberNavBackStack(Home)
        Scaffold(
            topBar = {
                when (backStack.last()) {
                    is MainApp.MainScreens -> {
                        TopBar().MainScreenTopBar { target: NavKey -> backStack.pushUnique(target) }
                    }

                    is MainApp.TransferScreens -> {
                        TopBar().TransferScreenTopBar(
                            back = { backStack.removeLastOrNull() },
                            home = { backStack.pushUnique(Home)},
                            name = when(backStack.last()){
                                is MainApp.TransferScreens.Transfer -> "Transfer"
                                is MainApp.TransferScreens.Confirm -> "Confirm"
                                is MainApp.TransferScreens.Invoice -> "Invoice"
                                is MainApp.TransferScreens.Request -> "Request"
                                else -> ""
                            }
                        )
                    }

                    is MainApp.MailScreens -> {
                        TopBar().TransferScreenTopBar(
                            back = { backStack.removeLastOrNull() },
                            home = {
                                backStack.pushUnique(Home)
                            },
                            name = "Mail"
                        )
                    }
                }
            },
            bottomBar = {
                if (backStack.last() is MainApp.MainScreens)
                    BottomBar().BottomNavigationBar(
                        { target: NavKey -> backStack.pushUnique(target) },
                        backStack.lastOrNull()
                    )
            },

            ) {
            paddingValues ->
            Box(
                Modifier
                    .padding(paddingValues)
                    .scrollable(
                        state = scroll,
                        orientation = Orientation.Horizontal
                    )

            ){
                NavDisplay(
                    backStack = backStack,
                    entryProvider = entryProvider {
                        entry<Home> { entry ->
                            HomeScreen().Home(
                                toTransfer = {
                                target: NavKey -> backStack.add(target)

                            },
                                toRequest = {
                                    target: NavHosts.MainApp.TransferScreens.Request -> backStack.add(target)
                                }
                            )
                        }
                        entry<Cards> { entry ->
                            CardsScreen().CreditCards()
                        }
                        entry<Settings> { entry ->
                            SettingsScreen().Settings({
                                imgPicker
                            },
                             changeTheme =   {
                                    changeTheme(it)
                                }
                            )
                        }
                        //-------------------------------------
                        // Transfers
                        entry<MainApp.TransferScreens.Request>{
                            RequestScreen().Request(
                                onClick = {
                                    backStack.removeLastOrNull()
                                },
                                bank_account_receiver = it.bank_account_receiver
                            )
                        }
                        entry<MainApp.TransferScreens.Transfer>{
                            TransferScreen().Transfer(
                                onClick = {
                                    backStack.add(MainApp.TransferScreens.Confirm(
                                                id = it.id,
                                        money = it.money
                                   ))
                                }
                            )
                        }
                        entry<MainApp.TransferScreens.Confirm>{ route-> // route - field that helps us give data from another screen
                            ConfirmScreen().Confirm(
                                )

                        }
                        entry<MainApp.TransferScreens.Invoice>{
                        }
                        //-------------------------------------
                        entry<MainApp.MailScreens.Mail>{
                            MailScreen().Mail({ backStack.add(MainApp.MailScreens.AiAssistant) })
                        }
                        entry<MainApp.MailScreens.AiAssistant>{
                            PrivateMessage().Messages()
                        }
                    },


                )
            }
        }
    }
    var TransferRequest : TransferRequest? = null
    fun <T> MutableList<T>.pushUnique(target : T){
        if (!contains(target)){
            add(target)
        }
        else{
            remove(target)
            add(target)
        }
    }
    fun <T> MutableList<T>.animateScrollTo(target : T){
        remove(target)
        add(target)
    }
    @Serializable
    sealed interface MainApp : NavKey{
        @Serializable

        sealed class MainScreens(val name : String) : NavKey{
            @Serializable
            data object Home : MainScreens("Home")
            @Serializable
            data object Cards : MainScreens("Cards")
            @Serializable
            data object Settings : MainScreens("Settings")
        }
        @Serializable
        sealed class TransferScreens(val name : String) : NavKey{
            @Serializable
            data object Transfer : TransferScreens("Transfer")
            @Serializable
            data class Request(
                val bank_account_receiver : String
            ) : TransferScreens("Request")
            @Serializable
            data class Confirm(
                val id : String,
                val money : Double
            ) : TransferScreens("Confirm")
            @Serializable
            data object Invoice : TransferScreens("Invoice")

        }
        @Serializable
        sealed class MailScreens(val name : String) : NavKey
        {
            @Serializable
            data object Mail : MailScreens("Mail")
            data object AiAssistant : MailScreens("Assistant")
        }
    }
    private val imgPicker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()){ uri ->

        if (uri != null) {
            Log.i("IMG", "Image is ${uri}}")
            lifecycleScope.launch {
                try{
                    val request = contentResolver
                        .openInputStream(uri)
                        ?.readBytes()
                        ?.toRequestBody(
                        contentType = contentResolver.getType(uri)?.toMediaTypeOrNull(),
                    )
                    if(request == null) {
                        Log.e("API", "Request is null")
                    }
                    else {
                        val response = API.retrofitSerivce.sendImg(
                            img = MultipartBody.Part.createFormData(
                                name = "img",
                                filename = "img.${contentResolver.getType(uri)}",
                                body = request
                            )
                        )
                        if(response.isSuccessful) {
                            CurrencyOfUser.ImageOfUser.setDefaultImage(uri)
                            Log.i("API", "Image is sent")
                        }
                    }
                }
                catch (e : Exception){
                    Log.e("API", "Send img error: ${e.message}")
                }
            }
        }
    }
}