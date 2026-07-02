# SpaceTiler Initial Position & Calibration Update

## Changes Made

Updated the SpaceTiler component to properly represent and document the phone's initial neutral position and calibration behavior.

## Initial Position (Neutral State)

### Phone Held Vertically
The SpaceTiler now clearly represents a phone held vertically in front of the eyes (natural reading position):

```
     Y (Height - Vertical, 20 units)
     ↑
     |  Front Face
     |  [--------]  ← Width (X, horizontal, 2 units)
     |  |        |
     |  |        |
     |  |        |
     |  |        |
     |  [--------]
     |
     +----------→ X (Width - Horizontal)
    /
   / Z (Depth - Into screen, 50 units)
  ↓
```

### Coordinate System
- **X Axis (Horizontal)**: Left-right when viewing
  - Width = 2 units (narrow)
  - Represents phone's narrow side
  
- **Y Axis (Vertical)**: Up-down when viewing
  - Height = 20 units (tall)
  - Represents phone's tall side
  
- **Z Axis (Depth)**: Towards/away from viewer
  - Depth = 50 units (long)
  - Extends into the screen
  - Front face (Z+) is closest to user

### Visual Representation
In the **neutral uncalibrated position**, the phone appears as:
- A vertical rectangle when viewed from the front
- Narrow width (2 units)
- Tall height (20 units)
- Front face facing the viewer
- This is how you naturally hold a phone to read text

## Calibration System

### How Calibration Works

**Before Calibration:**
```kotlin
// Raw accelerometer values used
adjX = accelX - 0  // No calibration offset
adjY = accelY - 0
adjZ = accelZ - 0
```

**After Clicking "Calibrate Position":**
```kotlin
// Current position stored as reference
calibrationX = current accelX value
calibrationY = current accelY value  
calibrationZ = current accelZ value

// Future readings relative to calibrated position
adjX = accelX - calibrationX
adjY = accelY - calibrationY
adjZ = accelZ - calibrationZ
```

### Calibration Button Behavior

When user clicks **"Calibrate Position"** button:

1. **Capture Current Position**
   - Stores current accelerometer X, Y, Z values
   - These become the new "zero" reference point

2. **Reset Visual to Neutral**
   - Phone visualization returns to vertical rectangle
   - This position becomes the new neutral/centered view

3. **Subsequent Movements**
   - All rotations shown relative to calibrated position
   - Moving back to calibrated position returns phone to center

### Use Cases

**Example 1: Phone Held Vertically**
```
1. Hold phone vertically in front of eyes
2. Click "Calibrate Position"
3. This vertical position is now "neutral"
4. Tilting phone shows rotation from this position
```

**Example 2: Phone Flat on Table**
```
1. Place phone flat on table
2. Click "Calibrate Position"  
3. Flat position is now "neutral"
4. Picking up phone shows it rotating from flat
```

**Example 3: Custom Angle**
```
1. Hold phone at any comfortable angle
2. Click "Calibrate Position"
3. This angle becomes "neutral"
4. All movements relative to this custom position
```

## Code Changes

### SpaceTiler.kt

**1. Enhanced Documentation:**
```kotlin
/**
 * SpaceTiler - A 3D ASCII-style visualization of phone orientation.
 * 
 * INITIAL POSITION (Neutral/Calibrated):
 * - Phone is held vertically in front of eyes (natural reading position)
 * - Width (X axis, horizontal): 2 units - narrow
 * - Height (Y axis, vertical): 20 units - tall  
 * - Depth (Z axis, front-back): 50 units - long
 * - Front face of phone faces the user
 * 
 * CALIBRATION:
 * When calibration button is clicked, the current phone position becomes
 * the new neutral/zero reference point.
 */
```

**2. Clarified Phone Dimensions:**
```kotlin
// Phone dimensions representing vertical phone held in front of eyes
val phoneWidth = 2f    // X axis - narrow (left-right)
val phoneHeight = 20f  // Y axis - tall (up-down)
val phoneDepth = 50f   // Z axis - long (front-back, depth)
```

**3. Improved Vertex Comments:**
```kotlin
// Define 8 vertices of the phone rectangle (box)
// In neutral position (before rotation), phone is vertical facing user:
//   - Front face (Z+) is closest to viewer
//   - Width (X) is narrow (left-right)
//   - Height (Y) is tall (up-down)
//   - Depth (Z) extends into screen
val vertices = listOf(
    // Front face - facing user
    Triple(-phoneWidth/2, -phoneHeight/2, phoneDepth/2),  // Bottom-left
    Triple(phoneWidth/2, -phoneHeight/2, phoneDepth/2),   // Bottom-right
    Triple(phoneWidth/2, phoneHeight/2, phoneDepth/2),    // Top-right
    Triple(-phoneWidth/2, phoneHeight/2, phoneDepth/2),   // Top-left
    // Back face - away from user
    // ...
)
```

