# TimeTiler Component Guide

## Overview

**TimeTiler** is a visual component that displays time-series data as a grid of tiles, showing the evolution of sensor values over time. Each column represents a time point, with the newest data on the left and oldest on the right.

## Visual Design

```
┌────────────────────────────────────┐
│  TimeTiler Visualization           │
├────────────────────────────────────┤
│ ▓▓▓▓▓▓▓▓░░░░░░░░░░░░░░░░░░░░░░░░░░│ ← Top of range
│ ▓▓▓▓▓▓▓▓░░░░░░░░░░░░░░░░░░░░░░░░░░│
│ ▓▓▓▓▓▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░│
│ ▓▓▓▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░│
│ ▓▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░│ ← Bottom of range
└────────────────────────────────────┘
  ↑                                ↑
  Newest                        Oldest
  (Time flows →)
```

- **Black tiles (▓)**: Represent the value magnitude
- **White tiles (░)**: Empty space above the value
- **30 columns**: Shows last 30 data points
- **Height**: Determined by value range

## How It Works

### Data Flow

```
New Value → Add to Front → Shift All Right → Drop Last (if > 30)
```

1. **New data arrives**: Latest sensor reading
2. **Add to front**: Inserted at column 0 (leftmost)
3. **Shift right**: All existing values move one column right
4. **Queue limit**: When 30 values exist, oldest is dropped

### Visual Representation

For each value:
1. **Normalize**: Convert to 0-1 range based on min/max
2. **Calculate height**: Determine how many tiles to fill
3. **Fill from bottom**: Draw filled tiles up to the value
4. **Empty above**: Draw empty tiles above the value

## Component API

### TimeTiler

```kotlin
@Composable
fun TimeTiler(
    values: List<Float>,      // Queue of values (max 30)
    bottomValue: Float,        // Minimum value of range
    topValue: Float,           // Maximum value of range
    modifier: Modifier = Modifier
)
```

**Parameters:**
- `values`: List of Float values to display (newest first)
- `bottomValue`: Minimum value of the data range
- `topValue`: Maximum value of the data range
- `modifier`: Compose modifier

**Example:**
```kotlin
TimeTiler(
    values = listOf(5.2f, 4.8f, 6.1f, 5.5f),
    bottomValue = 0f,
    topValue = 10f,
    modifier = Modifier.fillMaxWidth()
)
```

### TimeTilerQueue (Helper Class)

```kotlin
class TimeTilerQueue(maxSize: Int = 30) {
    fun addValue(value: Float)
    fun getValues(): List<Float>
    fun clear()
    fun size(): Int
}
```

**Usage:**
```kotlin
val queue = TimeTilerQueue(maxSize = 30)

// Add new values
queue.addValue(5.2f)
queue.addValue(4.8f)

// Get values for display
val values = queue.getValues()

// Use in TimeTiler
TimeTiler(
    values = values,
    bottomValue = 0f,
    topValue = 10f
)
```

## Configuration

### Dimensions

The component automatically calculates dimensions:

```kotlin
val maxTimePoints = 30  // Fixed: 30 columns
val valueRange = topValue - bottomValue
val heightLevels = (valueRange / 15f).roundToInt().coerceAtLeast(10)
```

**Height Calculation:**
- Range divided by 15 gives number of height levels
- Minimum 10 levels for readability
- Each level represents a segment of the value range

### Examples

| Range | Value Range | Height Levels | Tile Height |
|-------|-------------|---------------|-------------|
| 0-10  | 10          | 10 levels     | ~4dp each   |
| -10-20| 30          | 10 levels     | ~4dp each   |
| 0-100 | 100         | 10 levels     | ~4dp each   |

## Integration

### In ViewModels

Track history for each sensor axis:

```kotlin
data class UiState(
    val accelXHistory: List<Float> = emptyList(),
    val accelYHistory: List<Float> = emptyList(),
    val accelZHistory: List<Float> = emptyList()
)

// Update on new data
fun onSensorData(data: SensorData) {
    _uiState.update { state ->
        state.copy(
            accelXHistory = listOf(data.x) + state.accelXHistory.take(29)
        )
    }
}
```

### In UI Components

Display alongside sensor values:

```kotlin
@Composable
fun SensorDisplay(
    currentValue: Float,
    history: List<Float>
) {
    Column {
        // Current value
        Text("X: $currentValue m/s²")
        
        // Time series visualization
        TimeTiler(
            values = history,
            bottomValue = 0f,
            topValue = 10f,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

## Sensor Ranges

### Accelerometer

Range: **0 to 10 m/s²**

```kotlin
TimeTiler(
    values = accelXHistory,
    bottomValue = 0f,
    topValue = 10f
)
```

**Why this range:**
- Covers typical device movements
- Includes gravity (~9.81 m/s²)
- Room for sudden movements

### Gyroscope

Range: **-10 to 20 rad/s**

```kotlin
TimeTiler(
    values = gyroXHistory,
    bottomValue = -10f,
    topValue = 20f
)
```

**Why this range:**
- Covers both directions (negative/positive)
- Typical rotation speeds
- Room for fast rotations

## Styling

### Colors

Colors are theme-aware:

```kotlin
val backgroundColor = MaterialTheme.colorScheme.surface
val tileOnColor = MaterialTheme.colorScheme.onSurface       // Black tiles
val tileOffColor = MaterialTheme.colorScheme.surfaceVariant // White tiles
val gridColor = MaterialTheme.colorScheme.outline           // Grid lines
```

### Dark/Light Theme Support

- **Light Theme**: Black filled tiles, light empty tiles
- **Dark Theme**: Light filled tiles, dark empty tiles
- Automatically adapts to system theme

## Performance

### Optimizations

1. **Fixed Canvas Size**: No dynamic sizing during updates
2. **Efficient Drawing**: Only draws visible tiles
3. **Immutable Lists**: No list mutations during rendering
4. **Minimal Recomposition**: Only recomposes when values change

### Memory Usage

- **Per Axis**: 30 Float values = 120 bytes
- **Total (6 axes)**: ~720 bytes
- Negligible impact on app performance

## Examples

### Basic Usage

```kotlin
// In ViewModel
private val xHistory = mutableListOf<Float>()

fun onNewData(value: Float) {
    xHistory.add(0, value)
    if (xHistory.size > 30) {
        xHistory.removeAt(30)
    }
}

// In Composable
TimeTiler(
    values = xHistory,
    bottomValue = 0f,
    topValue = 10f
)
```

### With State

```kotlin
@Composable
fun SensorMonitor(viewModel: SensorViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    
    TimeTiler(
        values = uiState.sensorHistory,
        bottomValue = 0f,
        topValue = 10f,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    )
}
```

### Multiple Axes

```kotlin
Column {
    Text("X Axis")
    TimeTiler(values = xHistory, bottomValue = 0f, topValue = 10f)
    
    Spacer(height = 8.dp)
    
    Text("Y Axis")
    TimeTiler(values = yHistory, bottomValue = 0f, topValue = 10f)
    
    Spacer(height = 8.dp)
    
    Text("Z Axis")
    TimeTiler(values = zHistory, bottomValue = 0f, topValue = 10f)
}
```

## Interpreting Visualizations

### Patterns

**Steady Line:**
```
▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓
```
- Sensor value is constant
- Device is stationary or steady movement

**Increasing Values:**
```
      ▓▓▓▓▓▓▓
    ▓▓▓▓▓▓▓▓
  ▓▓▓▓▓▓▓▓
▓▓▓▓▓▓▓▓
```
- Value is rising over time
- Device is accelerating or rotating faster

**Oscillating:**
```
▓▓  ▓▓  ▓▓  ▓▓  ▓▓  ▓▓
  ▓▓  ▓▓  ▓▓  ▓▓  ▓▓  ▓▓
```
- Value alternates high/low
- Rhythmic movement or vibration

**Spike:**
```
        ▓
      ▓▓▓▓▓
▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓
```
- Sudden change then return to baseline
- Quick movement or impact

## Troubleshooting

### Issue: Tiles Not Updating

**Check:**
1. Is new data being added to the history list?
2. Is the state being updated in the ViewModel?
3. Is the composable recomposing?

**Solution:**
```kotlin
// Ensure immutable updates
_uiState.update { 
    it.copy(history = listOf(newValue) + it.history.take(29))
}
```

### Issue: Values Out of Range

**Check:**
1. Are bottomValue and topValue correct?
2. Are sensor values normalized?

**Solution:**
```kotlin
// Clamp values to range
val clampedValue = value.coerceIn(bottomValue, topValue)
```

### Issue: Grid Too Small/Large

**Adjust height calculation:**
```kotlin
// In TimeTiler.kt
val heightLevels = (valueRange / YOUR_DIVISOR).roundToInt()
```

## Future Enhancements

Possible improvements:

1. **Customizable Colors**: Allow custom tile colors
2. **Variable Queue Size**: Configurable max time points
3. **Time Labels**: Show time markers below grid
4. **Value Markers**: Show min/max/current lines
5. **Animations**: Smooth transitions between values
6. **Touch Interaction**: Tap to see exact values
7. **Zoom**: Pinch to zoom time scale

## Resources

- **Component File**: `presentation/ui/components/TimeTiler.kt`
- **Integration Example**: `presentation/ui/components/SensorDataDisplay.kt`
- **ViewModel Usage**: `presentation/viewmodel/SensorMonitorViewModel.kt`

---

The TimeTiler provides an intuitive way to visualize sensor data changes over time, making it easy to spot patterns and understand device movement! 📊

