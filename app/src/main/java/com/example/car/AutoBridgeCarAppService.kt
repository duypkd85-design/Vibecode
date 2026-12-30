package com.example.car

import android.content.Intent
import android.content.res.Configuration
import androidx.car.app.CarAppService
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator
import com.example.BuildConfig

class AutoBridgeCarAppService : CarAppService() {
    override fun createHostValidator(): HostValidator {
        return if (BuildConfig.DEBUG) {
            HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
        } else {
            HostValidator.Builder(applicationContext)
                .addAllowedHosts(androidx.car.app.R.array.hosts_allowlist_sample)
                .build()
        }
    }

    override fun onCreateSession(): Session {
        return AutoBridgeCarSession()
    }
}

class AutoBridgeCarSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen {
        return AutoBridgeHomeScreen(carContext)
    }

    override fun onCarConfigurationChanged(newConfiguration: Configuration) {
        // Screens invalidate automatically when configuration changes
    }
}
