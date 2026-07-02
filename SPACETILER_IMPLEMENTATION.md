# SpaceTiler Implementation - 3D Phone Orientation Visualizer

## Overview

The SpaceTiler is a new visualization component that displays the phone's 3D orientation in real-time based on accelerometer data. It uses ASCII-art style wireframe rendering to show a perspective view of the phone as it moves in 3D space.

## Features

### 1. **3D Phone Visualization**
- Displays phone as a wireframe box with 2:20:50 dimensions (width:height:depth scale)
- Real-time rotation based on accelerometer data
- Isometric 3D projection for clear visualization
- ASCII-style appearance with grid background

### 2. **Calibration System**
- "Calibrate Position" button to set neutral/zero orientation
- Stores current accelerometer readings as baseline
- All subsequent readings shown relative to calibrated position
- Allows user to define custom "phone at rest" orientation

### 3. **TimeTiler Aesthetic**
- Matches TimeTiler's glass screen inset effect
- 3D border with gradient shadows
- Aqua1 background color
- Dark1 phone outlines
- Consistent design language

## Technical Implementation

### SpaceTiler Component

Located in: `app/src/main/java/com/goldentrash/motionmusic/presentation/ui/components/SpaceTiler.kt`

#### Key Parameters
```kotlin
@Composable
fun SpaceTiler(
    accelX: Float,              // Current X acceleration
    accelY: Float,              // Current Y acceleration
    accelZ: Float,              // Current Z acceleration
    calibrationX: Float = 0f,   // Calibration offset X
    calibrationY: Float = 0f,   // Calibration offset Y
    calibrationZ: Float = 0f,   // Calibration offset Z
    modifier: Modifier = Modifier
)
```

#### 3D Transformation Pipeline

1. **Apply Calibration**
   ```kotlin
   val adjX = accelX - calibrationX
   val adjY = accelY - calibrationY
   val adjZ = accelZ - calibrationZ
   ```

2. **Calculate Rotation Angles**
   - **Pitch** (rotation around X axis): From Y acceleration
   - **Roll** (rotation around Z axis): From X acceleration
   - **Yaw** (rotation around Y axis): From Z acceleration
   - Scale factors applied for appropriate rotation sensitivity

3. **Define Phone Vertices**
   - 8 vertices defining a rectangular box
   - Dimensions: 2:20:50 (width:height:depth)
   - Front face (Z+) and back face (Z-)

4. **Apply Rotations**
   - Sequential rotation matrices: Roll → Pitch → Yaw
   - Standard 3D rotation formulas using sin/cos
   
5. **Isometric Projection**
   ```kotlin
   screenX = centerX + (x - z * 0.5f) * scale
   screenY = centerY + (y + z * 0.25f) * scale
   ```

6. **Draw Wireframe**
   - 12 edges connecting 8 vertices
   - Front edges darker, back edges lighter (depth perception)
   - Corner dots for ASCII-art effect
   - Center dot showing origin

### Visual Elements

#### Color Scheme
- **Background**: Aqua1 (`#E8FFE8`)
- **Phone Outline**: Dark1 (`#404258`)
- **X Axis**: Red (`#FF6B6B` @ 60%)
- **Y Axis**: CakeGreen (`#89F8CE` @ 60%)
- **Z Axis**: Aqua3 (`#74F9FF` @ 60%)
- **Grid**: Surface4 (`#38C6BD` @ 25%)
- **Center Dot**: CakePurple (`#CC99F9`)

#### ASCII-Style Grid
- 30px grid spacing
- Subtle lines for depth perception
- Creates "graph paper" aesthetic

#### 3D Axes
- X axis: Horizontal (red)
- Y axis: Vertical (green)
- Z axis: Diagonal (blue)
- 80px length each

## ViewModel Integration

### State Management

Added to `SensorMonitorUiState`:
```kotlin
// SpaceTiler calibration values (accelerometer zero position)
val calibrationX: Float = 0f,
val calibrationY: Float = 0f,
val calibrationZ: Float = 0f
```

