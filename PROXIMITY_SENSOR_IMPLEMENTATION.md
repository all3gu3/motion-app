# Proximity Sensor Implementation

**Date:** December 22, 2025  
**Feature:** Proximity Sensor Display with LED Indicator and Sound Alert

## Overview

Added a proximity sensor card that displays distance in centimeters with 2 decimal accuracy, features an LED indicator that lights up green when proximity < 0.50cm, and plays a sound (`strum.wav`) when the threshold is crossed.

## Features

### 1. **Proximity Sensor Monitoring**
- Real-time distance measurement in centimeters (cm)
- 2 decimal place accuracy (e.g., "0.45 cm")
- Updates at monitor frequency (controlled by existing slider: 0.0 - 0.5s)

### 2. **LED Indicator**
- **Green (ON)**: Distance < 0.50cm (close proximity)
- **Dark Grey (OFF)**: Distance >= 0.50cm (far)
- Features glow effect when active
- 3D inset glass container aesthetic (matches other sensors)

### 3. **Sound Alert**
- Plays `strum.wav` when proximity crosses from far → close
- Only plays on transition (not continuously)
- Automatic cleanup when ViewModel is destroyed

## Implementation Details

### Domain Layer

#### New Model: `ProximityData`
```kotlin
data class ProximityData(
    val distance: Float,  // Distance in cm
    val timestamp: Long = System.currentTimeMillis()
)
```

#### Updated `MotionSensorData`
```kotlin
data class MotionSensorData(
    val accelerometer: AccelerometerData?,
    val gyroscope: GyroscopeData?,
    val proximity: ProximityData?  // ← Added
)
```

### Repository Layer

#### Added to `SensorRepository` Interface
```kotlin
fun isProximityAvailable(): Boolean
```

#### Updated `SensorRepositoryImpl`
- Added `proximity: Sensor?` reference (`TYPE_PROXIMITY`)
- Added `currentProximityData: ProximityData?` variable
- Added proximity sensor listener in `observeSensorData()` flow
- Registered/unregistered proximity listener with `SENSOR_DELAY_GAME`
- Implemented `isProximityAvailable()` method

### Use Case Layer

#### Updated `MonitorSensorsUseCase`
```kotlin
fun checkSensorAvailability(): Triple<Boolean, Boolean, Boolean>
// Returns: (accelerometer, gyroscope, proximity)
```

### ViewModel Layer

#### Added to `SensorMonitorViewModel`
1. **Sound Playback**:
   - `mediaPlayer: MediaPlayer?` for audio playback
   - `wasProximityClose: Boolean` to track state transitions
   - `proximityThreshold = 0.50f` constant

2. **Methods**:
   - `handleProximitySound(sensorData)` - Checks proximity and plays sound
   - `playProximitySound()` - Creates and plays MediaPlayer with `strum.wav`
   - Updated `onCleared()` to release MediaPlayer

3. **State**:
   - Added `isProximityAvailable: Boolean` to `SensorMonitorUiState`
   - Updated default `MotionSensorData` to include `proximity: null`
   - Updated `checkSensorAvailability()` to handle Triple return

### Presentation Layer

#### New Components in `SensorDataDisplay.kt`

**`ProximityDisplay`**:
- Left column: Distance reading (large 24sp text, 2 decimal format)
- Right column: LED indicator + status label
- Uses `SensorCard` container (metal plaque + glass aesthetic)

