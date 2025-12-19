package ai.vigilant.app

import ai.vigilant.app.sensing.AlertManager
import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class VigilantAiApp : Application() {
    
    @Inject
    lateinit var alertManager: AlertManager
    
    @Inject
    lateinit var fusionEngine: ai.vigilant.app.sensing.FusionEngine
    
    fun retrieveAlertManager(): AlertManager = alertManager
    
    fun retrieveFusionEngine(): ai.vigilant.app.sensing.FusionEngine = fusionEngine
}