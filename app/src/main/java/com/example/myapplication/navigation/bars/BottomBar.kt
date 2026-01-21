package com.example.myapplication.navigation.bars

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.navigation3.runtime.NavKey
import com.example.myapplication.R
import com.example.myapplication.navigation.NavHosts.MainApp.MainScreens

class BottomBar {
    val navBarItems = listOf<MainScreens>(MainScreens.Home, MainScreens.Cards, MainScreens.Settings) // list with screens

    @Composable
     fun BottomNavigationBar(nav: (NavKey) -> Unit, lastOrNull: NavKey?, ) {
        NavigationBar {
            navBarItems.forEach { item ->
                NavigationBarItem(
                    selected =
                        if(lastOrNull!=null)
                            lastOrNull == item
                        else
                            false,
                    onClick = {
                        nav(item)
                    },
                    label = {
                        Text(item.name) // text under the icon
                    },
                    icon = {
                        when (item) {
                            MainScreens.Home -> Icon(
                                painter = painterResource(R.drawable.ic_home),
                                null,

                                )

                            MainScreens.Cards -> Icon(
                                painter = painterResource(R.drawable.ic_card),
                                null
                            )


                            MainScreens.Settings -> Icon(
                                painter = painterResource(R.drawable.ic_details),
                                null
                            )
                        }

                    }
                )
            }
        }

    }
}