package com.example.myapplication.navigation.mainScreens.transfersScreens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.classes.Currency
import com.example.myapplication.classes.contactInfo
import com.example.myapplication.navigation.mainScreens.viewModels.ContactsScreenViewModel
import com.example.myapplication.navigation.mainScreens.viewModels.RequestScreenViewModel
import com.example.myapplication.navigation.mainScreens.viewModels.TransferScreenViewModel
import com.example.myapplication.navigation.mainScreens.viewModels.userStatus
import kotlinx.coroutines.flow.MutableStateFlow

class RequestScreen
{
    @Composable
    fun Request(onClick: () -> Unit, viewModel: RequestScreenViewModel = viewModel(), bank_account_receiver : String){
    ContactPermissionHandler {
        TransferRequest(
            onClick = {
                onClick()
                viewModel.sendRequest(bank_account_receiver)
            }
        )
    }
    }
    @Composable
fun ContactPermissionHandler(
    onPermissionGranted: @Composable () -> Unit,
) {

    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        onResult =
            { isGranted ->
                hasPermission = isGranted
            }
    )
    if (hasPermission)
        onPermissionGranted()
    else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("You should give a permission to use this page")
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            }) {
                Text("give permission")
            }
        }
    }

}

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun TransferRequest(onClick: ()->Unit, viewModel: RequestScreenViewModel = viewModel()) {
        val verticalScroll = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.medium)
                    .fillMaxSize()
                    .verticalScroll(state = verticalScroll),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,

                ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                )
                {
                    PhoneField(viewModel)
                    Contacts(viewModel)
                    Description(
                        viewModel.description,
                        viewModel.selectedUser.collectAsState().value!=null
                    )
                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Amount(viewModel)
                        AnimatedVisibility(
                            visible = viewModel.isCurrencyListShow,
                        ) {
                            lazyColumnCurrency(viewModel)
                        }
                    }
                }
                ConfirmButton(onClick, viewModel)

            }

    }

    @Composable
    fun Description(description : MutableStateFlow<String>, isEnabled : Boolean) {
        val focusManager = LocalFocusManager.current
        OutlinedTextField(
            value = description.collectAsState().value,
            onValueChange = { description.value = it },
            label = {
                Text("Description")
            },
            singleLine = true,
            modifier = Modifier.padding(16.dp),
            enabled = isEnabled,
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.moveFocus(FocusDirection.Down)
                }
            )

        )
    }


    @Composable
    fun ConfirmButton(onClick: () -> Unit, viewModel: RequestScreenViewModel) {
        Row(

            modifier = Modifier
                .padding(16.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(
                    onClick = {
                        if (!viewModel.selectedUser.value.isNullOrEmpty())
                            onClick()
                    }
                )
                .fillMaxWidth()
                .background(Color(133, 187, 101)),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically

        ) {
            Text(
                "Send",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
            )
            Spacer(
                modifier = Modifier.width(8.dp)
            )
            Icon(
                painter = painterResource(R.drawable.ic_arrow_send),
                null,
                modifier = Modifier.size(30.dp),
            )
        }
    }

    @Composable
    private fun Amount(viewModel: RequestScreenViewModel) {
        OutlinedTextField(
            value = viewModel.amount,
            onValueChange = {viewModel.amount = it},
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number
            ),
            label = {
                Text("Enter amount")
            },
            singleLine = true,
            trailingIcon = {
                Box(
                    modifier = Modifier
                        .clickable(
                            onClick = {
                                viewModel.isCurrencyListShow = !viewModel.isCurrencyListShow
                            }
                        )
                ) {
                    when (viewModel.currencyInScreen) {
                        Currency.NIS -> {
                            Row(
                                Modifier.padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_ils),
                                    null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    "ILS",
                                    modifier = Modifier.padding(start = 8.dp),
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }

                        Currency.USD -> {
                            Row(
                                Modifier.padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_usd),
                                    null
                                )
                                Text(
                                    "USD",
                                    modifier = Modifier.padding(start = 8.dp),
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }

                        Currency.EUR -> {
                            Row(
                                Modifier.padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically

                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_eur),
                                    null
                                )
                                Text(
                                    "EUR",
                                    modifier = Modifier.padding(start = 8.dp),
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }

                }
            },
            enabled = viewModel.status.value == userStatus.Success,
        )
    }

    @Composable
    private fun ColumnScope.Contacts(viewModel: RequestScreenViewModel) {
        AnimatedVisibility(
            visible = viewModel.isContactsListShow,
        ) {
            Box(
                modifier = Modifier
                    .padding(16.dp)
                    .zIndex(-1f)
            ) {
                LazyColumnContacts(transferViewModel = viewModel)
            }
        }
    }

    @Composable
    private fun PhoneField(viewModel: RequestScreenViewModel) {
        val focus = LocalFocusManager.current
        OutlinedTextField(
            value = viewModel.phone.value,
            onValueChange = {
                viewModel.phone.value = it
            },
            label = {
                Text("Enter phone or account")
            },
            leadingIcon = {
                Icon(
                    painterResource(R.drawable.ic_myperson),
                    null,
                    modifier = Modifier.clickable(
                        onClick = {
                            viewModel.isContactsListShow = !viewModel.isContactsListShow
                        }
                    )
                )
            },
            trailingIcon = {
                Icon(
                    painter = painterResource(
                        R.drawable.ic_arrowforward
                    ),
                    null,
                    modifier = Modifier
                        .clickable(
                            onClick = {
                                viewModel.getUser { focus.moveFocus(FocusDirection.Down) }
                            }
                        )
                        .size(36.dp)
                )
            },
            keyboardActions = KeyboardActions(
                onDone = {
                    viewModel.getUser { focus.moveFocus(FocusDirection.Down) }
                }
            ),
            singleLine = true,
            supportingText = {
                when (viewModel.status.value) {
                    userStatus.Success -> Text("User exist")
                    userStatus.Error -> Text("User doesn't exist")
                    userStatus.None -> Text("Please select the user")
                    userStatus.Loading -> Text("Loading")
                }
            }

        )
    }

    @Composable
    private fun Balance(viewModel : TransferScreenViewModel) {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .height(100.dp)
                .width(300.dp),
            contentAlignment = Alignment.Center

        ) {
            Text(
                "Your balance is: ${viewModel.balance} ${viewModel.currency.collectAsState(initial = Currency.USD).value.getSymbol()}",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    @Composable
    private fun lazyColumnCurrency(viewModel : RequestScreenViewModel) {
        Box {
            Box(
                Modifier.border(
                    width = 1.dp,
                    color = Color.Black
                )

            ) {
                LazyColumn(
                    Modifier
                        .padding(start = 16.dp, end = 16.dp)
                        .height(150.dp)
                ) {
                    item("Dollar") {
                        Box(
                            modifier = Modifier.clickable(
                                onClick = {
                                    viewModel.currencyInScreen = Currency.USD
                                    viewModel.isCurrencyListShow = false
                                }
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_usd),
                                    null
                                )
                                Text(
                                    "USD",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                    item("Shekel") {
                        Box(
                            modifier = Modifier.clickable(
                                onClick = {
                                    viewModel.currencyInScreen = Currency.NIS
                                    viewModel.isCurrencyListShow = false
                                }
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_ils),
                                    null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    "ILS",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                    item("Euro") {
                        Box(
                            modifier = Modifier.clickable(
                                onClick = {
                                    viewModel.currencyInScreen = Currency.EUR
                                    viewModel.isCurrencyListShow = false
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically

                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_eur),
                                    null
                                )
                                Text(
                                    "EUR",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Preview(
        showBackground = true,
        showSystemUi = true
    )
    @Composable
    fun TransferPreview() {
    }

    @SuppressLint("ViewModelConstructorInComposable")
    @Composable
    fun LazyColumnContacts(context: Context = LocalContext.current, transferViewModel: RequestScreenViewModel) {

        val viewModel = ContactsScreenViewModel()
        viewModel.contactsList = mutableListOf<contactInfo>()
        val contentResolver = context.contentResolver
        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null, // column that we should to get (null=all)
            null, // Condition
            null, // (Selection Args)
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val idIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone._ID)
            val nameIndex =
                it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME) // request to data base in phone and get the name
            val numberIndex =
                it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER) // also
            val photoUri =
                it.getColumnIndex(ContactsContract.CommonDataKinds.Photo.PHOTO_URI)// also

            while (it.moveToNext()) {

                viewModel.contactsList.add(
                    contactInfo(
                        it.getString(idIndex),
                        it.getString(nameIndex),
                        validation(it.getString(numberIndex)),
                        it.getString(photoUri)
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .height(200.dp)
                .width(400.dp)

                .background(MaterialTheme.colorScheme.secondaryContainer)
        ) {
            items(viewModel.contactsList.size)
            {
                if ((viewModel.contactsList[it].name.contains(
                        transferViewModel.phone.value.trim(),
                        ignoreCase = true
                    )
                            ||
                            viewModel.contactsList[it].number.contains(
                                transferViewModel.phone.value.trim(),
                                ignoreCase = true
                            )
                            )
                    && viewModel.contactsList[it].number.startsWith("+", ignoreCase = true)
                ) //optimized searching/filter
                    ContactElementCopy(
                        it = viewModel.contactsList[it],
                        viewModel = viewModel,
                        transferViewModel = transferViewModel
                    )
            }
        }
    }

    private fun validation(number: String): String {
        return number.filterNot { char ->
            charArrayOf('-', ' ', '(', ')').contains(char)

        }
    }

    @Composable
    private fun ContactElementCopy(it: contactInfo, viewModel: ContactsScreenViewModel, transferViewModel : RequestScreenViewModel) {
        val focus = LocalFocusManager.current
        val name = if (it.name.length > 12) // cutting name
            it.name.substring(0, 12) + "..."
        else
            it.name

        val number = it.number
        Box(
            modifier = Modifier
                .clickable(onClick = {
                    viewModel.name = it.name
                    viewModel.number = it.number
                    viewModel.photoUri = it.photoUri
                    transferViewModel.phone.value = it.number
                    transferViewModel.isContactsListShow = false
                    focus.moveFocus(FocusDirection.Down)
                })
                .padding(16.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (it.photoUri == null)
                        Icon(
                            painter = painterResource(R.drawable.ic_myperson),
                            null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    else
                        AsyncImage(
                            model = it.photoUri,
                            null,
                            placeholder = painterResource(R.drawable.ic_myperson),
                            error = painterResource(R.drawable.ic_block),
                            modifier = Modifier
                                .size(24.dp)
                                .padding(end = 8.dp)
                        )
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    number,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}