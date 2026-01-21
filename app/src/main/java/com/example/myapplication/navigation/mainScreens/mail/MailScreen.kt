package com.example.myapplication.navigation.mainScreens.mail

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.R

class MailScreen {
    @Composable
    fun Mail(){
        LazyColumn(
        )
        {
            item{
                Request(
                    {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_account),
                            null,
                            modifier = Modifier.size(45.dp)
                        )
                    },
                    "Name"
                )
            }
        }
    }
    @Composable
    fun Request(icon: @Composable ()-> Unit, name : String) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline)
        ){
            Row(
                modifier = Modifier.padding(8.dp)
            ) {
                icon()
                Text(name,
                    style = MaterialTheme.typography.headlineLarge
                )
            }
            Icon(
                painter = painterResource(id = R.drawable.ic_arrowdown),
                null,
                modifier = Modifier.rotate(270f)
            )
        }

    }
    @Composable
    @Preview(
        showBackground = true,
        showSystemUi = true
    )
    fun PreviewMail(){
        Mail()
    }
}