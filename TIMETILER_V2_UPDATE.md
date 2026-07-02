# TimeTiler V2 - Negative Values & Range Updates

## Summary of Changes

Updated TimeTiler component to properly handle negative value ranges and adjusted monitoring parameters for better visualization.

## Changes Made

### 1. ✅ Negative Value Visualization

**Before:**
- All values drawn from bottom up
- Negative values couldn't be properly represented
- Zero was at the bottom

**After:**
- **Zero line** drawn in the middle when range includes negative values
- **Positive values** draw upward from zero line
- **Negative values** draw downward from zero line
- **Visual zero reference** with colored line

**Example - Gyroscope (-10 to 20 rad/s):**
```
        ▓▓▓▓        ← Positive values (above zero)
        ▓▓▓▓
────────────────    ← Zero line (blue)
    ▓▓▓▓            ← Negative values (below zero)
    ▓▓▓▓
```

### 2. ✅ Increased Time Points

**Before:** 30 time points
**After:** 60 time points

- **Doubled history** - Shows twice as much data over time
- **Better patterns** - More detailed movement visualization
- **Smoother trends** - Easier to see gradual changes

### 3. ✅ Adjusted Knob Range

**Before:** 0.1s to 1.0s
**After:** 0.0s to 0.5s

- **Faster updates** - Minimum now 0.0s (as fast as possible)
- **More responsive** - Maximum 0.5s instead of 1.0s
- **Better for motion** - Captures quick movements better
- **Default:** 0.25s (was 0.5s)

## Visual Comparison

### Accelerometer (0 to 10 m/s²) - No Change
Since range doesn't include negatives, behavior stays the same:
```
10 ▓▓▓▓▓▓▓▓░░░░░░░░  ← Top
 9 ▓▓▓▓▓▓▓▓░░░░░░░░
 8 ▓▓▓▓▓▓░░░░░░░░░░
 7 ▓▓▓▓░░░░░░░░░░░░
 6 ▓▓░░░░░░░░░░░░░░
 5 ░░░░░░░░░░░░░░░░
 4 ░░░░░░░░░░░░░░░░
 3 ░░░░░░░░░░░░░░░░
 2 ░░░░░░░░░░░░░░░░
 1 ░░░░░░░░░░░░░░░░
 0 ░░░░░░░░░░░░░░░░  ← Bottom
```

### Gyroscope (-10 to 20 rad/s) - NEW!
Range includes negatives, so zero line appears:
```
20 ░░░░░░░░░░░░░░░░  ← Top
15 ░░░░▓▓▓▓░░░░░░░░
10 ░░░░▓▓▓▓░░░░░░░░
 5 ░░░░▓▓▓▓░░░░░░░░
 0 ════════════════  ← Zero line (blue)
-5 ░░▓▓░░░░░░░░░░░░
-10 ░░▓▓░░░░░░░░░░░░  ← Bottom
     ↑
   Negative value
   (draws downward)
```

## Technical Implementation

### Zero Line Calculation

```kotlin
val hasNegativeRange = bottomValue < 0f

val zeroLineY = if (hasNegativeRange) {
    val zeroNormalized = (0f - bottomValue) / valueRange
    size.height - (zeroNormalized * size.height)
} else {
    size.height  // At bottom for positive-only ranges
}
```

### Drawing Logic

For **positive values**:
```kotlin
if (value >= 0f) {
    // Draw upward from zero line
    val tilesUp = ((zeroLineY - valueY) / tileHeight).roundToInt()
    for (tile in 0 until tilesUp) {
        val y = zeroLineY - ((tile + 1) * tileHeight)
        drawRect(/* filled tile */)
    }
}
```

For **negative values**:
```kotlin
else {
    // Draw downward from zero line
    val tilesDown = ((valueY - zeroLineY) / tileHeight).roundToInt()
    for (tile in 0 until tilesDown) {
        val y = zeroLineY + (tile * tileHeight)
        drawRect(/* filled tile */)
    }
}
```

## Files Changed

### Modified Files:

1. **TimeTiler.kt**
   - Added negative value handling
   - Changed maxTimePoints: 30 → 60
   - Added zero line drawing
   - Updated drawing logic for bidirectional visualization

2. **MonitorConfig.kt**
   - MIN_MONITOR_TIME: 0.1f → 0.0f
   - MAX_MONITOR_TIME: 1.0f → 0.5f
   - DEFAULT_MONITOR_TIME: 0.5f → 0.25f

3. **SensorMonitorViewModel.kt**
   - Updated history tracking: take(29) → take(59)
   - Updated documentation: max 30 → max 60 values

## Benefits

### 1. Better Gyroscope Visualization
- ✅ **Clear zero reference** - Easy to see when device isn't rotating
- ✅ **Direction visible** - See clockwise vs counter-clockwise
- ✅ **Magnitude accurate** - Proportional representation both ways

### 2. More Detail
- ✅ **60 time points** - Twice the history
- ✅ **Better patterns** - Longer sequences visible
- ✅ **Trend analysis** - Easier to spot changes

