package com.example.myapplication.navigation.mainScreens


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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.myapplication.R
import com.example.myapplication.classes.Currency
import com.example.myapplication.navigation.mainScreens.viewModels.HomeScreenViewModel
import com.example.myapplication.navigation.myButtons.TransactionsButton

class HomeScreen {
    @OptIn(ExperimentalMaterial3Api::class)
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun Home(add: (NavKey) -> Unit, viewModel: HomeScreenViewModel = viewModel()) {
        LocalContext.current
        val state = rememberScrollState()
        viewModel.getBalanceAndAccount()
        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing.value,
            onRefresh = { viewModel.refresh() }
        ){
            Column(
                modifier = Modifier
                    .padding()
                    .verticalScroll(state)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Balance(viewModel)
                TransactionsButton(add)
                MyRecentTransactions("Recent Transactions")
            }
        }
    }



    }
    @Composable
    fun MyRecentTransactions(text: String) {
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
                LazyColumn(
                    modifier = Modifier
                        .clip(
                            MaterialTheme.shapes.medium.copy(
                                topStart = ShapeDefaults.ExtraSmall.topStart,
                                topEnd = ShapeDefaults.ExtraSmall.topStart,
                            )
                        )
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    items(100) {
                        Text(
                            "Hi",
                            modifier = Modifier
                                .padding(16.dp)
                        )
                    }
                }
            }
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
                            "${viewModel.balance} ${viewModel.currency.collectAsState(initial = Currency.USD).value.getSymbol()}",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text("Account: ${viewModel.bankAccount}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.clickable(onClick = {

                        })
                        )
                }
            }

        }
    }
