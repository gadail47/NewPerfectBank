package com.example.myapplication.navigation.mainScreens.viewModels

import androidx.lifecycle.ViewModel
import com.example.myapplication.classes.contactInfo

class ContactsScreenViewModel : ViewModel() {
     var contactsList = mutableListOf<contactInfo>()
     var name : String = ""
     var number : String = ""
     var photoUri : String? = null

}