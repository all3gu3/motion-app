# Quick Start Guide

Get up and running with Motion Music in minutes!

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- Android device with API 26+ (Android 8.0+)
- USB cable for device connection

## 5-Minute Setup

### 1. Open Project

```bash
# Clone or navigate to project
cd /Users/mx-d.garcia/dev/golden-trash

# Open in Android Studio
# File → Open → Select golden-trash folder
```

### 2. Sync Gradle

Android Studio will automatically prompt you to sync Gradle files. Click **Sync Now**.

If not prompted:
- File → Sync Project with Gradle Files

### 3. Connect Device

1. Enable **Developer Options** on your Android device:
   - Settings → About Phone → Tap "Build Number" 7 times

2. Enable **USB Debugging**:
   - Settings → Developer Options → USB Debugging → ON

3. Connect device via USB

4. Verify connection:
```bash
adb devices
```

You should see your device listed.

### 4. Run the App

1. Click the **Run** button (▶️) in Android Studio
2. Select your device from the list
3. Wait for build and installation
4. App launches automatically!

## Using the App

### Main Screen

```
┌─────────────────────────────┐
│   Motion Sensor Monitor     │
├─────────────────────────────┤
│                             │
│   Monitor Frequency         │
│                             │
│        ┌─────┐              │
│       ╱   •   ╲             │  ← Knob Control
│      │  0.50s  │            │    (Drag to adjust)
│       ╲       ╱             │
│        └─────┘              │
│                             │
├─────────────────────────────┤
│   Sensor Data               │
├─────────────────────────────┤
│  Accelerometer              │
│  X: 0.1234 m/s²            │
│  Y: -2.3456 m/s²           │
│  Z: 9.8100 m/s²            │
├─────────────────────────────┤
│  Gyroscope                  │
│  X: 0.0123 rad/s           │
│  Y: -0.0456 rad/s          │
│  Z: 0.0789 rad/s           │
└─────────────────────────────┘
```

### Controls

**Knob**:
- **Drag** to rotate
- Adjusts monitoring frequency
- Range: 0.1s (fast) to 1.0s (slow)
- Current value displayed in center

### Sensor Data

**Accelerometer** (m/s²):
- **X**: Left/Right tilt
- **Y**: Forward/Backward tilt
- **Z**: Up/Down (includes gravity ~9.81)

**Gyroscope** (rad/s):
- **X**: Pitch (forward/back rotation)
- **Y**: Yaw (left/right rotation)
- **Z**: Roll (clockwise/counter-clockwise)

## Testing the Sensors

### 1. Stationary Device
- Place device flat on table
- Accelerometer Z should show ~9.81 m/s²
- Gyroscope should show values near 0

### 2. Tilt Device
- Tilt device left/right
- Watch Accelerometer X change
- Tilt forward/backward
- Watch Accelerometer Y change

### 3. Rotate Device
- Spin device clockwise
- Watch Gyroscope Z increase
- Spin counter-clockwise
- Watch Gyroscope Z decrease

### 4. Adjust Frequency
- Drag knob to 0.1s (fast updates)
- Move device quickly
- Drag knob to 1.0s (slow updates)
- Notice less frequent updates

## Troubleshooting

### Sensors Show "Sensor unavailable"

**Problem**: Device doesn't have the sensor

**Solution**: 
- Test on a different device
- Most devices have accelerometer
- Some budget devices lack gyroscope

### App Won't Install

**Problem**: Build or installation error

**Solutions**:
1. Clean and rebuild:
   ```bash
   ./gradlew clean
   ./gradlew assembleDebug
   ```

2. Check USB connection:
   ```bash
   adb devices
   ```

3. Restart ADB:
   ```bash
   adb kill-server
   adb start-server
   ```

### Gradle Sync Failed

**Problem**: Dependency or configuration error

**Solutions**:
1. Invalidate caches:
   - File → Invalidate Caches → Invalidate and Restart

2. Update Gradle wrapper:
   ```bash
   ./gradlew wrapper --gradle-version=8.2
   ```

3. Check internet connection (for dependencies)

### Sensor Data Not Updating

**Problem**: Sensors not responding

**Solutions**:
1. Verify device has sensors
2. Check app permissions
3. Restart the app
4. Try increasing monitoring frequency (lower knob value)

## Next Steps

### Explore the Code

**Start here**:
1. `MainActivity.kt` - Entry point
2. `SensorMonitorScreen.kt` - Main UI
3. `SensorMonitorViewModel.kt` - State management
4. `SensorRepositoryImpl.kt` - Sensor access

### Read Documentation

1. **README.md** - Project overview
2. **ARCHITECTURE.md** - Architecture details
3. **API.md** - API reference
4. **DEVELOPMENT_GUIDE.md** - Development workflow
5. **SENSOR_GUIDE.md** - Sensor interpretation

### Modify the App

**Easy modifications**:

1. **Change default frequency**:
```kotlin
// domain/model/MonitorConfig.kt
const val DEFAULT_MONITOR_TIME = 0.5f  // Change this
```

2. **Change knob size**:
```kotlin
// presentation/ui/screen/SensorMonitorScreen.kt
Knob(
    // ...
    knobSize = 220.dp  // Change this
)
```

3. **Change theme colors**:
```kotlin
// presentation/ui/theme/Theme.kt
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1976D2),  // Change this
    // ...
)
```

### Build for Release

```bash
# Create keystore (first time only)
keytool -genkey -v -keystore release-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias release

# Build release APK
./gradlew assembleRelease
```

APK location: `app/build/outputs/apk/release/app-release.apk`

## Common Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Install on device
./gradlew installDebug

# Run tests
./gradlew test

# Clean build
./gradlew clean

# Check for updates
./gradlew dependencyUpdates
```

## Resources

### Documentation
- `README.md` - Main documentation
- `docs/` - Detailed guides
- `.cursorrules` - Development guidelines

### Code Examples
- `presentation/ui/components/` - UI components
- `domain/usecase/` - Business logic
- `data/repository/` - Data access

### External Resources
- [Kotlin Docs](https://kotlinlang.org/docs/home.html)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Android Sensors](https://developer.android.com/guide/topics/sensors/sensors_overview)

## Getting Help

1. **Check documentation** in `docs/` folder
2. **Read code comments** - well documented
3. **Open an issue** on GitHub
4. **Ask in discussions** for questions

## What's Next?

Now that you have the app running, you can:

1. **Experiment** with different movements
2. **Modify** the code to learn
3. **Add features** - see CONTRIBUTING.md
4. **Build** the next phase (audio synthesis)

Happy coding! 🎵

