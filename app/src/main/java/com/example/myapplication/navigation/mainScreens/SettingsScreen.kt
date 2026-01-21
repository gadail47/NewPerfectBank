package com.example.myapplication.navigation.mainScreens

import android.content.ClipData
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.classes.Currency
import com.example.myapplication.navigation.mainScreens.viewModels.SettingsScreenViewModel
import com.example.myapplication.navigation.mainScreens.viewModels.Status
import io.github.fornewid.placeholder.foundation.PlaceholderHighlight
import io.github.fornewid.placeholder.foundation.shimmer
import io.github.fornewid.placeholder.material3.placeholder
import kotlinx.coroutines.launch

class SettingsScreen {
    @OptIn(ExperimentalMaterial3Api::class)
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun Settings(pickImage : () -> ActivityResultLauncher<PickVisualMediaRequest>, viewModel : SettingsScreenViewModel = viewModel()) {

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
                                uri.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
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
                    content = {
                        ChooseCurrency(it, viewModel)
                    },
                    visibilityContent = {
                        ListOfCurrencies(viewModel, it)
                    }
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
                    modifier = Modifier.fillMaxWidth()
                        .padding(start = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,

                ){
                    ContactsInfoSettingItem(
                        mainText = viewModel.phone.collectAsState().value,
                        secondaryText = "Phone Number",
                        isLoading = viewModel.isPhoneLoading.collectAsState().value

                    )
                    ContactsInfoSettingItem(
                        mainText = viewModel.mail.collectAsState().value,
                        secondaryText = "Mail",
                        isLoading = viewModel.isMailLoading.collectAsState().value

                        )
                }
            }

    }
    @Composable
    fun ContactsInfoSettingItem(
        mainText: String?,
        secondaryText: String,
        isLoading: Status
    ){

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
                            val clipData = ClipData.newPlainText("Phone Number", mainText ?: "")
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
                            .padding(8.dp)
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
    fun CardDialog(){
        Card(){

        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @Preview(
        showBackground = true,
        showSystemUi = true
    )
    @Composable
    fun SettingsPreview(){

    }
}