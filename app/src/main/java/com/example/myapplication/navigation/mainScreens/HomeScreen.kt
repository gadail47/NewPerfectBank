@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.myapplication.navigation.mainScreens


import android.content.ClipData
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.myapplication.R
import com.example.myapplication.classes.Currency
import com.example.myapplication.dataStore.CurrencyOfUser
import com.example.myapplication.navigation.NavHosts
import com.example.myapplication.navigation.mainScreens.viewModels.HomeScreenViewModel
import com.example.myapplication.navigation.mainScreens.viewModels.ListStatus
import com.example.myapplication.navigation.myButtons.TransactionsButton
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

class HomeScreen {
    @OptIn(ExperimentalMaterial3Api::class)
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun Home(
        toTransfer: (NavKey) -> Unit,
        viewModel: HomeScreenViewModel = viewModel(),
        toRequest: (NavHosts.MainApp.TransferScreens.Request) -> Unit
    ) {
        LocalContext.current
        val state = rememberScrollState()
        PullToRefreshBox(
            isRefreshing = viewModel.isScreenRefresh.collectAsState().value,
            onRefresh = { viewModel.refreshScreen() }
        ){
            Column(
                modifier = Modifier
                    .padding()
                    .verticalScroll(state)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Balance(viewModel)
                TransactionsButton(toTransfer, toRequest, viewModel.bankAccount.collectAsState().value?:"")
                MyRecentTransactions("Recent Transactions", viewModel)
            }
        }
    }



    }
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun MyRecentTransactions(text: String, viewModel: HomeScreenViewModel) {
        val lazyList = rememberLazyListState()
        val isOpened = remember { mutableStateOf<Boolean>(false) } //arrow
        val historyArrow= animateFloatAsState(
            targetValue = if (isOpened.value) 180f else 0f
            ,
            animationSpec = spring(1f)
        ) // animating arrow rotate
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ){
            Row(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .fillMaxWidth()
                    .clickable(
                        onClick = {
                            isOpened.value = !isOpened.value
                            viewModel.history(0)
                        }
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,

            )//row-> (Icon+Text)+Icon
            {
                IconAndText(text) //row -> Icon+Text
                ArrowDown(historyArrow)
            }
            AnimatedVisibility(
                visible = isOpened.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)

            )//Column that visible when we click on arrow
            {
                PullToRefreshBox(
                    state = rememberPullToRefreshState(),
                    isRefreshing = viewModel.isHistoryListRefresh.collectAsState().value,
                    onRefresh = {
                        viewModel.historyListStatus.value = ListStatus.None
                        viewModel.refreshHistoryList()
                    },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .fillMaxHeight()
                        .fillMaxWidth()
                ){
                    LazyColumn(
                        state = lazyList
                    ) {
                        if (viewModel.historyList.isEmpty())
                            item {
                                Box(
                                    Modifier.width(300.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("You haven't made any transactions yet")
                                }
                            }
                        items(viewModel.historyList.size) { index ->
                            HistoryRecord(
                                viewModel.historyList[index]!!.date,
                                viewModel.historyList[index]!!.amount
                            )

                        }
                    }
                }
            }
        }
        LaunchedEffect(lazyList.canScrollForward) {
            if(!lazyList.canScrollForward && viewModel.historyListStatus.value != ListStatus.End && viewModel.historyListStatus.value != ListStatus.Load){ //if bottom and list is not end and no waiting response
                viewModel.historyPage.value++ // increment value
                viewModel.history(viewModel.historyPage.value) // asking for new page
            }
        }
    }
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    private fun HistoryRecord(
        date : String,
        amount: Double,
    ){
        val outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm")

        // 2. Парсим строку с датой и обрабатываем возможные ошибки
        val formattedDate = try {
            val parsedDate = OffsetDateTime.parse(date) // Используем OffsetDateTime для парсинга ISO строки
            parsedDate.format(outputFormatter)
        } catch (e: Exception) {
            "Invalid date" // Безопасное значение на случай ошибки
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ){
                Box( // sender or receiver icon box
                    Modifier.padding(end = 16.dp)
                ) {
                    if (amount > 0)
                        Icon(
                            painter = painterResource(R.drawable.ic_transfer),
                            null
                        ) // sender icon
                    else
                        Icon(
                            painter = painterResource(R.drawable.ic_sendmoney),
                            null
                        ) // receiver icon
                }
                Text(
                    "$amount ${CurrencyOfUser.getDefaultCurrency().collectAsState(initial = Currency.USD).value.getSymbol()}",
                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                    color =
                        if (amount > 0)
                            Color(133, 187, 101) // green color
                        else
                            Color(220, 53, 69), // red color
                )
            }
            Text(
                formattedDate,
                modifier = Modifier.padding(end = 16.dp)
            )
        }
    }

    @Composable
    private fun IconAndText(text: String) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (text) {
                "Recent Transactions" -> Icon(
                    painter = painterResource(R.drawable.ic_history),
                    null,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                "Credit Card" ->
                    Icon(
                        painter = painterResource(R.drawable.ic_card),
                        null
                    )
            }
            Text(
                text,
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(vertical = 16.dp)
            )

        }
    }

    @Composable
    private fun ArrowDown(historyArrow: State<Float>) {
        Icon(
            painter = painterResource(R.drawable.ic_arrowdown),
            null,
            modifier = Modifier

                .rotate(historyArrow.value)

        )
    }



    @RequiresApi(Build.VERSION_CODES.O)
    @Preview
        (
                showBackground = true,
                showSystemUi = true,
                )
    @Composable
    private fun HomePreview() {
    }


    @Composable
    fun Balance(viewModel: HomeScreenViewModel) {
        val clipboard = LocalClipboard.current
        val coroutineScope = rememberCoroutineScope()
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth()
        )
        {
            Box(
                modifier = Modifier
                    .shadow(16.dp, MaterialTheme.shapes.medium)
                    .clip(MaterialTheme.shapes.large)
                    .fillMaxWidth(0.80f)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center

            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(150.dp),
                    verticalArrangement = Arrangement.SpaceBetween


                    ) {
                    Text("Account balance", style = MaterialTheme.typography.titleMedium)
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ){
                        Text(
                            "${viewModel.balance.collectAsState().value} ${viewModel.currency.collectAsState(initial = Currency.USD).value.getSymbol()}",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text("Account: ${viewModel.bankAccount.collectAsState().value}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.clickable(onClick = {
                            val clipData  = ClipData.newPlainText("Account", viewModel.bankAccount.value)
                            coroutineScope.launch{
                                clipboard.setClipEntry(
                                    clipData.toClipEntry()
                                )
                            }
                        })
                        )
                }
            }

        }
    }