### Calibration Method

Added to `SensorMonitorViewModel`:
```kotlin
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
```

## UI Integration

### AccelerometerDisplay Updates

The SpaceTiler is integrated into the `AccelerometerDisplay` component:

```kotlin
@Composable
fun AccelerometerDisplay(
    data: AccelerometerData?,
    isAvailable: Boolean,
    xHistory: List<Float>,
    yHistory: List<Float>,
    zHistory: List<Float>,
    calibrationX: Float,        // NEW
    calibrationY: Float,        // NEW
    calibrationZ: Float,        // NEW
    onCalibrateClick: () -> Unit, // NEW
    modifier: Modifier = Modifier
)
```

### Layout Structure

```
AccelerometerDisplay
├── 3D Phone Orientation Section
│   ├── Title
│   ├── Calibrate Button
│   └── SpaceTiler (300dp height)
│
└── Time Series Section
    ├── Title
    ├── X Axis (Value + TimeTiler)
    ├── Y Axis (Value + TimeTiler)
    └── Z Axis (Value + TimeTiler)
```

### SpaceTilerCalibrateButton

Simple button component:
```kotlin
@Composable
fun SpaceTilerCalibrateButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
)
```

**Design:**
- Surface3 background (`#2FE1D6`)
- Dark1 text (`#404258`)
- 36dp height
- 2dp shadow for depth
- Rounded corners (8dp)

## Usage

### User Experience

1. **Initial View**
   - Phone rendered at current orientation
   - Updates in real-time at monitor frequency
   - Axes show reference frame

2. **Calibration**
   - Click "Calibrate Position" button
   - Current position becomes neutral (0,0,0)
   - Phone centered in visualization
   - All movement shown relative to calibrated position

3. **Movement**
   - Tilt phone: See rotation in real-time
   - Rotate phone: Wireframe follows movement
   - Return to calibrated position: Phone returns to center

### Monitor Frequency

Uses existing "Monitor Time" slider:
- Range: 0.0 - 0.5 seconds
- Affects both TimeTiler and SpaceTiler update rate
- Faster updates = smoother animation
- Slower updates = less battery usage

## 3D Math Explanation

### Rotation Matrices

The phone is rotated using three sequential rotation matrices:

**Roll (around Z axis):**
```
x' = x * cos(roll) - y * sin(roll)
y' = x * sin(roll) + y * cos(roll)
z' = z
```

**Pitch (around X axis):**
```
x' = x
y' = y * cos(pitch) - z * sin(pitch)
z' = y * sin(pitch) + z * cos(pitch)
```

**Yaw (around Y axis):**
```
x' = x * cos(yaw) + z * sin(yaw)
y' = y
z' = -x * sin(yaw) + z * cos(yaw)
```

### Isometric Projection

Converts 3D coordinates (x, y, z) to 2D screen coordinates:
```
screenX = centerX + (x - z * 0.5) * scale
screenY = centerY + (y + z * 0.25) * scale
```

This creates a pseudo-isometric view where:
- X moves horizontally
- Y moves vertically
- Z moves diagonally (up-left to down-right)

### Depth Perception

- **Z-depth sorting**: Front edges (Z+) rendered darker
- **Back edges** (Z-): Rendered at 40% opacity
- **Corner dots**: Also alpha-adjusted based on depth
- Creates clear sense of which side is facing camera

## Phone Dimensions & Initial Position

**Scale: 2:20:50 (width:height:depth)**

This represents a phone held vertically in front of eyes (natural reading position):
- **Width** (X axis, horizontal): 2 units - narrow (left-right when viewing)
- **Height** (Y axis, vertical): 20 units - tall (up-down when viewing)
- **Depth** (Z axis, depth): 50 units - long (towards/away from viewer)

