# Phone Orientation Display - Implementation Summary

**Date:** December 22, 2025  
**Feature:** Phone Orientation Sensor Card

## Overview

Added a new sensor card that displays the phone's orientation relative to the floor, including inclination percentages and a visual icon representing the phone's position.

## Features

### 1. **Orientation Detection**

The system detects three primary phone positions:

- **Flat**: Phone laying horizontally on a surface (screen facing up/down)
- **Vertical**: Phone standing upright in portrait orientation
- **Horizontal**: Phone standing upright in landscape orientation

The detection uses accelerometer data to determine which axis has the strongest gravitational pull.

### 2. **Inclination Percentages**

Displays real-time inclination for each axis:
- **X Axis**: 0-100% (horizontal left/right tilt)
- **Y Axis**: 0-100% (vertical up/down tilt)
- **Z Axis**: 0-100% (depth forward/backward tilt)

Calculated as: `(|acceleration| / 10) × 100%`

### 3. **Visual Icon**

A simple rectangular icon that changes based on the dominant orientation:

- **Flat**: Thin horizontal rectangle (60% width × 15% height)
- **Vertical**: Tall rectangle (35% width × 70% height) - Portrait
- **Horizontal**: Wide rectangle (70% width × 35% height) - Landscape

Icon design:
- **3D Inset Container**: Matches TimeTiler/SpaceTiler aesthetic
- **Container Background**: Dark1 (#404258) with gradient borders
- **Glass Screen Background**: Aqua1 (#E8FFE8)
- **Phone Fill**: Aqua2 (#A6FFF2)
- **Phone Border**: Dark1 (#404258)

## Implementation Details

### Files Modified

1. **`SensorDataDisplay.kt`**
   - Added `PhoneOrientationDisplay` composable
   - Added `PhoneOrientation` enum (FLAT, VERTICAL, HORIZONTAL)
   - Added `determineOrientation()` function
   - Added `InclinationRow` composable
   - Added `OrientationIcon` composable (Canvas-based drawing)
   - Added imports: `Canvas`, `Size`, `Stroke`, `kotlin.math.abs`

2. **`SensorMonitorScreen.kt`**
   - Integrated `PhoneOrientationDisplay` after Gyroscope display
   - Uses existing accelerometer data and availability state
   - Updates at monitor frequency (controlled by existing slider)

### Key Functions

#### `determineOrientation(x: Float, y: Float, z: Float): PhoneOrientation`

Determines the dominant orientation by finding which axis has the strongest acceleration:

```kotlin
val absX = abs(x)
val absY = abs(y)
val absZ = abs(z)

return when {
    absZ >= absX && absZ >= absY -> PhoneOrientation.FLAT
    absY >= absX && absY >= absZ -> PhoneOrientation.VERTICAL
    else -> PhoneOrientation.HORIZONTAL
}
```

#### `OrientationIcon(orientation: PhoneOrientation)`

Draws the phone rectangle using Compose Canvas:
- Different dimensions for each orientation
- Filled rectangle with border
- Centered in 120dp square canvas

## Design Consistency

- **Metal Plaque Base**: Matches other sensor cards with `starnoisetiny.png` background
- **Glass Overlay**: Semi-transparent Starshine background with gradient borders
- **Color Palette**: Uses Dark1, Dark2, Dark4, Aqua2 from the app's color scheme
- **Typography**: Custom Nasalization font
- **Shadow & Depth**: 3D effects consistent with other components

## Usage

The Phone Orientation display automatically appears in the Sensor Data section and updates at the frequency controlled by the "Monitor Frequency" slider (0.0 - 0.5 seconds).

### Layout Structure

```
┌─────────────────────────────────────┐
│     Phone Orientation               │
├─────────────────┬───────────────────┤
│  Inclination:   │    Position:      │
│  X: 25%         │   ┌─────────┐     │
│  Y: 80%         │   │         │     │
│  Z: 15%         │   │  ICON   │     │
│                 │   │         │     │
│                 │   └─────────┘     │
│                 │    Vertical       │
└─────────────────┴───────────────────┘
```

## Technical Notes

1. **Accelerometer Range**: Assumes -10 to 10 m/s² range (matches TimeTiler)
2. **Gravity Reference**: ~9.8 m/s² is the expected value for the dominant axis
3. **Updates**: Synchronized with existing monitor frequency (no additional performance impact)
4. **Sensor Availability**: Displays "Sensor unavailable" if accelerometer is not present

## Testing Recommendations

1. **Flat Position**: Place phone on table, screen up → should show thin horizontal rectangle
2. **Vertical Position**: Hold phone upright (portrait) → should show tall vertical rectangle
3. **Horizontal Position**: Hold phone upright (landscape) → should show wide horizontal rectangle
4. **Inclination Values**: Tilt phone and verify percentages change (0-100%)
5. **Transitions**: Rotate phone between positions and verify icon updates correctly

## Future Enhancements

Potential improvements:
- Add rotation angle display (degrees from neutral)
- Show acceleration magnitude for dominant axis
- Add haptic feedback on orientation change
- Visualize acceleration vector as arrow
- Add compass heading integration (if magnetometer available)
- Historical orientation tracking (time series)

## Integration with Existing Features

- **Monitor Frequency**: Uses existing slider (0.0-0.5s)
- **Accelerometer Data**: Reuses data from `AccelerometerDisplay`
- **Theme**: Matches Starshine background and Dark color palette
- **Layout**: Follows SensorCard pattern with glass/metal aesthetic

## Documentation Updates

Updated the following files:
- `docs/INDEX.md` - Added link to this guide
- `README.md` - Mentioned phone orientation feature in Sensor Monitoring section

---

**Implementation Status**: ✅ Complete  
**Tested**: Pending user testing on physical device

