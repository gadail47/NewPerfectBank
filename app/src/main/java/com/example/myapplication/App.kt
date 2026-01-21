package com.example.myapplication

import android.app.Application
import android.content.Context

class App : Application() {
    companion object {
        lateinit var appContext: Context
            private set
        lateinit var AndroidAppContext : App
            private set
    }
    override fun onCreate() {
        super.onCreate()
        appContext = this
    }
}