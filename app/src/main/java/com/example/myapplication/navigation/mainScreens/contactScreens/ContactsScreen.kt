package com.example.myapplication.navigation.mainScreens.contactScreens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.classes.contactInfo
import com.example.myapplication.navigation.mainScreens.viewModels.ContactsScreenViewModel

class ContactsScreen {
    var search by mutableStateOf("")

    @Composable
    fun Contacts(navHostController: NavHostController, viewModel: ContactsScreenViewModel) {

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        )
        {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            )
            {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Searching by name or phone number") },
                    modifier = Modifier
                        .fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                ContactPermissionHandler(
                    {
                        LazyColumnContacts(navHostController, viewModel = viewModel)
                    },
                )
            }

        }
    }

    @Composable
    fun LazyColumnContacts(navHostController: NavHostController, context: Context = LocalContext.current, viewModel: ContactsScreenViewModel)  {

//        var selection : String? = null
//        var args : Array<String>? = null
//        if(search.isNotEmpty()){
//             selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ? OR ${ContactsContract.CommonDataKinds.Phone.NUMBER} LIKE ?"
//             args = arrayOf("%$search%","%$search%")
//        } the old code for searching (not optimized)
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
            val nameIndex =it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME) // request to data base in phone and get the name
            val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER) // also
            val photoUri = it.getColumnIndex(ContactsContract.CommonDataKinds.Photo.PHOTO_URI)// also

            while (it.moveToNext()) {

                viewModel.contactsList.add(
                    contactInfo(
                        it.getString(idIndex),
                        it.getString(nameIndex),
                        it.getString(numberIndex),
                        it.getString(photoUri)
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()

                .background(MaterialTheme.colorScheme.secondaryContainer)
        ) {
            items(viewModel.contactsList.size)
            {
                if(viewModel.contactsList[it].name.contains(search, ignoreCase = true) || viewModel.contactsList[it].number.contains(search, ignoreCase = true)) //optimized searching/filter
                ContactElement(viewModel.contactsList[it], navHostController, viewModel)
            }
        }
    }
    @Composable
    fun LazyColumnContacts(phone : MutableState<String>, navHostController: NavHostController, context: Context = LocalContext.current)  {

//        var selection : String? = null
//        var args : Array<String>? = null
//        if(search.isNotEmpty()){
//             selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ? OR ${ContactsContract.CommonDataKinds.Phone.NUMBER} LIKE ?"
//             args = arrayOf("%$search%","%$search%")
//        } the old code for searching (not optimized)
        val viewModel : ContactsScreenViewModel= ContactsScreenViewModel()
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
            val nameIndex =it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME) // request to data base in phone and get the name
            val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER) // also
            val photoUri = it.getColumnIndex(ContactsContract.CommonDataKinds.Photo.PHOTO_URI)// also

            while (it.moveToNext()) {

                viewModel.contactsList.add(
                    contactInfo(
                        it.getString(idIndex),
                        it.getString(nameIndex),
                        it.getString(numberIndex),
                        it.getString(photoUri)
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()

                .background(MaterialTheme.colorScheme.secondaryContainer)
        ) {
            items(viewModel.contactsList.size)
            {
                if((viewModel.contactsList[it].number.contains(phone.value, ignoreCase = true) || viewModel.contactsList[it].name.contains(phone.value, ignoreCase = true)) && viewModel.contactsList[it].number.startsWith("+", ignoreCase = true)) //optimized searching/filter
                ContactElement(viewModel.contactsList[it], navHostController, viewModel)
            }
        }
    }

    @Composable
    private fun ContactElement(it: contactInfo, navHostController: NavHostController, viewModel: ContactsScreenViewModel) {
        var name = if(it.name.length>12) // cutting name
            it.name.substring(0,12)+"..."
        else
            it.name

        var number = it.number
        Box(
            modifier = Modifier
                .clickable(onClick = {
                    viewModel.name = it.name
                    viewModel.number = it.number
                    viewModel.photoUri = it.photoUri
                    navHostController.navigate("Profile"){
                        launchSingleTop=true // make stack don't have more than one element
                    }
                })
                .fillMaxWidth()
                .padding(16.dp),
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
                            modifier = Modifier.size(24.dp)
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

    @Composable
    fun ContactPermissionHandler(
        onPermissionGranted: @Composable () -> Unit,
    ) {

        var context = LocalContext.current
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
        if(hasPermission)
            onPermissionGranted()
        else
        {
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

}