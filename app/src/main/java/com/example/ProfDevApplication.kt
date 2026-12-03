package com.example

import android.app.Application
import com.google.firebase.FirebaseApp

class ProfDevApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Without google-services.json, the app intentionally stays in its local-only mode.
        if (resources.getIdentifier("google_app_id", "string", packageName) == 0) return

        val firebaseApp = FirebaseApp.getApps(this).firstOrNull()
            ?: FirebaseApp.initializeApp(this)
            ?: return
        AppCheckProviderInstaller.install(firebaseApp)
    }
}