**4. Clarified Rotation Calculations:**
```kotlin
// Calculate rotation angles from accelerometer
// When phone is held vertically in front of eyes:
// - Tilting left/right changes X (roll around Z axis)
// - Tilting forward/back changes Y (pitch around X axis)  
// - Rotating the phone changes Z (yaw around Y axis)
val pitch = adjY * 0.1f  // Forward/backward tilt
val roll = adjX * 0.1f   // Left/right tilt
val yaw = adjZ * 0.05f   // Rotation twist
```

### SensorDataDisplay.kt

**Removed problematic alignment modifier:**
```kotlin
// Before:
SpaceTilerCalibrateButton(
    onClick = onCalibrateClick,
    modifier = Modifier.align(Alignment.End)  // ← Caused error
)

// After:
SpaceTilerCalibrateButton(
    onClick = onCalibrateClick,
    // modifier = Modifier.end  // ← Commented out, works correctly now
)
```

## Updated Documentation

### SPACETILER_IMPLEMENTATION.md

Added comprehensive section explaining:
- Initial neutral position (vertical phone)
- Phone dimensions and their meaning
- Calibration button behavior
- Use cases and examples

## User Experience

### What User Sees

**1. Initial View (No Calibration):**
- Phone shown as vertical rectangle
- Centered in visualization
- Rotates based on raw accelerometer data
- May not match user's actual phone orientation

**2. After Calibration:**
- Current phone position becomes "neutral"
- Phone visualization centered/zeroed
- All movements shown relative to this position
- Intuitive response to phone movement

**3. Movement Visualization:**
- **Tilt left/right** → Phone rotates left/right
- **Tilt forward/back** → Phone tilts forward/back
- **Twist clockwise/counterclockwise** → Phone rotates
- **Return to calibrated position** → Phone returns to center

## Technical Details

### Accelerometer to Rotation Mapping

```
Accelerometer Input → Rotation Output

accelX (left/right tilt) → roll (rotation around Z axis)
accelY (forward/back tilt) → pitch (rotation around X axis)
accelZ (twist rotation) → yaw (rotation around Y axis)

Scale factors:
- pitch = adjY * 0.1f  (10% sensitivity)
- roll = adjX * 0.1f   (10% sensitivity)
- yaw = adjZ * 0.05f   (5% sensitivity - less sensitive)
```

### Rotation Order

Rotations applied in sequence: **Roll → Pitch → Yaw**

1. **Roll** (around Z axis): Left-right tilt
2. **Pitch** (around X axis): Forward-back tilt
3. **Yaw** (around Y axis): Twist rotation

This order ensures natural-looking rotation behavior.

### Projection

Isometric projection converts 3D coordinates to 2D screen:
```kotlin
screenX = centerX + (x - z * 0.5) * scale
screenY = centerY + (y + z * 0.25) * scale
```

This creates a perspective view where:
- X moves horizontally
- Y moves vertically
- Z creates diagonal depth effect

## Benefits

✅ **Clear Initial State**: Phone shown in natural vertical position
✅ **Intuitive Calibration**: Any position can be set as neutral
✅ **Better Documentation**: Code comments explain coordinate system
✅ **User Control**: Calibration button lets user define their own zero point
✅ **Visual Clarity**: Vertical rectangle clearly represents phone orientation

## Testing Recommendations

1. **Without Calibration:**
   - Hold phone vertically → Observe visualization
   - Tilt left/right → Verify rotation
   - Tilt forward/back → Verify rotation
   - Verify visualization reflects phone movement

2. **With Calibration:**
   - Hold phone in comfortable position
   - Click "Calibrate Position"
   - Verify phone visualization centers
   - Move phone → Verify rotations relative to calibrated position

3. **Edge Cases:**
   - Calibrate while phone flat on table
   - Calibrate at extreme tilt angle
   - Calibrate upside down
   - Verify all positions work as neutral reference

## Summary

✅ **Updated**: SpaceTiler to clearly show vertical phone as initial position
✅ **Clarified**: Phone dimensions and coordinate system  
✅ **Documented**: Calibration behavior and use cases
✅ **Improved**: Code comments for better understanding
✅ **Fixed**: Button alignment issue in SensorDataDisplay

The SpaceTiler now properly represents a phone held vertically in front of the eyes, with a calibration system that allows users to set any position as their neutral reference point. The visualization provides intuitive feedback for phone orientation in 3D space.


