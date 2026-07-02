package com.goldentrash.motionmusic.presentation.viewmodel

import android.content.Context
import android.hardware.SensorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.goldentrash.motionmusic.data.repository.SensorRepositoryImpl
import com.goldentrash.motionmusic.domain.usecase.MonitorSensorsUseCase

/**
 * Factory for creating ViewModels with dependencies.
 * 
 * This class follows the Factory Pattern and enables Dependency Injection
 * for ViewModels, adhering to the Dependency Inversion Principle.
 * 
 * @property context Application context for accessing system services
 */
class ViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SensorMonitorViewModel::class.java)) {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val sensorRepository = SensorRepositoryImpl(sensorManager)
            val monitorSensorsUseCase = MonitorSensorsUseCase(sensorRepository)
            
            return SensorMonitorViewModel(monitorSensorsUseCase, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

