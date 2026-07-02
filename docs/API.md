# API Documentation

## Domain Models

### AccelerometerData

Represents accelerometer sensor readings.

```kotlin
data class AccelerometerData(
    val x: Float,        // Acceleration along x-axis (m/s²)
    val y: Float,        // Acceleration along y-axis (m/s²)
    val z: Float,        // Acceleration along z-axis (m/s²)
    val timestamp: Long  // Time of measurement (milliseconds)
)
```

**Usage:**
```kotlin
val accel = AccelerometerData(x = 0.5f, y = -2.3f, z = 9.8f)
println("X acceleration: ${accel.x} m/s²")
```

### GyroscopeData

Represents gyroscope sensor readings.

```kotlin
data class GyroscopeData(
    val x: Float,        // Rotation rate around x-axis (rad/s)
    val y: Float,        // Rotation rate around y-axis (rad/s)
    val z: Float,        // Rotation rate around z-axis (rad/s)
    val timestamp: Long  // Time of measurement (milliseconds)
)
```

**Usage:**
```kotlin
val gyro = GyroscopeData(x = 0.1f, y = -0.05f, z = 0.2f)
println("Z rotation: ${gyro.z} rad/s")
```

### MotionSensorData

Aggregates both accelerometer and gyroscope data.

```kotlin
data class MotionSensorData(
    val accelerometer: AccelerometerData?,  // null if unavailable
    val gyroscope: GyroscopeData?           // null if unavailable
)
```

**Usage:**
```kotlin
val sensorData = MotionSensorData(
    accelerometer = AccelerometerData(0.5f, -2.3f, 9.8f),
    gyroscope = GyroscopeData(0.1f, -0.05f, 0.2f)
)

sensorData.accelerometer?.let { accel ->
    println("Accelerometer available: ${accel.x}, ${accel.y}, ${accel.z}")
}
```

### MonitorConfig

Configuration for sensor monitoring frequency.

```kotlin
data class MonitorConfig(
    val monitorTime: Float  // Interval in seconds (0.1 to 1.0)
) {
    companion object {
        const val MIN_MONITOR_TIME = 0.1f
        const val MAX_MONITOR_TIME = 1.0f
        const val DEFAULT_MONITOR_TIME = 0.5f
    }
    
    fun toMilliseconds(): Long
}
```

**Usage:**
```kotlin
// Create config with validation
val config = MonitorConfig(0.5f)  // 500ms interval
val intervalMs = config.toMilliseconds()  // 500L

// Invalid values throw exception
try {
    val invalid = MonitorConfig(2.0f)  // Throws IllegalArgumentException
} catch (e: IllegalArgumentException) {
    println("Invalid monitor time")
}
```

## Repository Interface

### SensorRepository

Interface for accessing sensor data.

```kotlin
interface SensorRepository {
    fun observeSensorData(): Flow<MotionSensorData>
    fun startMonitoring(intervalMillis: Long)
    fun stopMonitoring()
    fun isAccelerometerAvailable(): Boolean
    fun isGyroscopeAvailable(): Boolean
}
```

#### Methods

**observeSensorData()**

Returns a Flow that emits sensor data updates.

```kotlin
fun observeSensorData(): Flow<MotionSensorData>
```

**Usage:**
```kotlin
repository.observeSensorData().collect { sensorData ->
    println("Accelerometer: ${sensorData.accelerometer}")
    println("Gyroscope: ${sensorData.gyroscope}")
}
```

**startMonitoring(intervalMillis: Long)**

Starts sensor monitoring with specified interval.

```kotlin
fun startMonitoring(intervalMillis: Long)
```

**Parameters:**
- `intervalMillis`: Time between readings in milliseconds

**Usage:**
```kotlin
repository.startMonitoring(500L)  // Monitor every 500ms
```

**stopMonitoring()**

Stops sensor monitoring and releases resources.

```kotlin
fun stopMonitoring()
```

**Usage:**
```kotlin
repository.stopMonitoring()
```

**isAccelerometerAvailable()**

Checks if accelerometer sensor is available.

```kotlin
fun isAccelerometerAvailable(): Boolean
```

**Returns:** `true` if available, `false` otherwise

**Usage:**
```kotlin
if (repository.isAccelerometerAvailable()) {
    println("Accelerometer is available")
}
```

**isGyroscopeAvailable()**

Checks if gyroscope sensor is available.

```kotlin
fun isGyroscopeAvailable(): Boolean
```

**Returns:** `true` if available, `false` otherwise

**Usage:**
```kotlin
if (repository.isGyroscopeAvailable()) {
    println("Gyroscope is available")
}
```

## Use Cases

### MonitorSensorsUseCase

Use case for monitoring sensors at controlled intervals.

```kotlin
class MonitorSensorsUseCase(
    private val sensorRepository: SensorRepository
) {
    operator fun invoke(intervalMillis: Long): Flow<MotionSensorData>
    fun checkSensorAvailability(): Pair<Boolean, Boolean>
}
```

