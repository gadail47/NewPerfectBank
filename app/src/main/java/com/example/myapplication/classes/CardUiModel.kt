package com.example.myapplication.classes

import androidx.compose.runtime.mutableStateOf
import com.example.myapplication.navigation.mainScreens.CardStatus
import kotlinx.coroutines.flow.MutableStateFlow

class CardUiModel {
    var isCvcShowed = mutableStateOf(false)
    var isNumbersShowed = MutableStateFlow<CardStatus>(CardStatus.Hidden)

}