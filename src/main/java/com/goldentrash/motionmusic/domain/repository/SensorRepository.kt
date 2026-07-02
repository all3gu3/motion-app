package com.goldentrash.motionmusic.domain.repository

import com.goldentrash.motionmusic.domain.model.MotionSensorData
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for accessing sensor data.
 * 
 * This interface follows the Dependency Inversion Principle (SOLID) by defining
 * an abstraction that the domain layer depends on, while the implementation
 * resides in the data layer.
 */
interface SensorRepository {
    /**
     * Observe sensor data as a Flow that emits updates.
     * 
     * @return Flow of MotionSensorData containing current sensor readings
     */
    fun observeSensorData(): Flow<MotionSensorData>

    /**
     * Start monitoring sensors with the specified update interval.
     * 
     * @param intervalMillis Time between sensor readings in milliseconds
     */
    fun startMonitoring(intervalMillis: Long)

    /**
     * Stop monitoring sensors and release resources.
     */
    fun stopMonitoring()

    /**
     * Check if accelerometer sensor is available on the device.
     * 
     * @return true if accelerometer is available, false otherwise
     */
    fun isAccelerometerAvailable(): Boolean

    /**
     * Check if gyroscope sensor is available on the device.
     * 
     * @return true if gyroscope is available, false otherwise
     */
    fun isGyroscopeAvailable(): Boolean

    /**
     * Check if proximity sensor is available on the device.
     * 
     * @return true if proximity is available, false otherwise
     */
    fun isProximityAvailable(): Boolean
}

