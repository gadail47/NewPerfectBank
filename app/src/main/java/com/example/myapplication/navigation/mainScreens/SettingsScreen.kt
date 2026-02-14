package com.example.myapplication.navigation.mainScreens

import android.content.ClipData
import android.content.Intent
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.myapplication.App
import com.example.myapplication.R
import com.example.myapplication.auth.Auth
import com.example.myapplication.classes.Currency
import com.example.myapplication.dataStore.CurrencyOfUser
import com.example.myapplication.navigation.mainScreens.viewModels.SettingsScreenViewModel
import com.example.myapplication.navigation.mainScreens.viewModels.Status
import com.example.myapplication.network.JWTToken
import io.github.fornewid.placeholder.foundation.PlaceholderHighlight
import io.github.fornewid.placeholder.foundation.shimmer
import io.github.fornewid.placeholder.material3.placeholder
import kotlinx.coroutines.launch

class SettingsScreen {
    @OptIn(ExperimentalMaterial3Api::class)
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun Settings(
        pickImage : () -> ActivityResultLauncher<PickVisualMediaRequest>?,
        viewModel : SettingsScreenViewModel = viewModel(),
        changeTheme : (Theme) -> Unit
    ) {




        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = {
                viewModel.onRefresh()
            }
        ){
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .verticalScroll(
                        rememberScrollState()
                    )

            ) {
                Column (
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            onClick = {
                                val uri = pickImage()
                                uri?.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (viewModel.isPhotoLoaded.collectAsState().value)
                        AsyncImage(
                            contentDescription = null,
                            model = viewModel.bytes.collectAsState().value,
                            modifier = Modifier
                                .size(200.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,

                            )
                    else
                        Icon(
                            painter = painterResource(R.drawable.ic_profile),
                            null,
                            modifier = Modifier
                                .size(200.dp)
                        )
                    Text(
                        text = viewModel.name.collectAsState().value.toString(),
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                        modifier = Modifier.placeholder(
                            viewModel.isNameLoading.collectAsState().value != Status.Success,
                            highlight = PlaceholderHighlight.shimmer(
                                highlightColor = Color(245,245,245)
                            )
                        )
                    )
                    Text(
                        text = viewModel.surname.collectAsState().value.toString(),
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                        modifier = Modifier.placeholder(
                            viewModel.isSurnameLoading.collectAsState().value != Status.Success,
                            highlight = PlaceholderHighlight.shimmer(
                                highlightColor = Color(245,245,245)
                            )
                        )
                    )
                }
                UserContactInfo(viewModel)
                SettingItemModel(
                    content = { isExpanded ->
                        ChooseCurrency(isExpanded, viewModel)
                    },
                    visibilityContent = { toggleVisibility ->
                        ListOfCurrencies(viewModel, toggleVisibility)
                    }
                )
                SettingItemModel(
                    content = {
                        ChooseTheme(it)
                    },
                    visibilityContent = {
                        ThemeList(it)
                    }
                )
                LogOut()
                GlobalLogOut(viewModel)

            }
        }

    }

