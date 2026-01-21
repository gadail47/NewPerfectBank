package com.example.myapplication.navigation.mainScreens.transfersScreens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.network.requests.TransferRequest

class ConfirmScreen {
    @Composable
    fun Confirm(TransferRequest: TransferRequest) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
            .fillMaxHeight()

        ){
            Text(
                text= "Success!",
                fontStyle = MaterialTheme.typography.headlineMedium.fontStyle,
                fontSize = MaterialTheme.typography.headlineMedium.fontSize
                )
            Column() {
                Text("Current balance : ")// TODO make an ask to server

            }
        }
    }
    @Preview(
        showBackground = true,
        showSystemUi = true,

    )
    @Composable
    fun PreviewConfirm(){
        Confirm(TransferRequest("10",10.0))
    }
}