package com.goldentrash.motionmusic.presentation.viewmodel

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldentrash.motionmusic.R
import com.goldentrash.motionmusic.domain.model.*
import com.goldentrash.motionmusic.domain.physics.CollisionInfo
import com.goldentrash.motionmusic.domain.physics.PhysicsEngine
import com.goldentrash.motionmusic.domain.usecase.MonitorSensorsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for managing sensor monitoring state and business logic.
 * 
 * This class follows the Single Responsibility Principle by managing only
 * the presentation logic and state for sensor monitoring. It demonstrates
 * the Dependency Inversion Principle by depending on the abstraction
 * (MonitorSensorsUseCase) rather than concrete implementations.
 */
class SensorMonitorViewModel(
    private val monitorSensorsUseCase: MonitorSensorsUseCase,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SensorMonitorUiState())
    val uiState: StateFlow<SensorMonitorUiState> = _uiState.asStateFlow()

    private var monitoringJob: Job? = null
    private var physicsJob: Job? = null
    private val physicsEngine = PhysicsEngine()
    
    private val vibrator = context.getSystemService(Vibrator::class.java)
    private var mediaPlayer: MediaPlayer? = null
    private var wasProximityClose = false  // Track previous state to avoid repeated sound

    // Human reference: eye height 145cm, 30cm in front
    private val humanEyeHeight = 1.45f
    private val humanFrontDistance = 0.30f
    
    // Proximity threshold in cm
    private val proximityThreshold = 0.50f

    init {
        checkSensorAvailability()
        startMonitoring()
    }

    /**
     * Update the monitoring frequency (monitorTime).
     * 
     * @param monitorTime Time interval in seconds (0.1 to 1.0)
     */
    fun updateMonitorTime(monitorTime: Float) {
        val config = MonitorConfig(monitorTime)
        _uiState.update { it.copy(monitorConfig = config) }
        
        // Restart monitoring with new interval
        startMonitoring()
    }

    /**
     * Update ball radius configuration.
     * Also updates paddle radius to be 2x ball radius.
     */
    fun updateBallRadius(radius: Float) {
        val newConfig = _uiState.value.ballConfig.copy(ballRadius = radius)
        val newPaddleState = _uiState.value.paddleState.copy(radius = radius * 2f)
        _uiState.update { 
            it.copy(
                ballConfig = newConfig,
                paddleState = newPaddleState
            )
        }
    }

    /**
     * Update ball mass configuration.
     */
    fun updateBallMass(mass: Float) {
        val newConfig = _uiState.value.ballConfig.copy(ballMass = mass)
        _uiState.update { it.copy(ballConfig = newConfig) }
    }

    /**
     * Update cage radius configuration.
     */
    fun updateCageRadius(radius: Float) {
        val newConfig = _uiState.value.ballConfig.copy(cageRadius = radius)
        _uiState.update { it.copy(ballConfig = newConfig) }
    }

    /**
     * Update bounciness configuration.
     */
    fun updateBounciness(bounciness: Float) {
        val newConfig = _uiState.value.ballConfig.copy(bounciness = bounciness)
        _uiState.update { it.copy(ballConfig = newConfig) }
    }
    
    /**
     * Calibrate SpaceTiler to current phone position.
     * Sets the current accelerometer readings as the zero/neutral position.
     */
    fun calibrateSpaceTiler() {
        val accelData = _uiState.value.sensorData.accelerometer
        if (accelData != null) {
            _uiState.update {
                it.copy(
                    calibrationX = accelData.x,
                    calibrationY = accelData.y,
                    calibrationZ = accelData.z
                )
            }
        }
    }

    /**
     * Place or reset the ball at current phone position.
     */
    fun toggleBallPlacement() {
        val currentState = _uiState.value
        
        if (currentState.ballState.isActive) {
            // Reset ball
            _uiState.update {
                it.copy(ballState = SphereBallState(Vector3.ZERO, Vector3.ZERO, false))
            }
            physicsJob?.cancel()
        } else {
            // Place ball at initial position (eye height, 30cm in front)
            val initialPosition = Vector3(0f, humanEyeHeight, humanFrontDistance)
            val ballInfo = SphereBallInfo(
                position = initialPosition,
                orientation = Vector3(0f, 0f, -1f),  // Facing user
                timestamp = System.currentTimeMillis()
            )
            
            _uiState.update {
                it.copy(
                    ballState = SphereBallState(initialPosition, Vector3.ZERO, true),
                    ballPlacementInfo = ballInfo
                )
            }
            
            startPhysicsSimulation()
        }
    }

    /**
     * Start or restart sensor monitoring with current configuration.
     */
    private fun startMonitoring() {
        monitoringJob?.cancel()
        
        val intervalMillis = _uiState.value.monitorConfig.toMilliseconds()
        
        monitoringJob = viewModelScope.launch {
            monitorSensorsUseCase(intervalMillis).collect { sensorData ->
                _uiState.update { currentState ->
                    // Update time series data for accelerometer (keep last 119, add new = 120 total)
                    val newAccelX = sensorData.accelerometer?.let { accel ->
                        listOf(accel.x) + currentState.accelXHistory.take(119)
                    } ?: currentState.accelXHistory
                    
                    val newAccelY = sensorData.accelerometer?.let { accel ->
                        listOf(accel.y) + currentState.accelYHistory.take(119)
                    } ?: currentState.accelYHistory
                    
                    val newAccelZ = sensorData.accelerometer?.let { accel ->
                        listOf(accel.z) + currentState.accelZHistory.take(119)
                    } ?: currentState.accelZHistory
                    
                    // Update time series data for gyroscope (keep last 119, add new = 120 total)
                    val newGyroX = sensorData.gyroscope?.let { gyro ->
                        listOf(gyro.x) + currentState.gyroXHistory.take(119)
                    } ?: currentState.gyroXHistory
                    
                    val newGyroY = sensorData.gyroscope?.let { gyro ->
                        listOf(gyro.y) + currentState.gyroYHistory.take(119)
                    } ?: currentState.gyroYHistory
                    
                    val newGyroZ = sensorData.gyroscope?.let { gyro ->
                        listOf(gyro.z) + currentState.gyroZHistory.take(119)
                    } ?: currentState.gyroZHistory
                    
                    // Update paddle state from sensor data
                    val paddleState = updatePaddleFromSensorData(
                        sensorData,
                        currentState.paddleState,
                        intervalMillis / 1000f
                    )
                    
                    currentState.copy(
                        sensorData = sensorData,
                        accelXHistory = newAccelX,
                        accelYHistory = newAccelY,
                        accelZHistory = newAccelZ,
                        gyroXHistory = newGyroX,
                        gyroYHistory = newGyroY,
                        gyroZHistory = newGyroZ,
                        paddleState = paddleState
                    )
                }
                
                // Handle proximity sensor sound playback
                handleProximitySound(sensorData)
            }
        }
    }
    
    /**
     * Handle proximity sensor sound playback when distance < threshold.
     */
    private fun handleProximitySound(sensorData: MotionSensorData) {
        sensorData.proximity?.let { proximity ->
            val isClose = proximity.distance < proximityThreshold
            
            // Only play sound on transition from far to close
            if (isClose && !wasProximityClose) {
                playProximitySound()
            }
            
            wasProximityClose = isClose
        }
    }
    
    /**
     * Play the proximity alert sound.
     */
    private fun playProximitySound() {
        try {
            // Release previous player if exists
            mediaPlayer?.release()
            
            // Create and play new sound
            mediaPlayer = MediaPlayer.create(context, R.raw.strum)
            mediaPlayer?.setOnCompletionListener {
                it.release()
            }
            mediaPlayer?.start()
        } catch (e: Exception) {
            // Handle silently - sound is non-critical
            e.printStackTrace()
        }
    }

    /**
     * Update paddle state from sensor data.
     */
    private fun updatePaddleFromSensorData(
        sensorData: MotionSensorData,
        previousPaddle: PaddleState,
        deltaTime: Float
    ): PaddleState {
        val accel = sensorData.accelerometer ?: return previousPaddle
        
        // Simple integration (in reality, we'd need proper sensor fusion)
        // Accelerometer gives acceleration in m/s²
        val acceleration = Vector3(accel.x, accel.y, accel.z)
        
        // Update velocity
        val newVelocity = previousPaddle.velocity + acceleration * deltaTime
        
        // Apply damping to prevent drift
        val dampedVelocity = newVelocity * 0.95f
        
        // Update position
        val newPosition = previousPaddle.position + dampedVelocity * deltaTime
        
        // Keep paddle within reasonable bounds (half of cage radius)
        val maxDistance = _uiState.value.ballConfig.cageRadius * 0.5f
        val clampedPosition = if (newPosition.length() > maxDistance) {
            newPosition.normalized() * maxDistance
        } else {
            newPosition
        }
        
        // Update normal from gyroscope if available
        val normal = sensorData.gyroscope?.let {
            // Simplified: use gyroscope to adjust paddle orientation
            // In reality, we'd integrate gyroscope data for proper orientation
            Vector3(0f, 0f, -1f)  // Default facing user
        } ?: previousPaddle.normal
        
        return previousPaddle.copy(
            position = clampedPosition,
            velocity = dampedVelocity,
            normal = normal
        )
    }

    /**
     * Start physics simulation loop.
     */
    private fun startPhysicsSimulation() {
        physicsJob?.cancel()
        
        physicsJob = viewModelScope.launch {
            val physicsTimestep = 1f / 60f  // 60 Hz physics update
            
            while (true) {
                val currentState = _uiState.value
                
                if (!currentState.ballState.isActive) break
                
                // Update physics
                val (newBallState, collisionInfo) = physicsEngine.updateBallState(
                    currentState.ballState,
                    currentState.ballConfig,
                    currentState.paddleState,
                    physicsTimestep
                )
                
                _uiState.update { it.copy(ballState = newBallState) }
                
                // Handle collision vibration
                when (collisionInfo) {
                    is CollisionInfo.CageCollision -> {
                        val intensity = physicsEngine.calculateVibrationIntensity(
                            collisionInfo.impactSpeed
                        )
                        triggerVibration(intensity)
                    }
                    is CollisionInfo.PaddleCollision -> {
                        val intensity = physicsEngine.calculateVibrationIntensity(
                            collisionInfo.impactSpeed
                        )
                        triggerVibration(intensity)
                    }
                    else -> {}
                }
                
                delay((physicsTimestep * 1000).toLong())
            }
        }
    }

    /**
     * Trigger vibration feedback.
     */
    private fun triggerVibration(intensity: Float) {
        val duration = (20 + intensity * 30).toLong()  // 20-50ms
        val amplitude = (128 + intensity * 127).toInt()  // 128-255
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createOneShot(duration, amplitude)
            vibrator?.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(duration)
        }
    }

    /**
     * Check which sensors are available on the device.
     */
    private fun checkSensorAvailability() {
        val (accelerometerAvailable, gyroscopeAvailable, proximityAvailable) = 
            monitorSensorsUseCase.checkSensorAvailability()
        
        _uiState.update {
            it.copy(
                isAccelerometerAvailable = accelerometerAvailable,
                isGyroscopeAvailable = gyroscopeAvailable,
                isProximityAvailable = proximityAvailable
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        monitoringJob?.cancel()
        physicsJob?.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}

/**
 * UI state for the sensor monitor screen.
 * 
 * @property monitorConfig Current monitoring configuration
 * @property sensorData Current sensor readings
 * @property isAccelerometerAvailable Whether accelerometer is available
 * @property isGyroscopeAvailable Whether gyroscope is available
 * @property accelXHistory Time series history for accelerometer X axis (max 120 values)
 * @property accelYHistory Time series history for accelerometer Y axis (max 120 values)
 * @property accelZHistory Time series history for accelerometer Z axis (max 120 values)
 * @property gyroXHistory Time series history for gyroscope X axis (max 120 values)
 * @property gyroYHistory Time series history for gyroscope Y axis (max 120 values)
 * @property gyroZHistory Time series history for gyroscope Z axis (max 120 values)
 * @property ballConfig Configuration for sphere ball simulation
 * @property ballState Current ball state
 * @property ballPlacementInfo Information about ball placement
 * @property paddleState Current paddle/phone state
 */
data class SensorMonitorUiState(
    val monitorConfig: MonitorConfig = MonitorConfig(MonitorConfig.DEFAULT_MONITOR_TIME),
    val sensorData: MotionSensorData = MotionSensorData(null, null, null),
    val isAccelerometerAvailable: Boolean = false,
    val isGyroscopeAvailable: Boolean = false,
    val isProximityAvailable: Boolean = false,
    val accelXHistory: List<Float> = emptyList(),
    val accelYHistory: List<Float> = emptyList(),
    val accelZHistory: List<Float> = emptyList(),
    val gyroXHistory: List<Float> = emptyList(),
    val gyroYHistory: List<Float> = emptyList(),
    val gyroZHistory: List<Float> = emptyList(),
    val ballConfig: SphereBallConfig = SphereBallConfig(),
    val ballState: SphereBallState = SphereBallState(Vector3.ZERO, Vector3.ZERO, false),
    val ballPlacementInfo: SphereBallInfo? = null,
    val paddleState: PaddleState = PaddleState(
        position = Vector3(0f, 1.45f, 0.30f),  // Eye height, 30cm in front
        velocity = Vector3.ZERO,
        normal = Vector3(0f, 0f, -1f),  // Facing user
        radius = 0.10f  // 2x ball radius default
    ),
    // SpaceTiler calibration values (accelerometer zero position)
    val calibrationX: Float = 0f,
    val calibrationY: Float = 0f,
    val calibrationZ: Float = 0f
)