    @Composable
    fun ThemeList(toggleVisibility: () -> Unit) {
        val coroutineScope =rememberCoroutineScope()
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically

        ) {
            Box(
                modifier = Modifier.clickable(
                    onClick = {
                        toggleVisibility()
                        coroutineScope.launch{
                            CurrencyOfUser.DefaultVariables.setTheme(Theme.Light)
                        }
                    }
                )
            ){
                Text(
                    "Light",
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Box(
                modifier = Modifier.clickable(
                    onClick = {
                        toggleVisibility()
                        coroutineScope.launch{
                            CurrencyOfUser.DefaultVariables.setTheme(Theme.System)
                        }
                    }
                    )
            ){
                Text(
                    "System",
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Box(
                modifier = Modifier.clickable(
                    onClick = {
                        toggleVisibility()
                        coroutineScope.launch{
                            CurrencyOfUser.DefaultVariables.setTheme(Theme.Dark)
                        }
                    }
                )
            ){
                Text(
                    "Dark",
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    @Composable
    fun UserContactInfo(viewModel: SettingsScreenViewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ){
            Box(
                modifier = Modifier
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopStart
            ){
                Text(
                    text = "Account Info",
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                    fontWeight = FontWeight.Bold,
                    color = Color(57,139,245)
                )
            }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,

                ){
                    ContactsInfoSettingItem(
                        mainText = viewModel.phone.collectAsState().value,
                        secondaryText = "Phone Number",
                        isLoading = viewModel.isPhoneLoading.collectAsState().value

                    ) {
                        viewModel.changePhone(it)
                    }
                    ContactsInfoSettingItem(
                        mainText = viewModel.mail.collectAsState().value,
                        secondaryText = "Mail",
                        isLoading = viewModel.isMailLoading.collectAsState().value
                        )
                    {
                        viewModel.changeMail(it)
                    }
                    ChangePassword(viewModel)

                }
            }

    }

    @Composable
    fun GlobalLogOut(viewModel: SettingsScreenViewModel) {
        Row(
            Modifier.fillMaxWidth()
                .padding(16.dp)
                .clickable(
                    onClick = {
                        viewModel.globalLogOut()
                    }
                ),
            horizontalArrangement = Arrangement.Center
        ){
            Icon(
                painterResource(R.drawable.ic_global_logout),
                null,
                tint = Color.Red
            )
            Text(
                "Log out from all devices",
                color = Color.Red
            )// FAQ
        }
    }

    @Composable
    fun LogOut() {
        Row(
            Modifier.fillMaxWidth()
                .padding(16.dp)
                .clickable(
                    onClick = {
                        JWTToken.access.value = null

                        App.appContext.startActivity(Intent(App.appContext, Auth::class.java))
                    }
                ),
                    horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically

        ){
                Icon(
                    painter = painterResource(
                        R.drawable.ic_logout
                    ),
                    null,
                    tint = Color.Red
                )
                Text(
                    "Log out",
                    Modifier.padding(16.dp),
                    color = Color.Red
                )
        }
    }

    @Composable
    fun ChangePassword(viewModel: SettingsScreenViewModel) {
        var isOldPasswordVisible by remember { mutableStateOf(false) }
        var isNewPasswordVisible by remember { mutableStateOf(false) }
        var isRepeatPasswordVisible by remember { mutableStateOf(false) }
        var isClicked by remember{mutableStateOf(false)}
        var oldPassword by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        var newRepeatPassword by remember { mutableStateOf("") }
        Box(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable(
                    onClick = {
                        isClicked = !isClicked
                    }
                ),
            contentAlignment = Alignment.Center
        ){
            Text("Change Password")
            if(isClicked)
                Dialog(
                    onDismissRequest = {
                        isClicked = !isClicked

                    }
                ){
                    Card(

                    ) {
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .padding(16.dp)

                        ){
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Change Password", fontSize = MaterialTheme.typography.titleSmall.fontSize)
                            }
                            OutlinedTextField(
                                value = oldPassword,
                                onValueChange = {
                                    if(it.length <= 17)
                                        oldPassword = it

                                },
                                label = {Text("Old password")},
                                singleLine = true,
                                modifier = Modifier.padding(8.dp),
                                trailingIcon = {
                                    if(isOldPasswordVisible)
                                        Icon(
                                            painter = painterResource(R.drawable.ic_visibility),
                                            null,
                                            modifier = Modifier.clickable(
                                                onClick = {
                                                    isOldPasswordVisible = !isOldPasswordVisible
                                                }
                                            )
                                        )
                                    else
                                        Icon(
                                            painter = painterResource(R.drawable.ic_visibilityoff),
                                            null,
                                            modifier = Modifier.clickable(
                                                onClick = {
                                                    isOldPasswordVisible = !isOldPasswordVisible
                                                }
                                            )
                                        )

                                },
                                visualTransformation =
                                    if(isOldPasswordVisible)
                                        VisualTransformation.None
                                    else
                                        PasswordVisualTransformation()
                            )
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = {
                                    if(it.length <= 17)
                                        newPassword = it

                                },
                                singleLine = true,
                                label = {Text("New password")},
                                modifier = Modifier.padding(8.dp),
                                trailingIcon = {
                                    if(isNewPasswordVisible)
                                        Icon(
                                            painter = painterResource(R.drawable.ic_visibility),
                                            null,
                                            modifier = Modifier.clickable(
                                                onClick = {
                                                    isNewPasswordVisible = !isNewPasswordVisible
                                                }
                                            )
                                        )
                                    else
                                        Icon(
                                            painter = painterResource(R.drawable.ic_visibilityoff),
                                            null,
                                            modifier = Modifier.clickable(
                                                onClick = {
                                                    isNewPasswordVisible = !isNewPasswordVisible
                                                }
                                            )
                                        )

                                },
                                visualTransformation =
                                    if(isNewPasswordVisible)
                                        VisualTransformation.None
                                    else
                                        PasswordVisualTransformation()
                            )
                            OutlinedTextField(
                                value = newRepeatPassword,
                                onValueChange = {
                                    if(it.length <= 17)
                                        newRepeatPassword = it

                                },
                                singleLine = true,
                                label = {Text("Repeat password")},
                                modifier = Modifier.padding(8.dp),
                                trailingIcon = {
                                    if(isRepeatPasswordVisible)
                                        Icon(
                                            painter = painterResource(R.drawable.ic_visibility),
                                            null,
                                            modifier = Modifier.clickable(
                                                onClick = {
                                                    isRepeatPasswordVisible = !isRepeatPasswordVisible
                                                }
                                            )
                                        )
                                    else
                                        Icon(
                                            painter = painterResource(R.drawable.ic_visibilityoff),
                                            null,
                                            modifier = Modifier.clickable(
                                                onClick = {
                                                    isRepeatPasswordVisible = !isRepeatPasswordVisible
                                                }
                                            )
                                        )

                                },
                                visualTransformation =
                                    if(isRepeatPasswordVisible)
                                        VisualTransformation.None
                                    else
                                        PasswordVisualTransformation()

                            )
                            Box(
                                Modifier
                                    .padding(16.dp)
                                    .clip(
                                        MaterialTheme.shapes.large
                                    )
                                    .clickable(
                                        onClick = {
                                            if (newPassword == newRepeatPassword) {
                                                viewModel.changePassword(oldPassword, newPassword)
                                                isClicked = !isClicked
                                            }

                                        }
                                    )
                                    .background(
                                        Color(245, 245, 245)
                                    )


                            ){
                                Text(
                                    text = "Change",
                                    Modifier.padding(16.dp),
                                    color = Color.Black

                                )
                            }
                        }
                    }
                }
        }
    }

    @Composable
    fun ContactsInfoSettingItem(
        mainText: String?,
        secondaryText: String,
        isLoading: Status,
        onChange : (String) -> Unit,
    ){
        var isShowed by remember { mutableStateOf(false) }
        if(isShowed)
            Dialog(
                {isShowed = !isShowed}
            ) {
                CardModel(
                    secondaryText = secondaryText,
                    onDismiss = {isShowed = !isShowed},
                    onChange = {
                        onChange(it)
                    }
                )
            }

        val clipBoard = LocalClipboard.current
        val coroutineScope = rememberCoroutineScope()
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Column(
                modifier = Modifier
                    .clickable(onClick = {
                        coroutineScope.launch {
                            val clipData = ClipData.newPlainText(secondaryText, mainText ?: "")
                            clipBoard.setClipEntry(clipData.toClipEntry())
                        }
                    })
            ) {
                Text(
                    text = mainText.toString(),
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                    modifier = Modifier.placeholder(
                        visible = isLoading != Status.Success,
                        highlight = PlaceholderHighlight.shimmer(
                            highlightColor = Color(245, 245, 245)
                        )
                    )

                )
                Text(
                    text = secondaryText,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_namecard),
                null,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(
                        onClick = { isShowed = !isShowed }
                    )
            )
        }
    }
    @Composable
    fun ListOfCurrencies(viewModel: SettingsScreenViewModel, toggleVisibility: () -> Unit ) {
        val currencies = listOf(Currency.USD, Currency.EUR, Currency.NIS)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ){
            for (currency in currencies) {
                Box(
                modifier = Modifier.clickable(
                    onClick = {
                        toggleVisibility()
                        viewModel.setCurrency(currency)
                    }
                )
                ){
                    Text(currency.name,
                        modifier = Modifier
                            .padding(8.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    @Composable
    fun ChooseCurrency(isExpanded : Boolean,viewModel : SettingsScreenViewModel) {
        val currency = viewModel.currency.collectAsState(initial = Currency.USD)
//        var isExpanded by remember{ mutableStateOf(false) }
        val angle by animateFloatAsState(
            if(isExpanded)
            -90f
            else
            0f
        )
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(9.dp)
//                .clickable(
//                    onClick = {
//                        isExpanded = !isExpanded
//                    }
//                )
//        ){
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row {
                    Text("Currency: ")
                    Text(currency.value.name)
                }
                Icon(
                    painter = painterResource(R.drawable.ic_arrowdown),
                    null,
                    modifier = Modifier.graphicsLayer(
                        rotationZ = angle
                    )
                )
            }
//        }
    }


    @Composable
    fun SettingItemModel(
        content : @Composable (isExpanded : Boolean) -> Unit,
        visibilityContent : @Composable (toggleVisibility : () -> Unit) -> Unit
    ){
        var isExpanded by remember{ mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
        ){
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(9.dp)
                    .clickable(
                        onClick = {
                            isExpanded = !isExpanded
                        }
                    )
            ) {
                content(isExpanded)
            }
            AnimatedVisibility(isExpanded) {
                visibilityContent{
                    isExpanded = !isExpanded
                }
            }
        }

    }
    @Composable
    fun CardModel(
        secondaryText: String,
        onDismiss : () -> Unit,
        onChange : (String) -> Unit,
    ){
        var value by remember { mutableStateOf("") }
            Card(

            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(16.dp)
                        .height(250.dp)
                        .width(400.dp)
                ) {
                    Column(){
                        Text(
                            "Change $secondaryText",
                            fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                            fontWeight = FontWeight.Bold,
                        )
                        Text( "Put your new $secondaryText to update your profile",
                            Modifier.padding(16.dp)
                            )
                    }
                    Column{
                        OutlinedTextField(
                            value = value,
                            onValueChange = {
                                value = it
                            },
                            singleLine = true,

                            )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center

                        ){
                            Box(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.large)
                                    .border(1.dp, Color.Black, MaterialTheme.shapes.large)
                                    .background(Color.White)
                            ){
                                Text(
                                    "Change",
                                    fontSize = MaterialTheme.typography.titleSmall.fontSize,
                                    modifier = Modifier
                                        .clickable(
                                            onClick = {
                                                onChange(value)
                                                onDismiss()
                                            }
                                        )
                                        .padding(16.dp)
                                    ,
                                    color = Color.Black
                                )
                            }
                        }
                    }
            }
        }

    }
    @Composable
    fun ChooseTheme(
        isExpanded: Boolean
    ){
        val angle by animateFloatAsState(
            if(isExpanded)
                -90f
            else
                0f
        )
        Row(
            Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Row{
                Text("App theme: ")
                Text(
                    when(CurrencyOfUser.DefaultVariables.getTheme().collectAsState(initial = Theme.System).value) {
                        Theme.Light -> "Light"
                        Theme.Dark -> "Dark"
                        Theme.System -> "System"
                    }
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_arrowdown),
                null,
                modifier = Modifier.graphicsLayer(
                    rotationZ = angle
                )
            )
        }
    }
    @RequiresApi(Build.VERSION_CODES.O)
    @Preview(
        showBackground = true,
        showSystemUi = true
    )
    @Composable
    fun SettingPreview(){
    }

}
sealed class Theme{
        object Light : Theme()
        object Dark : Theme()
        object System : Theme()

}