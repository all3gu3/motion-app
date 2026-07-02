package com.goldentrash.motionmusic.domain.model

/**
 * Domain model representing accelerometer sensor data.
 * 
 * @property x Acceleration force along the x-axis (m/s²)
 * @property y Acceleration force along the y-axis (m/s²)
 * @property z Acceleration force along the z-axis (m/s²)
 * @property timestamp Time when the data was captured (milliseconds)
 */
data class AccelerometerData(
    val x: Float,
    val y: Float,
    val z: Float,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Domain model representing gyroscope sensor data.
 * 
 * @property x Rate of rotation around the x-axis (rad/s)
 * @property y Rate of rotation around the y-axis (rad/s)
 * @property z Rate of rotation around the z-axis (rad/s)
 * @property timestamp Time when the data was captured (milliseconds)
 */
data class GyroscopeData(
    val x: Float,
    val y: Float,
    val z: Float,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Domain model representing proximity sensor data.
 * 
 * @property distance Distance from the sensor to the nearest object (cm)
 * @property timestamp Time when the data was captured (milliseconds)
 */
data class ProximityData(
    val distance: Float,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Aggregated sensor data containing accelerometer, gyroscope, and proximity readings.
 * 
 * @property accelerometer Current accelerometer data, null if sensor unavailable
 * @property gyroscope Current gyroscope data, null if sensor unavailable
 * @property proximity Current proximity data, null if sensor unavailable
 */
data class MotionSensorData(
    val accelerometer: AccelerometerData?,
    val gyroscope: GyroscopeData?,
    val proximity: ProximityData?
)