**`LEDIndicator`**:
- 80dp square 3D inset glass container
- Circular LED in center (1/3 of container size)
- Colors:
  - **ON**: CakeGreen (#89F8CE) with 40% alpha glow
  - **OFF**: Dark1 (#404258) @ 30% opacity
- Background: Aqua1 (#E8FFE8)

#### Updated `SensorMonitorScreen.kt`
- Added `ProximityDisplay` after `PhoneOrientationDisplay`
- Passes `uiState.sensorData.proximity` and `uiState.isProximityAvailable`

## File Structure

### Files Modified

1. **Domain Layer**:
   - `domain/model/SensorData.kt` - Added `ProximityData`
   - `domain/repository/SensorRepository.kt` - Added `isProximityAvailable()`
   - `domain/usecase/MonitorSensorsUseCase.kt` - Updated return type

2. **Data Layer**:
   - `data/repository/SensorRepositoryImpl.kt` - Added proximity sensor support

3. **Presentation Layer**:
   - `presentation/viewmodel/SensorMonitorViewModel.kt` - Added sound playback logic
   - `presentation/ui/components/SensorDataDisplay.kt` - Added `ProximityDisplay` and `LEDIndicator`
   - `presentation/ui/screen/SensorMonitorScreen.kt` - Integrated proximity display

4. **Resources**:
   - Created `app/src/main/res/raw/` directory for audio files

## Audio File Placement

### ⚠️ IMPORTANT: Where to Place `strum.wav`

Place your `strum.wav` audio file in:

```
app/src/main/res/raw/strum.wav
```

**Directory Path**: `/Users/mx-d.garcia/dev/golden-trash/app/src/main/res/raw/`

**File Requirements**:
- Name: `strum.wav` (lowercase, no spaces)
- Format: WAV audio file
- The `raw` folder has been created for you

**File Access in Code**:
```kotlin
MediaPlayer.create(context, R.raw.strum)
```

If the file is not found, the sound simply won't play (no crash - error handled gracefully).

## Visual Design

### Proximity Card Layout

```
┌─────────────────────────────────────┐
│     Proximity Sensor                │
├───────────────────┬─────────────────┤
│  Distance:        │    Status:      │
│  0.45 cm          │   ╔═══════╗    │
│                   │   ║  ●    ║    │  ← LED (green when < 0.50cm)
│                   │   ╚═══════╝    │
│                   │    Close        │
└───────────────────┴─────────────────┘
```

### LED States

**Close (< 0.50cm)**:
```
┌─────────┐
│    ◉    │  ← Bright green with glow
└─────────┘
```

**Far (>= 0.50cm)**:
```
┌─────────┐
│    ●    │  ← Dark grey (dim)
└─────────┘
```

## Behavior

### Sound Playback Logic

1. **Initial State**: `wasProximityClose = false`
2. **Distance decreases to < 0.50cm**:
   - LED turns green
   - Sound plays (transition from false → true)
   - `wasProximityClose = true`
3. **While still < 0.50cm**:
   - LED stays green
   - Sound does NOT play (no transition)
4. **Distance increases to >= 0.50cm**:
   - LED turns off (dark grey)
   - `wasProximityClose = false`
5. **Distance decreases again to < 0.50cm**:
   - Sound plays again (new transition)

**Result**: Sound only plays when object moves into proximity zone, not continuously.

## Threshold Configuration

Current threshold: **0.50 cm**

Defined in `SensorMonitorViewModel`:
```kotlin
private val proximityThreshold = 0.50f  // cm
```

To change threshold, modify this constant.

## Testing

### On Device

1. **Check Sensor Availability**:
   - If unavailable, card shows "Sensor unavailable"
   - Most modern smartphones have proximity sensors

2. **Test Distance Display**:
   - Move hand near sensor (usually at top of phone near speaker)
   - Watch distance value change in real-time
   - Verify 2 decimal precision (e.g., "1.23 cm")

3. **Test LED Indicator**:
   - Move hand far away → LED should be dark grey
   - Move hand very close (< 0.50cm) → LED should turn bright green

4. **Test Sound**:
   - Ensure `strum.wav` is placed in `app/src/main/res/raw/`
   - Move hand from far to close
   - Should hear `strum.wav` play once
   - Move hand away and back close again → should play again

5. **Test Monitor Frequency**:
   - Adjust frequency slider
   - Proximity updates should follow the selected frequency

## Technical Notes

### Proximity Sensor Details

- **Sensor Type**: `Sensor.TYPE_PROXIMITY`
- **Return Value**: Distance in centimeters (cm)
- **Range**: Varies by device (typically 0-5cm)
- **Update Rate**: `SENSOR_DELAY_GAME` (~20ms)
- **Actual Update**: Controlled by monitor frequency slider

### MediaPlayer Lifecycle

1. **Created**: When proximity crosses threshold
2. **Plays**: Immediately after creation
3. **Released**: After playback completes (via `onCompletionListener`)
4. **Cleanup**: In `ViewModel.onCleared()`

### Performance Considerations

- Sound playback is non-blocking (runs on separate thread)
- Only one MediaPlayer instance at a time (previous released)
- Graceful error handling (try-catch) for sound errors
- No impact on UI performance

## Future Enhancements

Potential improvements:
- Configurable threshold (UI slider)
- Different sounds for different distance ranges
- Visual distance graph (like TimeTiler)
- Haptic feedback on threshold crossing
- Adjustable sound volume
- Multiple threshold levels with different LED colors

## Dependencies

### New Imports

**ViewModel**:
```kotlin
import android.media.MediaPlayer
import com.goldentrash.motionmusic.R
```

**SensorDataDisplay**:
```kotlin
import com.goldentrash.motionmusic.domain.model.ProximityData
```

### Resource Requirements

- `R.raw.strum` - Audio file for proximity alert
- Android `Sensor.TYPE_PROXIMITY` - Hardware sensor

## Error Handling

1. **Sensor Unavailable**: Card displays "Sensor unavailable"
2. **Null Data**: Gracefully handled with `?.let` operators
3. **Sound File Missing**: Caught in try-catch, printed to log
4. **MediaPlayer Error**: Gracefully handled, non-critical feature

## Integration with Existing Features

- ✅ Uses existing monitor frequency slider
- ✅ Follows same SensorCard aesthetic
- ✅ Matches 3D glass container style
- ✅ Consistent with color palette (CakeGreen, Dark1, Aqua1)
- ✅ Same sensor availability checking pattern
- ✅ Integrated into sensor data flow

---

**Implementation Status**: ✅ Complete  
**Audio File Required**: ⚠️ User must add `strum.wav` to `app/src/main/res/raw/`  
**Tested**: Pending user testing on physical device with proximity sensor

