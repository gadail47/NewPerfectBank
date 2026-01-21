package com.example.myapplication.auth

import androidx.compose.runtime.mutableStateOf
import com.example.myapplication.navigation.mainScreens.viewModels.Status

object IsLoad {
    val load = mutableStateOf<Status>(Status.None)

}