package com.example.myapplication.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition

class Load {
    @Preview(
        showBackground = true,
        showSystemUi = true
    )
    @Composable
    fun LoadScreen()
    {
        Scaffold(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
            .fillMaxWidth()
            .fillMaxHeight()
        ){
            innerPadding ->
             Box(
                 modifier = Modifier
                     .fillMaxWidth()
                     .fillMaxHeight()
                     .padding(innerPadding),
                 contentAlignment = Alignment.Center
             ) {
                 Column(
                     horizontalAlignment = Alignment.CenterHorizontally
                 ) {
                     val composition by rememberLottieComposition(
                         LottieCompositionSpec.RawRes(com.example.myapplication.R.raw.load)
                     )
                     LottieAnimation(
                         composition = composition,
                         iterations = LottieConstants.IterateForever,
                         modifier = Modifier.size(120.dp)
                     )

                     Text("Loading...")
                 }
             }
         }
    }
}