#### Methods

**invoke(intervalMillis: Long)**

Executes the use case to monitor sensors.

```kotlin
operator fun invoke(intervalMillis: Long): Flow<MotionSensorData>
```

**Parameters:**
- `intervalMillis`: Time between emissions in milliseconds

**Returns:** Flow of `MotionSensorData` emitted at specified interval

**Usage:**
```kotlin
val useCase = MonitorSensorsUseCase(repository)

useCase(500L).collect { sensorData ->
    // Receives data every 500ms
    println("Sensor update: $sensorData")
}
```

**checkSensorAvailability()**

Checks which sensors are available.

```kotlin
fun checkSensorAvailability(): Pair<Boolean, Boolean>
```

**Returns:** Pair of (accelerometer available, gyroscope available)

**Usage:**
```kotlin
val (accelAvailable, gyroAvailable) = useCase.checkSensorAvailability()
println("Accelerometer: $accelAvailable, Gyroscope: $gyroAvailable")
```

## ViewModel

### SensorMonitorViewModel

ViewModel for managing sensor monitoring state.

```kotlin
class SensorMonitorViewModel(
    private val monitorSensorsUseCase: MonitorSensorsUseCase
) : ViewModel() {
    val uiState: StateFlow<SensorMonitorUiState>
    fun updateMonitorTime(monitorTime: Float)
}
```

#### Properties

**uiState**

StateFlow of current UI state.

```kotlin
val uiState: StateFlow<SensorMonitorUiState>
```

**Usage:**
```kotlin
val uiState by viewModel.uiState.collectAsState()
println("Current monitor time: ${uiState.monitorConfig.monitorTime}")
```

#### Methods

**updateMonitorTime(monitorTime: Float)**

Updates the monitoring frequency.

```kotlin
fun updateMonitorTime(monitorTime: Float)
```

**Parameters:**
- `monitorTime`: New interval in seconds (0.1 to 1.0)

**Usage:**
```kotlin
viewModel.updateMonitorTime(0.3f)  // Update to 300ms
```

### SensorMonitorUiState

UI state data class.

```kotlin
data class SensorMonitorUiState(
    val monitorConfig: MonitorConfig,
    val sensorData: MotionSensorData,
    val isAccelerometerAvailable: Boolean,
    val isGyroscopeAvailable: Boolean
)
```

**Properties:**
- `monitorConfig`: Current monitoring configuration
- `sensorData`: Latest sensor readings
- `isAccelerometerAvailable`: Whether accelerometer is available
- `isGyroscopeAvailable`: Whether gyroscope is available

## UI Components

### Knob

Interactive rotary control for value adjustment.

```kotlin
@Composable
fun Knob(
    value: Float,
    onValueChange: (Float) -> Unit,
    minValue: Float,
    maxValue: Float,
    knobSize: Dp = 200.dp,
    modifier: Modifier = Modifier
)
```

**Parameters:**
- `value`: Current value (between minValue and maxValue)
- `onValueChange`: Callback when value changes
- `minValue`: Minimum allowed value
- `maxValue`: Maximum allowed value
- `knobSize`: Size of the knob
- `modifier`: Compose modifier

**Usage:**
```kotlin
Knob(
    value = 0.5f,
    onValueChange = { newValue -> 
        viewModel.updateMonitorTime(newValue)
    },
    minValue = 0.1f,
    maxValue = 1.0f,
    knobSize = 220.dp
)
```

### CustomSlider

Linear slider control with label and value display. Features a 3D grey scale design with shadow and gradient effects.

```kotlin
@Composable
fun CustomSlider(
    value: Float,
    minValue: Float,
    maxValue: Float,
    step: Float,
    onValueChange: (Float) -> Unit,
    label: String,
    unit: String,
    modifier: Modifier = Modifier
)
```

**Parameters:**
- `value`: Current value (between minValue and maxValue)
- `minValue`: Minimum allowed value
- `maxValue`: Maximum allowed value
- `step`: Value increment step
- `onValueChange`: Callback when value changes
- `label`: Label text displayed above the slider
- `unit`: Unit string (e.g., "m", "kg", "s")
- `modifier`: Compose modifier

