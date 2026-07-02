# TimeTiler Feature Update

## Summary

Added **TimeTiler** component - a time-series visualization that shows sensor data evolution over time as a grid of tiles, with real-time updates for all 6 sensor axes (Accelerometer X/Y/Z and Gyroscope X/Y/Z).

## What Was Added

### 1. ✅ TimeTiler Component

**New File**: `presentation/ui/components/TimeTiler.kt`

A visual component that displays up to 30 time points of data:
- **30 columns**: Each column represents a time point (newest left, oldest right)
- **Variable height**: Based on value range (auto-calculated)
- **Filled tiles**: Black tiles show value magnitude from bottom
- **Empty tiles**: White tiles show empty space above value
- **Grid lines**: Subtle grid for readability
- **Theme-aware**: Adapts to light/dark themes

**Features:**
- Queue-based data structure (FIFO)
- Automatic oldest value removal when limit reached
- Smooth visualization of value changes over time
- Efficient Canvas-based rendering

### 2. ✅ Smaller Knob

**Changed**: Knob size from `220.dp` to `180.dp`

Makes more room for the sensor visualizations below.

### 3. ✅ Time Series Tracking in ViewModel

**Updated**: `SensorMonitorViewModel.kt`

Added history tracking for all 6 axes:
```kotlin
accelXHistory: List<Float>  // Accelerometer X history
accelYHistory: List<Float>  // Accelerometer Y history
accelZHistory: List<Float>  // Accelerometer Z history
gyroXHistory: List<Float>   // Gyroscope X history
gyroYHistory: List<Float>   // Gyroscope Y history
gyroZHistory: List<Float>   // Gyroscope Z history
```

Each history maintains up to 30 values:
- New values added at front
- Oldest values dropped when > 30
- Updates immutably for proper state management

### 4. ✅ Enhanced Sensor Displays

**Updated**: `SensorDataDisplay.kt`

Both `AccelerometerDisplay` and `GyroscopeDisplay` now show:
1. **Current Value**: Numeric display (existing)
2. **TimeTiler Visualization**: Time series graph (new)

Each axis (X, Y, Z) has its own TimeTiler showing value history.

## Visual Result

### Before
```
┌──────────────────────────────┐
│ Accelerometer                │
│ X: 0.1234 m/s²              │
│ Y: -2.3456 m/s²             │
│ Z: 9.8100 m/s²              │
└──────────────────────────────┘
```

### After
```
┌──────────────────────────────┐
│ Accelerometer                │
│ X: 0.1234 m/s²              │
│ [Time Series Visualization]  │ ← NEW!
│                              │
│ Y: -2.3456 m/s²             │
│ [Time Series Visualization]  │ ← NEW!
│                              │
│ Z: 9.8100 m/s²              │
│ [Time Series Visualization]  │ ← NEW!
└──────────────────────────────┘
```

## Sensor Ranges

### Accelerometer
**Range**: 0 to 10 m/s²

Covers:
- Gravity (~9.81 m/s²)
- Typical device tilts
- Moderate shaking

```kotlin
TimeTiler(
    values = accelXHistory,
    bottomValue = 0f,
    topValue = 10f
)
```

### Gyroscope
**Range**: -10 to 20 rad/s

Covers:
- Clockwise rotation (positive)
- Counter-clockwise rotation (negative)
- Typical rotation speeds
- Fast spins

```kotlin
TimeTiler(
    values = gyroXHistory,
    bottomValue = -10f,
    topValue = 20f
)
```

## Files Changed

### New Files
1. ✅ `app/src/main/java/.../presentation/ui/components/TimeTiler.kt`
2. ✅ `docs/TIMETILER_GUIDE.md`
3. ✅ `TIMETILER_UPDATE.md` (this file)

### Modified Files
1. ✅ `presentation/viewmodel/SensorMonitorViewModel.kt`
   - Added 6 history lists to UI state
   - Added history tracking logic on data updates

2. ✅ `presentation/ui/components/SensorDataDisplay.kt`
   - Updated `AccelerometerDisplay` signature
   - Updated `GyroscopeDisplay` signature
   - Added TimeTiler for each axis

3. ✅ `presentation/ui/screen/SensorMonitorScreen.kt`
   - Reduced knob size to 180dp
   - Passed history data to sensor displays

## How It Works

### Data Flow

```
Sensor Update
    ↓
ViewModel receives new data
    ↓
Add to front of history list: [new] + [old...].take(29)
    ↓
Update UI State with new history
    ↓
UI recomposes
    ↓
TimeTiler draws updated visualization
```

### TimeTiler Rendering

For each value in history:
1. **Normalize**: Convert to 0-1 range
2. **Calculate tiles**: Determine filled height
3. **Draw from bottom**: Fill tiles up to value
4. **Draw empty**: Show empty tiles above

### Queue Management

```
History: [v1, v2, v3, ... v30]
         ↑                  ↑
       Newest            Oldest

New value arrives → v_new

New History: [v_new, v1, v2, ... v29]
              ↑                    ↑
            Newest              Oldest (v30 dropped)
```

