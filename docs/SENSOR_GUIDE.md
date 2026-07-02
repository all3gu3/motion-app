# Sensor Guide

## Overview

This guide explains how to work with motion sensors in the Motion Music application, including accelerometer and gyroscope data interpretation and usage.

## Supported Sensors

### 1. Accelerometer

**Type**: `Sensor.TYPE_ACCELEROMETER`

**Description**: Measures the acceleration force applied to the device on all three physical axes (x, y, z), including gravity.

**Units**: m/s² (meters per second squared)

**Axes**:
- **X-axis**: Horizontal (left/right)
- **Y-axis**: Vertical (up/down)
- **Z-axis**: Depth (forward/backward)

**Coordinate System**:
```
        Y (up)
        |
        |
        |
        +-------- X (right)
       /
      /
     Z (toward user)
```

**Typical Values**:
- Device flat on table: `x=0, y=0, z=9.81` (gravity)
- Device upright: `x=0, y=9.81, z=0`
- Device on left side: `x=9.81, y=0, z=0`

**Use Cases**:
- Detect device orientation
- Measure tilt angles
- Detect shaking or sudden movements
- Calculate device position changes

### 2. Gyroscope

**Type**: `Sensor.TYPE_GYROSCOPE`

**Description**: Measures the rate of rotation around each of the three physical axes.

**Units**: rad/s (radians per second)

**Axes**:
- **X-axis**: Rotation around horizontal axis (pitch)
- **Y-axis**: Rotation around vertical axis (yaw)
- **Z-axis**: Rotation around depth axis (roll)

**Coordinate System**: Same as accelerometer

**Typical Values**:
- Device stationary: `x=0, y=0, z=0`
- Rotating clockwise (viewed from above): `z > 0`
- Rotating counter-clockwise: `z < 0`
- Tilting forward: `x > 0`
- Tilting backward: `x < 0`
- Rotating left: `y > 0`
- Rotating right: `y < 0`

**Use Cases**:
- Detect rotation speed
- Measure angular velocity
- Calculate orientation changes
- Detect spinning or turning

## Data Models

### AccelerometerData

```kotlin
data class AccelerometerData(
    val x: Float,        // Acceleration along x-axis (m/s²)
    val y: Float,        // Acceleration along y-axis (m/s²)
    val z: Float,        // Acceleration along z-axis (m/s²)
    val timestamp: Long  // Time of measurement (milliseconds)
)
```

### GyroscopeData

```kotlin
data class GyroscopeData(
    val x: Float,        // Rotation rate around x-axis (rad/s)
    val y: Float,        // Rotation rate around y-axis (rad/s)
    val z: Float,        // Rotation rate around z-axis (rad/s)
    val timestamp: Long  // Time of measurement (milliseconds)
)
```

## Sensor Availability

### Checking Availability

```kotlin
val repository: SensorRepository = // ...

if (repository.isAccelerometerAvailable()) {
    println("Accelerometer is available")
}

if (repository.isGyroscopeAvailable()) {
    println("Gyroscope is available")
}
```

### Device Compatibility

- **Accelerometer**: Available on most Android devices
- **Gyroscope**: May not be available on older or budget devices

**Handling Unavailable Sensors**:
```kotlin
val sensorData = uiState.sensorData

sensorData.accelerometer?.let { accel ->
    // Use accelerometer data
} ?: run {
    // Show "Sensor unavailable" message
}
```

## Monitoring Frequency

### Configuration

The `monitorTime` variable controls sensor sampling frequency:

```kotlin
val config = MonitorConfig(monitorTime = 0.5f)  // 500ms interval
```

**Range**: 0.1s to 1.0s
- **0.1s**: 10 Hz (10 samples per second) - High frequency
- **0.5s**: 2 Hz (2 samples per second) - Medium frequency
- **1.0s**: 1 Hz (1 sample per second) - Low frequency

### Choosing Frequency

**High Frequency (0.1s - 0.3s)**:
- Pros: Captures rapid movements, more responsive
- Cons: Higher battery consumption, more data processing
- Use for: Quick gestures, precise control

**Medium Frequency (0.3s - 0.7s)**:
- Pros: Balanced responsiveness and efficiency
- Cons: May miss very quick movements
- Use for: General motion tracking, music generation