**Visual Design:**
- **Colors**: Grey scale (Dark1-Dark4) matching text colors
- **3D Effects**: 2dp shadow elevation, rounded corners (12.dp)
- **Background**: Subtle vertical gradient (Starshine → darker)
- **Thumb**: Dark1 (#404258) - Darkest grey
- **Active Track**: Dark2 (#474E68) - Dark grey
- **Inactive Track**: Dark4 (#6B728E) @ 40% opacity

**Usage:**
```kotlin
CustomSlider(
    value = 0.25f,
    minValue = 0.0f,
    maxValue = 0.5f,
    step = 0.05f,
    onValueChange = { viewModel.updateMonitorTime(it) },
    label = "Monitor Time",
    unit = "s",
    modifier = Modifier.fillMaxWidth()
)
```

### AccelerometerDisplay

Displays accelerometer data in a card.

```kotlin
@Composable
fun AccelerometerDisplay(
    data: AccelerometerData?,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
)
```

**Parameters:**
- `data`: Accelerometer data to display (null if no data)
- `isAvailable`: Whether sensor is available
- `modifier`: Compose modifier

**Usage:**
```kotlin
AccelerometerDisplay(
    data = uiState.sensorData.accelerometer,
    isAvailable = uiState.isAccelerometerAvailable
)
```

### GyroscopeDisplay

Displays gyroscope data in a card.

```kotlin
@Composable
fun GyroscopeDisplay(
    data: GyroscopeData?,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
)
```

**Parameters:**
- `data`: Gyroscope data to display (null if no data)
- `isAvailable`: Whether sensor is available
- `modifier`: Compose modifier

**Usage:**
```kotlin
GyroscopeDisplay(
    data = uiState.sensorData.gyroscope,
    isAvailable = uiState.isGyroscopeAvailable
)
```

### PhoneOrientationDisplay

Displays phone orientation relative to the floor with inclination percentages and a visual icon.

```kotlin
@Composable
fun PhoneOrientationDisplay(
    data: AccelerometerData?,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
)
```

**Parameters:**
- `data`: Accelerometer data used to determine orientation (null if no data)
- `isAvailable`: Whether the accelerometer sensor is available
- `modifier`: Compose modifier

**Features:**
- **Orientation Detection**: Automatically detects three positions:
  - **Flat**: Phone laying horizontally on a surface (thin horizontal rectangle icon)
  - **Vertical**: Phone standing upright in portrait orientation (tall vertical rectangle icon)
  - **Horizontal**: Phone standing upright in landscape orientation (wide horizontal rectangle icon)
  
- **Inclination Percentages**: Shows tilt percentage (0-100%) for each axis:
  - **X Axis**: Horizontal left/right tilt
  - **Y Axis**: Vertical up/down tilt
  - **Z Axis**: Depth forward/backward tilt

- **Visual Icon**: Canvas-based rectangle that changes dimensions based on detected orientation

**Algorithm:**
The dominant orientation is determined by finding which axis has the strongest acceleration (closest to gravity ~9.8 m/s²):
- **Z strongest** → Flat position
- **Y strongest** → Vertical position
- **X strongest** → Horizontal position

Inclination percentages are calculated as: `(|acceleration| / 10) × 100%`

**Usage:**
```kotlin
PhoneOrientationDisplay(
    data = uiState.sensorData.accelerometer,
    isAvailable = uiState.isAccelerometerAvailable,
    modifier = Modifier.fillMaxWidth()
)
```

**Visual Design:**
- **Layout**: Two-column layout (Inclination data | Orientation icon)
- **Icon Container**: 3D inset glass aesthetic (matches TimeTiler/SpaceTiler)
  - Outer frame: Dark1 (#404258) with diagonal gradient border
  - Inner screen: Aqua1 (#E8FFE8) background
  - Phone rectangle: Aqua2 (#A6FFF2) fill with Dark1 border
- **Icon Size**: 120dp square (116dp canvas after 2dp padding)
- **Card Style**: Metal plaque base with glass overlay (matches other sensor cards)
- **Updates**: Real-time at monitor frequency

## Constants

### Monitor Time Constraints

```kotlin
MonitorConfig.MIN_MONITOR_TIME = 0.1f  // 100ms
MonitorConfig.MAX_MONITOR_TIME = 1.0f  // 1000ms
MonitorConfig.DEFAULT_MONITOR_TIME = 0.5f  // 500ms
```

### Sensor Types

```kotlin
Sensor.TYPE_ACCELEROMETER  // Linear acceleration sensor
Sensor.TYPE_GYROSCOPE      // Angular velocity sensor
```

## Error Handling

### Validation Errors

**MonitorConfig** throws `IllegalArgumentException` if monitor time is out of range:

```kotlin
try {
    val config = MonitorConfig(2.0f)  // Out of range
} catch (e: IllegalArgumentException) {
    // Handle invalid monitor time
}
```

### Null Safety

Sensor data may be null if sensor is unavailable:

```kotlin
val sensorData = uiState.sensorData

sensorData.accelerometer?.let { accel ->
    // Accelerometer is available
} ?: run {
    // Accelerometer is not available
}
```

## Flow Operators

### Common Patterns

**Collecting sensor data:**
```kotlin
viewModelScope.launch {
    monitorSensorsUseCase(500L).collect { sensorData ->
        _uiState.update { it.copy(sensorData = sensorData) }
    }
}
```

**Filtering by threshold:**
```kotlin
repository.observeSensorData()
    .filter { it.accelerometer?.x?.absoluteValue ?: 0f > 1.0f }
    .collect { /* Handle significant movement */ }
```

**Transforming data:**
```kotlin
repository.observeSensorData()
    .map { it.accelerometer?.x ?: 0f }
    .collect { xValue -> /* Use x-axis value */ }
```

