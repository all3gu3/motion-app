package com.goldentrash.motionmusic.data.repository

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.goldentrash.motionmusic.domain.model.AccelerometerData
import com.goldentrash.motionmusic.domain.model.GyroscopeData
import com.goldentrash.motionmusic.domain.model.ProximityData
import com.goldentrash.motionmusic.domain.model.MotionSensorData
import com.goldentrash.motionmusic.domain.repository.SensorRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/**
 * Implementation of SensorRepository using Android's SensorManager.
 * 
 * This class follows the Single Responsibility Principle by focusing solely
 * on sensor data management and the Interface Segregation Principle by
 * implementing only the necessary sensor operations.
 * 
 * @property sensorManager Android SensorManager for accessing device sensors
 */
class SensorRepositoryImpl(
    private val sensorManager: SensorManager
) : SensorRepository {

    private val accelerometer: Sensor? = 
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    
    private val gyroscope: Sensor? = 
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    
    private val proximity: Sensor? = 
        sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

    private var currentAccelerometerData: AccelerometerData? = null
    private var currentGyroscopeData: GyroscopeData? = null
    private var currentProximityData: ProximityData? = null

    override fun observeSensorData(): Flow<MotionSensorData> = callbackFlow {
        val accelerometerListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                currentAccelerometerData = AccelerometerData(
                    x = event.values[0],
                    y = event.values[1],
                    z = event.values[2]
                )
                trySend(getCurrentSensorData())
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Not needed for this implementation
            }
        }

        val gyroscopeListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                currentGyroscopeData = GyroscopeData(
                    x = event.values[0],
                    y = event.values[1],
                    z = event.values[2]
                )
                trySend(getCurrentSensorData())
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Not needed for this implementation
            }
        }

        val proximityListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // Proximity sensor returns distance in cm
                currentProximityData = ProximityData(
                    distance = event.values[0]
                )
                trySend(getCurrentSensorData())
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Not needed for this implementation
            }
        }

        // Register listeners
        accelerometer?.let {
            sensorManager.registerListener(
                accelerometerListener,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        gyroscope?.let {
            sensorManager.registerListener(
                gyroscopeListener,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        proximity?.let {
            sensorManager.registerListener(
                proximityListener,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        // Send initial state
        trySend(getCurrentSensorData())

        awaitClose {
            sensorManager.unregisterListener(accelerometerListener)
            sensorManager.unregisterListener(gyroscopeListener)
            sensorManager.unregisterListener(proximityListener)
        }
    }.conflate() // Only keep the latest value

    override fun startMonitoring(intervalMillis: Long) {
        // Monitoring is handled by the Flow in observeSensorData()
        // The intervalMillis is used by the ViewModel to control emission frequency
    }

    override fun stopMonitoring() {
        // Cleanup is handled by the Flow's awaitClose
    }

    override fun isAccelerometerAvailable(): Boolean = accelerometer != null

    override fun isGyroscopeAvailable(): Boolean = gyroscope != null

    override fun isProximityAvailable(): Boolean = proximity != null

    private fun getCurrentSensorData(): MotionSensorData {
        return MotionSensorData(
            accelerometer = currentAccelerometerData,
            gyroscope = currentGyroscopeData,
            proximity = currentProximityData
        )
    }
}