**Low Frequency (0.7s - 1.0s)**:
- Pros: Lower battery consumption, less data
- Cons: Less responsive, may feel laggy
- Use for: Slow movements, ambient control

## Data Interpretation

### Accelerometer Patterns

**Stationary Device**:
```
x ≈ 0, y ≈ 0, z ≈ 9.81
```

**Shaking**:
```
Large variations in all axes
|x| > threshold || |y| > threshold || |z| > threshold
```

**Tilt Detection**:
```kotlin
val tiltX = atan2(accel.y, accel.z) * 180 / PI  // Degrees
val tiltY = atan2(accel.x, accel.z) * 180 / PI
```

**Movement Magnitude**:
```kotlin
val magnitude = sqrt(accel.x² + accel.y² + accel.z²)
val movementIntensity = abs(magnitude - 9.81)  // Subtract gravity
```

### Gyroscope Patterns

**Stationary Device**:
```
x ≈ 0, y ≈ 0, z ≈ 0
```

**Spinning**:
```
|z| > threshold  // Spinning around vertical axis
```

**Tilting**:
```
|x| > threshold  // Tilting forward/backward
|y| > threshold  // Tilting left/right
```

**Rotation Speed**:
```kotlin
val rotationSpeed = sqrt(gyro.x² + gyro.y² + gyro.z²)  // rad/s
```

## Common Use Cases

### 1. Detect Shake Gesture

```kotlin
fun isShaking(accel: AccelerometerData): Boolean {
    val magnitude = sqrt(accel.x.pow(2) + accel.y.pow(2) + accel.z.pow(2))
    val netAcceleration = abs(magnitude - 9.81f)
    return netAcceleration > 15.0f  // Threshold for shake
}
```

### 2. Detect Device Orientation

```kotlin
enum class Orientation {
    FACE_UP, FACE_DOWN, PORTRAIT, LANDSCAPE_LEFT, LANDSCAPE_RIGHT
}

fun getOrientation(accel: AccelerometerData): Orientation {
    return when {
        accel.z > 8.0f -> Orientation.FACE_UP
        accel.z < -8.0f -> Orientation.FACE_DOWN
        accel.y > 8.0f -> Orientation.PORTRAIT
        accel.x > 8.0f -> Orientation.LANDSCAPE_RIGHT
        accel.x < -8.0f -> Orientation.LANDSCAPE_LEFT
        else -> Orientation.FACE_UP
    }
}
```

### 3. Calculate Tilt Angles

```kotlin
data class TiltAngles(
    val pitch: Float,  // Forward/backward tilt
    val roll: Float    // Left/right tilt
)

fun calculateTilt(accel: AccelerometerData): TiltAngles {
    val pitch = atan2(accel.y, sqrt(accel.x.pow(2) + accel.z.pow(2))) * 180 / PI.toFloat()
    val roll = atan2(accel.x, sqrt(accel.y.pow(2) + accel.z.pow(2))) * 180 / PI.toFloat()
    return TiltAngles(pitch, roll)
}
```

### 4. Detect Rotation Direction

```kotlin
enum class RotationDirection {
    CLOCKWISE, COUNTER_CLOCKWISE, NONE
}

fun getRotationDirection(gyro: GyroscopeData): RotationDirection {
    val threshold = 0.5f  // rad/s
    return when {
        gyro.z > threshold -> RotationDirection.CLOCKWISE
        gyro.z < -threshold -> RotationDirection.COUNTER_CLOCKWISE
        else -> RotationDirection.NONE
    }
}
```

### 5. Calculate Movement Intensity

```kotlin
fun calculateIntensity(
    accel: AccelerometerData,
    gyro: GyroscopeData
): Float {
    // Linear movement intensity
    val accelMagnitude = sqrt(accel.x.pow(2) + accel.y.pow(2) + accel.z.pow(2))
    val linearIntensity = abs(accelMagnitude - 9.81f)
    
    // Rotational movement intensity
    val gyroMagnitude = sqrt(gyro.x.pow(2) + gyro.y.pow(2) + gyro.z.pow(2))
    
    // Combined intensity (0.0 to 1.0 scale)
    return (linearIntensity * 0.05f + gyroMagnitude * 0.5f).coerceIn(0f, 1f)
}
```

