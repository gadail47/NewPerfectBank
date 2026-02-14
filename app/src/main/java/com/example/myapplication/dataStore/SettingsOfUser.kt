package com.example.myapplication.dataStore

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication.App
import com.example.myapplication.classes.Currency
import com.example.myapplication.navigation.mainScreens.Theme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore("settings")

object CurrencyOfUser {
    object keys {
        val currency = stringPreferencesKey("currency")
        val theme: String = "theme"
    }

    suspend fun setDefaultCurrency(сurrency: Currency) {
        App.appContext.dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[keys.currency] = сurrency.name
            }
        }
    }

    fun getDefaultCurrency(): Flow<Currency> {
        return App.appContext.dataStore.data.map { preferences ->
            val currencyName = preferences[keys.currency] ?: Currency.USD.name
            try {
                Currency.valueOf(currencyName)
            } catch (e: IllegalArgumentException) {
                Currency.USD
            } as Currency

        }

    }

    object ImageOfUser {
        object keys {
            val image = stringPreferencesKey("image")
        }

        suspend fun setDefaultImage(uri: Uri) {
            App.appContext.dataStore.updateData {
                it.toMutablePreferences().also { preferences ->
                    preferences[keys.image] = uri.toString()
                }

            }
        }

        fun getDefaultImage(): Flow<Uri?> {
            return App.appContext.dataStore.data.map { preferences ->
                preferences[keys.image]?.toUri()
            }
        }
    }
    object DefaultVariables{
        object keys{
            val phone = stringPreferencesKey("phone")
            val mail = stringPreferencesKey("mail")
            val theme = stringPreferencesKey("theme")
        }
        suspend fun setPhone(phone : String){
            App.appContext.dataStore.updateData {
                it.toMutablePreferences().also { preferences ->
                    preferences[keys.phone] = phone
                }
            }
        }
        fun getPhone() : Flow<String?>{
            return App.appContext.dataStore.data.map { preferences ->
                preferences[keys.phone]
            }
        }
        suspend fun setMail(mail : String){
            App.appContext.dataStore.updateData {
                it.toMutablePreferences().also { preferences ->
                    preferences[keys.mail] = mail
                }
            }
        }
        fun getMail() : Flow<String?>{
            return App.appContext.dataStore.data.map { preferences ->
                preferences[keys.mail]
            }
        }
        fun getTheme() : Flow<Theme>{
            return App.appContext.dataStore.data.map { preferences ->
                when(preferences[keys.theme]){
                    "light" -> Theme.Light
                    "dark" -> Theme.Dark
                    else -> Theme.System
                }
            }
        }
        suspend fun setTheme(theme : Theme){
                App.appContext.dataStore.updateData {
                    it.toMutablePreferences().also { preferences ->
                        preferences[keys.theme] = when(theme) {
                            Theme.Light -> "light"
                            Theme.Dark -> "dark"
                            Theme.System -> "system"
                        }

                    }
                }
        }

    }
}