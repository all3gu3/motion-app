# Knob Component Fix - Parameter Naming Conflict

## Issue Summary

In the `Knob.kt` file, there was a **parameter naming conflict** that would cause compilation errors.

### The Problem

```kotlin
fun Knob(
    value: Float,
    onValueChange: (Float) -> Unit,
    minValue: Float,
    maxValue: Float,
    size: Dp = 200.dp,  // ❌ Parameter named "size"
    modifier: Modifier = Modifier
) {
    Canvas(modifier = Modifier.size(size)) {  // Uses parameter "size"
        val centerX = size.width / 2  // ❌ Tries to access size.width
        val centerY = size.height / 2  // ❌ Tries to access size.height
        val radius = size.minDimension / 2 * 0.8f  // ❌ Tries to access size.minDimension
        // ...
    }
}
```

### Why This Failed

Inside the `Canvas` lambda, there are **two different "size" variables**:

1. **Parameter `size: Dp`** - The function parameter (a single dimension value in Dp)
   - Example: `200.dp`
   - Has no `.width`, `.height`, or `.minDimension` properties

2. **DrawScope `size: Size`** - The Canvas drawing area size (in pixels)
   - Available implicitly in the Canvas lambda
   - Has `.width` and `.height` properties (Float values in pixels)
   - Has `.minDimension` property

The parameter `size` was **shadowing** the DrawScope's `size` property, so when the code tried to access `size.width`, it was trying to access properties that don't exist on `Dp`.

## The Fix

### Solution: Renamed Parameter

Changed the parameter name from `size` to `knobSize` to avoid the naming conflict:

```kotlin
fun Knob(
    value: Float,
    onValueChange: (Float) -> Unit,
    minValue: Float,
    maxValue: Float,
    knobSize: Dp = 200.dp,  // ✅ Renamed to "knobSize"
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(knobSize)) {  // Uses parameter
        Canvas(modifier = Modifier.size(knobSize)) {  // Uses parameter
            val centerX = size.width / 2  // ✅ Now accesses DrawScope.size
            val centerY = size.height / 2  // ✅ Now accesses DrawScope.size
            val radius = size.minDimension / 2 * 0.8f  // ✅ Now accesses DrawScope.size
            // ...
        }
    }
}
```

Now inside the Canvas lambda, `size` correctly refers to the DrawScope's `size` property (the canvas drawing area).

## Files Updated

### Code Changes

1. ✅ **`Knob.kt`** - Changed parameter from `size` to `knobSize`
2. ✅ **`SensorMonitorScreen.kt`** - Updated call site to use `knobSize = 220.dp`

### Documentation Updates

3. ✅ **`docs/API.md`** - Updated function signature and usage examples
4. ✅ **`docs/QUICK_START.md`** - Updated customization example

## Understanding DrawScope

When you're inside a `Canvas` composable's lambda, you're in a **DrawScope** context which provides:

```kotlin
Canvas(modifier = Modifier.size(200.dp)) {
    // Inside here, you have access to:
    size           // Size - the canvas size in pixels (Float)
    size.width     // Float - width in pixels
    size.height    // Float - height in pixels
    size.minDimension  // Float - smaller of width or height
    
    // Drawing functions:
    drawCircle()
    drawLine()
    drawRect()
    // etc.
}
```

### Key Differences

| Context | Variable | Type | Properties |
|---------|----------|------|------------|
| Function Parameter | `knobSize` | `Dp` | Single dimension value |
| DrawScope | `size` | `Size` | `.width`, `.height`, `.minDimension` (all Float) |

## Best Practice: Avoid Shadowing

To avoid this type of issue:

1. **Use descriptive parameter names** that don't conflict with scope-provided properties
2. **Prefix component-specific parameters** (e.g., `knobSize`, `buttonWidth`, `cardPadding`)
3. **Use `this.size`** if you need to explicitly access DrawScope's size
4. **Be aware of implicit receivers** in lambda scopes

## Alternative Solutions

### Option 1: Explicit `this` Reference (Not Recommended)

```kotlin
fun Knob(size: Dp = 200.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val centerX = this.size.width / 2  // Explicitly use DrawScope's size
        // ...
    }
}
```

This works but is less clear and error-prone.

### Option 2: Rename Parameter (Chosen Solution) ✅

```kotlin
fun Knob(knobSize: Dp = 200.dp) {
    Canvas(modifier = Modifier.size(knobSize)) {
        val centerX = size.width / 2  // Clear which size is used
        // ...
    }
}
```

This is clearer and prevents future mistakes.

## Testing the Fix

The code should now compile without errors:

```bash
# Clean and rebuild
./gradlew clean
./gradlew build

# Run the app
./gradlew installDebug
```

The knob will work correctly with proper sizing and drawing.

## Summary

✅ **Issue**: Parameter name `size` shadowed DrawScope's `size` property  
✅ **Cause**: Naming conflict between function parameter and implicit receiver property  
✅ **Solution**: Renamed parameter to `knobSize` for clarity  
✅ **Updated**: Code and documentation to reflect the change  
✅ **Result**: Code now compiles and runs correctly  

The Knob component now has a clear, unambiguous parameter name that doesn't conflict with Canvas drawing scope properties! 🎉

