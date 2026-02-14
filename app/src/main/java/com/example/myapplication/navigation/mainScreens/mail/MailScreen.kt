package com.example.myapplication.navigation.mainScreens.mail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.R
import com.example.myapplication.navigation.mainScreens.viewModels.MailScreenViewModel
import com.example.myapplication.network.responses.Request

class MailScreen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Mail(onClick: () -> Boolean, viewModel : MailScreenViewModel = viewModel()) {
        val state = rememberPullToRefreshState()
        val coroutineScope = rememberCoroutineScope()
        PullToRefreshBox(
            state = state,
            isRefreshing = viewModel.isScreenRefresh.collectAsState().value,
            onRefresh = {
                viewModel.refresh()
            }
        ){
        LazyColumn(
        )
        {
            item {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline)
                        .clickable(
                            onClick = {
                                onClick()
                            }
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.padding(8.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_ai),
                                null
                            )
                        }
                        Column() {
                            Text(
                                "AI assistant"
                            )
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrowdown),
                        null,
                        modifier = Modifier.rotate(-90f)
                    )
                }
            }
            items(viewModel.list.size) {
                Request(
                    {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_account),
                            null,
                            modifier = Modifier.size(45.dp)
                        )
                    },
                    viewModel.list[it],
                    onAccept = {
                        viewModel.acceptRequest(viewModel.list[it].id.toInt())
                    },
                    onDeny = {
                        viewModel.deleteRequest(viewModel.list[it].id.toInt())
                    }
                )
            }
        }
    }
    }
    @Composable
    fun Request(icon: @Composable ()-> Unit,
                request: Request,
                onAccept : ()-> Unit,
                onDeny : () -> Unit
    ) {
        var isOpened by remember{ mutableStateOf(false) }
        val digit by animateFloatAsState(
            targetValue = if (isOpened) -90f else 0f
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline)
                .clickable(
                    onClick = {
                        isOpened = !isOpened
                    }
                )
        ){
            Row(
                modifier = Modifier.padding(8.dp)
            ) {
                icon()
                Column(){
                    Text(
                        "bank account: ${request.bankaccount_receiver}"
                    )
                }
            }
            Icon(
                painter = painterResource(id = R.drawable.ic_arrowdown),
                null,
                modifier = Modifier.rotate(digit)
            )
        }
        AnimatedVisibility(
            visible = isOpened
        ) {
            LazyColumn(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                item{
                    if (request.description.isNotEmpty())
                        Box(Modifier.fillMaxWidth()) {
                            Text(
                                "Description: ${request.description}",
                                Modifier.padding(16.dp)
                            )
                        }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Box(
                            modifier = Modifier
                                .clickable(
                                    onClick = {
                                        onAccept()
                                    }
                                )
                                .size(45.dp)
                                .background(
                                    Color(133, 187, 101)

                                ), //accept
                            contentAlignment = Alignment.Center
                        )
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_accept),
                                null
                            )
                        }
                        Box(
                        ){
                            Text(
                                "Amount: ${request.amount} $",
                                fontSize = MaterialTheme.typography.headlineMedium.fontSize
                            )

                        }
                        Box(
                            modifier = Modifier
                                .size(45.dp)
                                .background(
                                    Color(220, 53, 69)

                                )
                                .clickable(
                                    onClick = {
                                        onDeny()
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ){
                            Icon(
                                painterResource(R.drawable.ic_deny),
                                null
                            ) //deny+
                        }
                    }
                }
            }
        }

    }
    @Composable
    @Preview(
        showBackground = true,
        showSystemUi = true
    )
    fun PreviewMail(){

    }
}