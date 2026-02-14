package com.example.myapplication.navigation.mainScreens.transfersScreens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

class ConfirmScreen {
    @Composable
    fun Confirm() {
        val coroutine = rememberCoroutineScope()
        Box(
            modifier = Modifier.fillMaxWidth()
            .fillMaxHeight()
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ){
            Text(
                text= "Success!",
                fontStyle = MaterialTheme.typography.headlineMedium.fontStyle,
                fontSize = MaterialTheme.typography.headlineMedium.fontSize
                )
            }
        }


    @Preview(
        showBackground = true,
        showSystemUi = true,

    )
    @Composable
    fun PreviewConfirm(){
        Confirm()
    }
}