package com.goldentrash.motionmusic.domain.usecase

import com.goldentrash.motionmusic.domain.model.MotionSensorData
import com.goldentrash.motionmusic.domain.repository.SensorRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Use case for monitoring sensor data at a specified interval.
 * 
 * This class follows the Single Responsibility Principle by encapsulating
 * the business logic for sensor monitoring with controlled frequency.
 * It also demonstrates the Open/Closed Principle - open for extension
 * but closed for modification.
 * 
 * @property sensorRepository Repository for accessing sensor data
 */
class MonitorSensorsUseCase(
    private val sensorRepository: SensorRepository
) {
    /**
     * Execute the use case to monitor sensors at specified intervals.
     * 
     * @param intervalMillis Time between sensor readings in milliseconds
     * @return Flow of MotionSensorData emitted at the specified interval
     */
    operator fun invoke(intervalMillis: Long): Flow<MotionSensorData> = flow {
        var lastEmitTime = 0L
        
        sensorRepository.observeSensorData().collect { sensorData ->
            val currentTime = System.currentTimeMillis()
            
            // Emit data only if enough time has passed since last emission
            if (currentTime - lastEmitTime >= intervalMillis) {
                emit(sensorData)
                lastEmitTime = currentTime
            }
        }
    }

    /**
     * Check if required sensors are available.
     * 
     * @return Triple of booleans (accelerometer available, gyroscope available, proximity available)
     */
    fun checkSensorAvailability(): Triple<Boolean, Boolean, Boolean> {
        return Triple(
            sensorRepository.isAccelerometerAvailable(),
            sensorRepository.isGyroscopeAvailable(),
            sensorRepository.isProximityAvailable()
        )
    }
}

