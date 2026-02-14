package com.example.myapplication.navigation.myButtons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.example.myapplication.R
import com.example.myapplication.navigation.NavHosts
import com.example.myapplication.navigation.NavHosts.MainApp.TransferScreens.Request
import com.example.myapplication.navigation.NavHosts.MainApp.TransferScreens.Transfer

@Composable
fun TransactionsButton(
    add: (NavKey) -> Unit,
    toRequest: (Request) -> Unit,
    bankAccount: String
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    )
    {
        ActionButton(Transfer, add)
        ActionButton1(Request, {
            toRequest(
                Request(
                    bank_account_receiver = bankAccount
                )
            )
        })
    }
}

@Composable
fun ActionButton1(key: Request.Companion, add: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable(onClick = { add() })
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)

        ) {


            if (key == Transfer) {
                Icon(
                    painter = painterResource(R.drawable.ic_sendmoney),
                    null
                )
            } // icon money
            else {
                Icon(
                    painter = painterResource(R.drawable.ic_request),
                    null
                )

            } //icon money bag
            Text(
                "Request",
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
    }
}

@Composable
private fun ActionButton(key: NavHosts.MainApp.TransferScreens, add: (NavKey) -> Unit) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable(onClick = { add(key) })
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)

        ) {


            if (key == Transfer) {
                Icon(
                    painter = painterResource(R.drawable.ic_sendmoney),
                    null
                )
            } // icon money
            else {
                Icon(
                    painter = painterResource(R.drawable.ic_request),
                    null
                )

            } //icon money bag
            Text(
                key.name,
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
    }
}