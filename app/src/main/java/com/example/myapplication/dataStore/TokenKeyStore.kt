package com.example.myapplication.dataStore

import android.content.Context
import androidx.core.content.edit

class TokenKeyStore(context: Context) {

    private val refreshPreference = context.getSharedPreferences("token", Context.MODE_PRIVATE) // dataStore
    private val ivPreference = context.getSharedPreferences("iv", Context.MODE_PRIVATE)// dataStore

    fun getRefresh() : String // getting cipher of refresh token DO NOT USE THIS WITHOUT DECRYPT
    {
        if(refreshPreference.getString("refresh", "").isNullOrEmpty())
            return ""
        return refreshPreference.getString("refresh", "").toString()
    }
    fun setRefresh(refresh : String)
    {
        refreshPreference.edit { putString("refresh", refresh) }
    }
    fun setIv(iv : String) // getting iv of refresh token
    {
        ivPreference.edit { putString("iv", iv) }
    }
    fun getIv() : String {
        if (ivPreference.getString("iv", "").isNullOrEmpty())
            return ""
        return ivPreference.getString("iv", "").toString()
    }
}