**Initial Neutral Position:**
- Phone displayed as vertical rectangle facing the user
- Front face (Z+) is closest to viewer
- This matches how you naturally hold a phone to read
- Width is narrow, height is tall, depth extends into screen

**Calibration Behavior:**
When the "Calibrate Position" button is clicked:
1. Current accelerometer readings are stored
2. Current phone position becomes the new zero/neutral reference
3. All subsequent rotations are shown relative to this calibrated position
4. This allows setting any position as "neutral" (e.g., phone flat on table, tilted, etc.)

Visualization scale factor: 3x for appropriate screen size

## Performance Considerations

### Optimization
- Canvas-based rendering (efficient)
- No bitmap allocation
- Simple line/circle drawing primitives
- Calculations per frame:
  - 8 vertex transformations
  - 12 edge projections
  - 8 corner projections
  - Total: ~28 operations per frame

### Update Frequency
- Controlled by Monitor Time slider
- Default: 0.25s (4 Hz)
- Maximum: 60 fps (limited by monitor frequency)

## Accessibility

- **High Contrast**: Dark outlines on light background
- **Large Visual**: 300dp height
- **Clear Labels**: Section titles and button text
- **Color-Coded Axes**: Different colors for X, Y, Z
- **Calibration**: Allows users to set comfortable neutral position

## Future Enhancements

Potential improvements:
1. **Touch Interaction**: Drag to rotate camera view
2. **Zoom Control**: Pinch to zoom in/out
3. **Multiple Views**: Switch between isometric, perspective, orthographic
4. **Trail Effect**: Show motion history as fading trail
5. **Velocity Arrows**: Show acceleration vectors
6. **Advanced Calibration**: Save multiple calibration presets
7. **Export**: Save orientation data to file
8. **Comparison Mode**: Show multiple phone orientations side-by-side

## Testing Recommendations

1. **Calibration**
   - Place phone flat → calibrate → tilt → verify visualization
   - Hold vertically → calibrate → rotate → verify visualization
   - Various angles → calibrate → verify neutral position accurate

2. **Rotation Accuracy**
   - Pitch forward/backward → verify Y rotation
   - Roll left/right → verify X rotation
   - Twist clockwise/counterclockwise → verify Z rotation

3. **Depth Perception**
   - Verify front edges darker than back
   - Check corner dots alpha-adjusted by depth
   - Confirm clear sense of 3D orientation

4. **Performance**
   - Test with various monitor frequencies
   - Check smooth animation at 0.1s intervals
   - Verify no lag at 0.0s (fastest)

5. **Edge Cases**
   - Rapid movements
   - Slow movements
   - Holding still
   - Calibrate while moving

## Files Modified

1. **New File**: `SpaceTiler.kt`
   - Main visualization component
   - 3D transformation logic
   - Wireframe rendering

2. **Modified**: `SensorMonitorViewModel.kt`
   - Added calibration state (X, Y, Z)
   - Added `calibrateSpaceTiler()` method
   - Updated `SensorMonitorUiState`

3. **Modified**: `SensorDataDisplay.kt`
   - Updated `AccelerometerDisplay` signature
   - Added SpaceTiler integration
   - Created `SpaceTilerCalibrateButton`
   - Reorganized layout (3D + Time Series sections)

4. **Modified**: `SensorMonitorScreen.kt`
   - Pass calibration values to `AccelerometerDisplay`
   - Wire calibration callback to ViewModel

## Summary

✅ **Created**: SpaceTiler 3D visualization component
✅ **Implemented**: Real-time phone orientation display
✅ **Added**: Calibration system with button
✅ **Integrated**: Into Accelerometer section
✅ **Maintained**: TimeTiler aesthetic consistency
✅ **Optimized**: Efficient Canvas-based rendering
✅ **Documented**: Complete technical explanation

The SpaceTiler provides an intuitive, real-time visualization of phone orientation in 3D space, using ASCII-art styling that matches the app's overall design language. The calibration system allows users to define a custom neutral position, and the isometric projection provides clear depth perception.

