package com.example.appwithfirebase

import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Enable logging to see detailed Firestore errors in Logcat
        FirebaseFirestore.setLoggingEnabled(true)
    }
}
