package com.example

import android.app.Application
import com.example.data.local.AutoBridgeDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.AutoBridgeRepository
import com.example.data.system.AppDiscoveryService
import com.example.data.system.CarConnectionMonitor

class AppContainer(application: Application) {
    private val database: AutoBridgeDatabase = AutoBridgeDatabase.getInstance(application)
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(application)
    val appDiscoveryService: AppDiscoveryService = AppDiscoveryService(application)
    val carConnectionMonitor: CarConnectionMonitor = CarConnectionMonitor(application)

    val repository: AutoBridgeRepository = AutoBridgeRepository(
        shortcutDao = database.shortcutDao(),
        profileDao = database.profileDao(),
        logDao = database.logDao(),
        splitPairDao = database.splitPairDao(),
        preferencesRepository = preferencesRepository,
        appDiscoveryService = appDiscoveryService,
        connectionMonitor = carConnectionMonitor
    )
}

class AutoBridgeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
