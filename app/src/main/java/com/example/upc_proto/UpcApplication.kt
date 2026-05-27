package com.example.upc_proto

import android.app.Application

class UpcApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize the PreferencesRepository so it is available globally
        PreferencesRepository.initialize(this)
    }
}
