package com.example.myapplication.navigation.mainScreens.mail

import android.os.Build
import android.os.Build.VERSION_CODES.VANILLA_ICE_CREAM
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.R
import com.example.myapplication.navigation.mainScreens.viewModels.PrivateMessageViewModel
import com.example.myapplication.network.assistant.Message

class PrivateMessage {
    @RequiresApi(VANILLA_ICE_CREAM)
    @Composable
    fun Messages(
        viewModel: PrivateMessageViewModel = viewModel()
    ){
        var text by remember{ mutableStateOf("") }
        //TODO Make api that makes request to server that get any messages
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ){
            LazyColumn(
                reverseLayout = false,
                modifier = Modifier.padding(bottom = 80.dp)
            ) {
                items(viewModel.messages.size) {
                    if(viewModel.messages[it].role != Role.System.name){
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                            ,
                            contentAlignment =
                                if (viewModel.messages[it].role == Role.User.name)
                                    Alignment.CenterEnd
                                else
                                    Alignment.CenterStart

                        ) {
                            Row(
                                verticalAlignment = Alignment.Top
                            ) {
                                if (viewModel.messages[it].role != Role.User.name) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_account),
                                        null
                                    )
                                }
                                Box(
                                    contentAlignment = Alignment.TopStart,
                                    modifier = Modifier
                                        .clip(
                                            MaterialTheme.shapes.large
                                        )
                                        .background(
                                            if (viewModel.messages[it].role == Role.User.name)
                                                MaterialTheme.colorScheme.secondaryContainer
                                            else
                                                MaterialTheme.colorScheme.primaryContainer,
                                        )
                                    ,

                                    ) {
                                    Text(
                                        viewModel.messages[it].content,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                                if (viewModel.messages[it].role == Role.User.name)
                                    Icon(
                                        painter = painterResource(R.drawable.ic_account),
                                        null
                                    )
                            }
                        }
                    }
                }
            }

        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            contentAlignment = Alignment.BottomCenter
        ){
            Box(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Message") },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(
                                R.drawable.delete
                            ),
                            null,
                            modifier = Modifier.clickable(
                                onClick = {
                                    val temp = viewModel.messages.first()
                                    viewModel.messages.clear()
                                    viewModel.messages.add(temp)
                                }
                            )
                        )
                    },
                    trailingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_send),
                            null,
                            modifier = Modifier.clickable(onClick = {
                                viewModel.messages.add(
                                    Message(
                                        Role.User.name,
                                        text
                                    )
                                )
                                text = ""
                                viewModel.sendAi()

                            })
                        )
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            viewModel.messages.add(
                                Message(
                                    Role.User.name,
                                    text
                                )
                            )
                            text = ""
                            viewModel.sendAi()
                        }
                    )
                )
            }
        }
    }
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    @Preview(
        showBackground = true,
        showSystemUi = true
    )
    fun PreviewMessages(){
    }
}
sealed class Role(val name : String) {
    data object User : Role("user")
    data object System : Role("system")
    data object Assistant : Role("assistant")
}