### 3. Faster Response
- ✅ **Minimum 0.0s** - As fast as hardware allows
- ✅ **Maximum 0.5s** - Still reasonable for patterns
- ✅ **Default 0.25s** - Good balance (4 Hz)

## Usage Examples

### Interpreting Gyroscope Patterns

**Clockwise Rotation:**
```
     ▓▓▓▓▓▓▓▓
     ▓▓▓▓▓▓▓▓  ← Positive values (above zero)
══════════════  ← Zero line
```

**Counter-Clockwise Rotation:**
```
══════════════  ← Zero line
  ▓▓▓▓▓▓▓▓
  ▓▓▓▓▓▓▓▓     ← Negative values (below zero)
```

**Alternating Spin:**
```
  ▓▓  ▓▓  ▓▓   ← Positive
══════════════  ← Zero
▓▓  ▓▓  ▓▓     ← Negative
```

**Stationary (no rotation):**
```
══════════════  ← All values at zero line
```

## Knob Range Impact

### With 0.0s to 0.5s range:

| Knob Position | Monitor Time | Frequency | Use Case |
|---------------|--------------|-----------|----------|
| Far Left      | 0.0s        | Max Hz    | Real-time, continuous |
| 25%           | 0.125s      | 8 Hz      | Fast movements |
| Middle        | 0.25s       | 4 Hz      | Default, balanced |
| 75%           | 0.375s      | ~2.7 Hz   | Moderate movements |
| Far Right     | 0.5s        | 2 Hz      | Slower tracking |

**Comparison to old range:**

| Old Range (0.1-1.0s) | New Range (0.0-0.5s) | Difference |
|---------------------|---------------------|------------|
| Min: 10 Hz          | Min: ∞ Hz           | Much faster |
| Max: 1 Hz           | Max: 2 Hz           | 2x faster  |
| Default: 2 Hz       | Default: 4 Hz       | 2x faster  |

## Testing

### Test Negative Values (Gyroscope)

1. **Run the app**
2. **Rotate device clockwise** (around Z-axis)
   - Should see tiles above zero line
3. **Rotate counter-clockwise**
   - Should see tiles below zero line
4. **Stop rotating**
   - Should see values return to zero line

### Test 60 Time Points

1. **Set frequency to fast** (left side of knob)
2. **Move device continuously**
3. **Watch pattern fill** - Should see 60 columns fill
4. **Observe history** - Longer pattern visible

### Test 0.0s Minimum

1. **Move knob to far left** (0.0s)
2. **Move device quickly**
3. **Observe updates** - Should be very fast/continuous
4. **Check smoothness** - Should be smooth, not laggy

## Performance

### Memory Impact

**Before:**
- 6 axes × 30 values × 4 bytes = 720 bytes

**After:**
- 6 axes × 60 values × 4 bytes = 1,440 bytes

**Impact:** Still negligible (~1.4 KB total)

### Rendering Performance

- 60 columns instead of 30
- More tiles to draw (~2x)
- Still efficient (Canvas hardware accelerated)
- No noticeable performance impact

### CPU Impact

With 0.0s monitoring:
- Updates as fast as hardware allows
- Typically 50-100 Hz on modern devices
- ViewModel efficiently handles updates
- Flow conflation prevents backpressure

## Migration Notes

### For Existing Code

If you had custom code using TimeTiler:

**Update max size:**
```kotlin
// Before
val queue = TimeTilerQueue(maxSize = 30)

// After
val queue = TimeTilerQueue(maxSize = 60)  // Or omit (default is now 60)
```

**Update take() calls:**
```kotlin
// Before
listOf(newValue) + history.take(29)

// After
listOf(newValue) + history.take(59)
```

### No Changes Needed For:

- UI components (automatically adapt)
- Sensor displays (already updated)
- Color schemes (automatically handled)

## Troubleshooting

### Issue: Zero line not visible on Accelerometer

**Expected:** Accelerometer range is 0-10, all positive, so no zero line.

**If you want zero line:** Change range to include negatives:
```kotlin
TimeTiler(
    values = accelXHistory,
    bottomValue = -5f,  // Include negatives
    topValue = 10f
)
```

### Issue: Updates too fast at 0.0s

**Solution:** Move knob to the right for slower updates.

**Or change minimum:**
```kotlin
// In MonitorConfig.kt
const val MIN_MONITOR_TIME = 0.1f  // Back to 0.1s minimum
```

### Issue: Pattern too dense (60 points too many)

**Solution:** Use lower frequency (move knob right) for clearer patterns.

**Or reduce max points:**
```kotlin
// In TimeTiler.kt
val maxTimePoints = 30  // Back to 30
```

## Summary

✅ **Negative values** - Properly visualized with zero line  
✅ **60 time points** - Doubled history for better patterns  
✅ **0.0-0.5s range** - Faster, more responsive monitoring  
✅ **Zero line visual** - Clear reference in blue/primary color  
✅ **Backward compatible** - Positive-only ranges work as before  

The TimeTiler now provides much better visualization for sensors with negative ranges (like gyroscope) while maintaining excellent performance! 🎨📊

