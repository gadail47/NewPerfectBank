package com.example.myapplication.navigation.bars

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.example.myapplication.R
import com.example.myapplication.navigation.NavHosts
import java.time.LocalTime


class TopBar {
    @SuppressLint("NotConstructor")
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun MainScreenTopBar(nav: (NavKey) -> Unit) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top=25.dp)
        )
        {
            Mail(nav)
            Welcome()
            Profile(nav)
        }
    }

    @Composable
    fun Mail(nav: (NavKey) -> Unit) {
        Icon(
            painter = painterResource(
                R.drawable.ic_mail
            ),
            null,
            modifier = Modifier.clickable(
                onClick = {
                    nav(NavHosts.MainApp.MailScreens.Mail)
                }
            )
        )
    }

    @Composable
    fun Profile(nav: (NavKey)-> Unit) {
        Icon(
            painter = painterResource(
                R.drawable.ic_profile
            ),
            null,
            modifier = Modifier.clickable(onClick = {
                nav(NavHosts.MainApp.MainScreens.Settings)
                }
            )
        )
    }

    @Composable
    fun TransferScreenTopBar(back: () -> Unit, home : ()-> Unit, name : String) {
        Box(
            modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(R.drawable.ic_arrowback),
                    null,
                    modifier = Modifier
                        .size(45.dp)
                        .clickable(onClick = {
                            back()
                        }
                        )
                )
                Text(
                    name,
                    style = MaterialTheme.typography.headlineLarge,

                    )
                Icon(
                    painter = painterResource(R.drawable.ic_home),
                    null,
                    modifier = Modifier
                        .size(45.dp)
                        .clickable(onClick = {
                            home()
                        })
                )
            }
        }
    }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun Welcome() {

        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.SpaceBetween


        ) {
            Text(
                text =
                    when (LocalTime.now()) {
                        in (LocalTime.of(0, 0, 0)..LocalTime.of(5, 0, 0)) -> "Good Night"
                        in (LocalTime.of(5, 0, 1)..LocalTime.of(10, 0, 0)) -> "Good Morning"
                        in (LocalTime.of(10, 0, 1)..LocalTime.of(18, 0, 0)) -> "Good Day"
                        in (LocalTime.of(18, 0, 1)..LocalTime.of(22, 0, 0)) -> "Good Afternoon"
                        in (LocalTime.of(22, 0, 1)..LocalTime.of(23, 59, 59)) -> "Good Night"
                        else -> {
                            "Good Day"
                        }
                    },//making status according to time
                fontSize = 34.sp
            )
        }

    }