## Usage Example

When you run the app:

1. **Start app**: Empty history (no tiles)
2. **Move device**: Values start appearing
3. **Watch visualization**: See pattern emerge left to right
4. **Keep moving**: Queue fills with 30 values
5. **Pattern visible**: See your movement over time!

### Movement Patterns

**Shake phone**:
```
Visualization shows oscillating pattern
↑↓↑↓↑↓↑↓↑↓↑↓↑↓↑↓↑↓↑↓↑↓↑↓↑↓↑↓↑↓
```

**Rotate slowly**:
```
Visualization shows steady increase
     ▓▓▓▓▓▓▓▓▓▓▓▓
   ▓▓▓▓▓▓▓▓▓▓▓▓
 ▓▓▓▓▓▓▓▓▓▓▓▓
▓▓▓▓▓▓▓▓▓▓▓▓
```

**Quick movement**:
```
Visualization shows spike
        ▓
      ▓▓▓▓▓
▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓
```

## Technical Details

### Performance

- **Canvas Drawing**: Efficient hardware-accelerated rendering
- **Fixed Size**: 30 values max per axis = 180 Float values total
- **Memory**: ~720 bytes for all histories (negligible)
- **Updates**: Only recomposes when state changes
- **No Lag**: Smooth even at 0.1s intervals (10 Hz)

### Architecture

Follows SOLID principles:
- **Single Responsibility**: TimeTiler only handles visualization
- **Open/Closed**: Easy to extend with new features
- **Dependency Inversion**: Depends on List<Float> abstraction

### State Management

```kotlin
// Immutable state updates
_uiState.update { currentState ->
    currentState.copy(
        accelXHistory = listOf(newX) + currentState.accelXHistory.take(29)
    )
}
```

Benefits:
- ✅ Immutable updates (no side effects)
- ✅ Proper recomposition triggers
- ✅ Thread-safe
- ✅ Testable

## Testing

### Manual Testing

1. **Run the app**
```bash
./gradlew installDebug
```

2. **Check visualizations**:
   - Should see 6 TimeTiler grids (3 for accel, 3 for gyro)
   - Initially empty (no history yet)

3. **Move device**:
   - Tilt: Watch accelerometer X/Y change
   - Rotate: Watch gyroscope X/Y/Z change
   - Shake: Watch all axes spike

4. **Observe patterns**:
   - Steady: Horizontal lines
   - Movement: Patterns appear
   - Time: Values shift right

### Expected Behavior

✅ **Smooth Updates**: No lag or jitter  
✅ **Proper Queue**: Oldest values drop off  
✅ **Correct Range**: Values map to grid correctly  
✅ **Theme Aware**: Works in light and dark themes  
✅ **Responsive**: Updates match monitoring frequency  

## Documentation

### New Guide

**docs/TIMETILER_GUIDE.md** - Complete guide covering:
- Overview and visual design
- Component API
- Configuration and ranges
- Integration examples
- Styling and theming
- Performance considerations
- Troubleshooting
- Pattern interpretation

### Updated Files

Documentation is up to date with:
- New component signature
- Usage examples
- Integration patterns

## Future Enhancements

Potential improvements:

1. **Time Labels**: Show timestamps below grid
2. **Value Markers**: Lines for min/max/current
3. **Colors**: Gradient based on value magnitude
4. **Animations**: Smooth tile transitions
5. **Touch**: Tap to see exact values
6. **Export**: Save visualization as image
7. **Zoom**: Variable time window (15/30/60 points)

## Troubleshooting

### Issue: Visualizations not showing

**Check:**
1. Gradle synced? → File → Sync Project with Gradle Files
2. App rebuilt? → Build → Rebuild Project
3. Device connected? → adb devices

### Issue: Values seem wrong

**Check:**
1. Range correct for sensor type?
   - Accel: 0-10
   - Gyro: -10-20
2. Device moving?
3. Sensor available?

### Issue: Performance slow

**Check:**
1. Monitoring frequency too high? → Increase monitorTime
2. Too many sensors? → (All 6 is fine)
3. Old device? → Should still work smoothly

## Next Steps

### To Run

```bash
# Sync Gradle
File → Sync Project with Gradle Files

# Clean build
./gradlew clean

# Build and install
./gradlew installDebug
```

### To Test

1. Launch app on physical device
2. Adjust knob to desired frequency
3. Move device and watch visualizations
4. Observe patterns in the TimeTiler grids

### To Customize

See **docs/TIMETILER_GUIDE.md** for:
- Changing colors
- Adjusting ranges
- Modifying grid size
- Adding new features

## Summary

✅ **Added**: TimeTiler component for time-series visualization  
✅ **Updated**: All sensor displays show history  
✅ **Tracking**: 6 axes with 30-value queues  
✅ **Ranges**: Configured for typical sensor values  
✅ **Performance**: Efficient and smooth  
✅ **Documented**: Complete guide created  

The app now provides visual feedback for sensor data changes over time, making it easy to see movement patterns and understand device motion! 📊🎵