## Filtering and Smoothing

### Low-Pass Filter

Reduces noise and smooths sensor data:

```kotlin
class LowPassFilter(private val alpha: Float = 0.8f) {
    private var filteredValue = floatArrayOf(0f, 0f, 0f)
    
    fun filter(input: FloatArray): FloatArray {
        filteredValue[0] = alpha * filteredValue[0] + (1 - alpha) * input[0]
        filteredValue[1] = alpha * filteredValue[1] + (1 - alpha) * input[1]
        filteredValue[2] = alpha * filteredValue[2] + (1 - alpha) * input[2]
        return filteredValue
    }
}
```

Usage:
```kotlin
val filter = LowPassFilter(alpha = 0.8f)
val smoothedData = filter.filter(floatArrayOf(accel.x, accel.y, accel.z))
```

### High-Pass Filter

Removes gravity and isolates user-induced acceleration:

```kotlin
class HighPassFilter(private val alpha: Float = 0.8f) {
    private var gravity = floatArrayOf(0f, 0f, 0f)
    
    fun filter(input: FloatArray): FloatArray {
        gravity[0] = alpha * gravity[0] + (1 - alpha) * input[0]
        gravity[1] = alpha * gravity[1] + (1 - alpha) * input[1]
        gravity[2] = alpha * gravity[2] + (1 - alpha) * input[2]
        
        return floatArrayOf(
            input[0] - gravity[0],
            input[1] - gravity[1],
            input[2] - gravity[2]
        )
    }
}
```

## Best Practices

### 1. Battery Efficiency

- Use appropriate sensor delay (SENSOR_DELAY_GAME is good balance)
- Unregister listeners when not needed
- Use lower monitoring frequency when possible
- Stop monitoring when app is in background

### 2. Accuracy

- Calibrate sensors if needed
- Use filtering to reduce noise
- Account for device orientation
- Test on multiple devices

### 3. User Experience

- Provide visual feedback for sensor input
- Show sensor availability status
- Allow users to adjust sensitivity
- Handle sensor unavailability gracefully

### 4. Testing

- Test on physical devices (emulators have limited sensor support)
- Test different device orientations
- Test various movement patterns
- Test with different monitoring frequencies

## Troubleshooting

### Problem: Sensors Not Responding

**Solutions**:
1. Verify sensor availability
2. Check permissions in AndroidManifest.xml
3. Test on physical device
4. Verify sensor listeners are registered
5. Check monitoring frequency is not too low

### Problem: Noisy Data

**Solutions**:
1. Apply low-pass filter
2. Increase alpha value in filter
3. Use lower sensor delay
4. Average multiple readings

### Problem: High Battery Drain

**Solutions**:
1. Reduce monitoring frequency
2. Use SENSOR_DELAY_GAME instead of SENSOR_DELAY_FASTEST
3. Unregister listeners when not needed
4. Implement battery-saving mode

### Problem: Delayed Response

**Solutions**:
1. Increase monitoring frequency
2. Use SENSOR_DELAY_GAME or SENSOR_DELAY_UI
3. Optimize data processing
4. Use conflate() on Flow to drop old values

## Future Enhancements

### Additional Sensors

1. **Magnetometer**: Compass heading, magnetic field
2. **Pressure**: Altitude, weather
3. **Proximity**: Detect nearby objects
4. **Light**: Ambient light level

### Advanced Features

1. **Gesture Recognition**: Detect complex movement patterns
2. **Sensor Fusion**: Combine multiple sensors for better accuracy
3. **Calibration**: User-adjustable sensor calibration
4. **Data Recording**: Save sensor data for analysis
5. **Visualization**: Real-time graphs and charts

## References

- [Android Sensor Overview](https://developer.android.com/guide/topics/sensors/sensors_overview)
- [Motion Sensors](https://developer.android.com/guide/topics/sensors/sensors_motion)
- [Sensor Coordinate System](https://developer.android.com/guide/topics/sensors/sensors_overview#sensors-coords)
- [Best Practices](https://developer.android.com/guide/topics/sensors/sensors_overview#sensors-practices)

