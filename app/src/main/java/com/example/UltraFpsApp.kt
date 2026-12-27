package com.example

import android.app.Application
import com.example.data.local.UltraFpsDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.engine.BoostController
import com.example.engine.DeviceTelemetryMonitor
import com.example.engine.SoundEffectsManager

class AppContainer(application: Application) {
    val database: UltraFpsDatabase = UltraFpsDatabase.getInstance(application)
    val preferences: AppPreferencesRepository = AppPreferencesRepository(application)
    val telemetryMonitor: DeviceTelemetryMonitor = DeviceTelemetryMonitor(application)
    val soundEffects: SoundEffectsManager = SoundEffectsManager()
    val boostController: BoostController = BoostController(application)
    val sensiManager: com.example.engine.ShizukuSensiManager = com.example.engine.ShizukuSensiManager(application)
}

class UltraFpsApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.sensiManager.startObserving()
        com.example.service.UpdateCheckWorker.schedulePeriodic(this)
    }
}
