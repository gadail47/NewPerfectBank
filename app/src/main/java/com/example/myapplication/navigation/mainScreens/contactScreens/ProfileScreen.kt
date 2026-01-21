package com.example.myapplication.navigation.mainScreens.contactScreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.navigation.mainScreens.viewModels.ContactsScreenViewModel

class ProfileScreen{
    @Composable
    fun Profile(navHostController: NavHostController, viewModel: ContactsScreenViewModel) {

        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center

                ) {
                    if (viewModel.photoUri == null)
                        Icon(
                            painter = painterResource(R.drawable.ic_myperson),
                            null,
                            modifier = Modifier.size(200.dp)
                                .clip(CircleShape)
                        )
                    else
                        AsyncImage(
                            model = viewModel.photoUri,
                            null,
                            modifier = Modifier.size(200.dp)
                                .clip(MaterialTheme.shapes.extraLarge)
                        )
                }
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        viewModel.name,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        viewModel.number,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
            }
        }

    }

}