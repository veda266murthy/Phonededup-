package com.veda266.phonededup

import android.app.Application
import com.google.firebase.FirebaseApp

class PhoneDedupApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
