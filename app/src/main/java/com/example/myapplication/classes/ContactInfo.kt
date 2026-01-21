package com.example.myapplication.classes

import kotlinx.serialization.Serializable

@Serializable
class contactInfo {
    constructor(id: String, name: String, number: String, photoUri: String? = null){
        this.id = id
        this.name = name
        this.number = number
        this.photoUri = photoUri
    }

    var id : String
    var photoUri : String?
    var name : String
    var number : String
}