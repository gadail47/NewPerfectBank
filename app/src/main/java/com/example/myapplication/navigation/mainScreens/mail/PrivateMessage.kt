package com.example.myapplication.navigation.mainScreens.mail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import java.time.LocalDate

class PrivateMessage {
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun Messages(){
        var text by remember{ mutableStateOf("") }
        val list = mutableListOf<Message>(Message("hi", LocalDate.now(), true ), Message("helo", LocalDate.now(), false ),)
        //TODO Make api that makes request to server that get any messages
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom
        ){
            LazyColumn(
                reverseLayout = true,
            ) {
                items(list.size) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment =
                            if(list[it]._isMe)
                                Alignment.CenterEnd
                            else
                                Alignment.CenterStart

                    ){
                        Row(
                            verticalAlignment = Alignment.Top
                        ) {
                            if(!list[it]._isMe) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_account),
                                    null
                                )
                            }
                            Box(
                                contentAlignment = Alignment.TopStart,
                                modifier = Modifier.background(
                                    if (list[it]._isMe)
                                        MaterialTheme.colorScheme.secondaryContainer
                                    else
                                        MaterialTheme.colorScheme.primaryContainer,
                                ),

                                ) {
                                Text(
                                    list[it]._text,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                            if(list[it]._isMe)
                                Icon(
                                    painter = painterResource(R.drawable.ic_account),
                                    null
                                )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier.padding(16.dp)
            ){
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Message") },
                     trailingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_send),
                            null,
                            modifier = Modifier.clickable(onClick = {
                                list.add(Message(text, LocalDate.now(), true))
                                text = ""
                            })
                        )
                    }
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
        Messages()
    }
}
class Message(text: String, date : LocalDate, isMe : Boolean){
    var _text : String = text
    val _date1 : LocalDate = date
    val _isMe : Boolean = isMe
}