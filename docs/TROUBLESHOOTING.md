# Troubleshooting Guide

## Common Issues and Solutions

### Gradle Configuration Issues

#### Issue: UnknownPluginException for Kotlin Compose Plugin

**Error Message:**
```
org.gradle.api.plugins.UnknownPluginException: Plugin [id: 'org.jetbrains.kotlin.plugin.compose', version: '1.9.20', apply: false] was not found
```

**Cause:**
The `org.jetbrains.kotlin.plugin.compose` plugin is only available in **Kotlin 2.0+**. If you're using Kotlin 1.9.x, this plugin doesn't exist and will cause a build error.

**Solution:**
For Kotlin 1.9.20, configure Compose using the traditional `composeOptions` block instead:

1. **Remove** the compose plugin from `build.gradle.kts` (root):
```kotlin
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.20" apply false
    // Remove this line: id("org.jetbrains.kotlin.plugin.compose") version "1.9.20" apply false
}
```

2. **Remove** the compose plugin from `app/build.gradle.kts`:
```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // Remove this line: id("org.jetbrains.kotlin.plugin.compose")
}
```

3. **Add** `composeOptions` in `app/build.gradle.kts`:
```kotlin
android {
    // ... other config ...
    
    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"  // Compatible with Kotlin 1.9.20
    }
}
```

**Kotlin Version to Compose Compiler Compatibility:**
- Kotlin 1.9.20 → Compose Compiler 1.5.4
- Kotlin 1.9.10 → Compose Compiler 1.5.3
- Kotlin 2.0.0+ → Use `org.jetbrains.kotlin.plugin.compose` plugin

**Alternative: Upgrade to Kotlin 2.0+**

If you want to use the new compose plugin, upgrade to Kotlin 2.0+:

```kotlin
// build.gradle.kts (root)
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false
}

// app/build.gradle.kts
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Note: composeOptions is no longer needed with the plugin
```

### Sensor Issues

#### Issue: Sensors Show "Sensor unavailable"

**Cause:**
- Device doesn't have the sensor
- Testing on emulator (emulators have limited sensor support)

**Solutions:**
1. **Test on physical device**: Emulators don't properly simulate motion sensors
2. **Check device specs**: Some budget devices may lack gyroscope
3. **Verify permissions**: Ensure `BODY_SENSORS` permission is granted

#### Issue: Sensor Data Not Updating

**Causes & Solutions:**

1. **Monitoring frequency too low**
   - Increase frequency by moving knob left (lower values = faster updates)
   - Minimum: 0.1s (10 Hz)

2. **Permissions not granted**
   - Check AndroidManifest.xml has sensor permissions
   - For Android 12+, may need runtime permission

3. **Background restrictions**
   - Keep app in foreground
   - Check battery optimization settings

4. **Sensor listeners not registered**
   - Restart the app
   - Check Logcat for error messages

### Build Issues

#### Issue: Missing Resource: ic_launcher_foreground

**Error Message:**
```
Error: Could not find resource ic_launcher_foreground
```

**Cause:**
The launcher icon foreground resource was referenced but not created.

**Solution:**
The project now includes vector drawable icons for all densities. If you still see this error:

1. **Sync Gradle files**:
   ```
   File → Sync Project with Gradle Files
   ```

2. **Clean and rebuild**:
   ```bash
   ./gradlew clean
   ./gradlew build
   ```

3. **Check files exist**:
   - `app/src/main/res/drawable/ic_launcher_foreground.xml`
   - `app/src/main/res/mipmap-*/ic_launcher.xml`
   - `app/src/main/res/mipmap-*/ic_launcher_round.xml`

4. **If you want custom icons**, see [ICONS_GUIDE.md](ICONS_GUIDE.md)

#### Issue: Gradle Sync Failed

**Solutions:**

1. **Invalidate Caches:**
```
File → Invalidate Caches → Invalidate and Restart
```

2. **Clean and Rebuild:**
```bash
./gradlew clean
./gradlew build
```

3. **Update Gradle Wrapper:**
```bash
./gradlew wrapper --gradle-version=8.5
```

4. **Check Internet Connection:**
- Gradle needs to download dependencies
- Check proxy settings if behind firewall

#### Issue: Could not resolve dependencies

**Solutions:**

1. **Check repositories in `settings.gradle.kts`:**
```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
```

2. **Sync Gradle files:**
```
File → Sync Project with Gradle Files
```

3. **Check for version conflicts:**
- Review dependency versions
- Update to compatible versions

#### Issue: Android SDK not found

**Solutions:**

1. **Set SDK location:**
- Create `local.properties` in project root:
```properties
sdk.dir=/path/to/Android/sdk
```

2. **Or set in Android Studio:**
```
File → Project Structure → SDK Location
```

### Runtime Issues

#### Issue: App Crashes on Launch

**Solutions:**

1. **Check Logcat:**
```
View → Tool Windows → Logcat
```

2. **Common causes:**
- Missing permissions in manifest
- ViewModel factory not configured
- Sensor access without checking availability

3. **Debug steps:**
- Enable breakpoints in `MainActivity.onCreate()`
- Check ViewModel initialization
- Verify sensor repository setup

#### Issue: UI Not Updating

**Solutions:**

1. **Check StateFlow collection:**
```kotlin
val uiState by viewModel.uiState.collectAsState()
```

2. **Verify ViewModel scope:**
- Ensure coroutines use `viewModelScope`
- Check Flow collection isn't cancelled

3. **Compose recomposition:**
- Use `remember` for expensive computations
- Check for infinite recomposition loops

#### Issue: Memory Leaks

**Solutions:**

1. **Sensor listeners:**
- Ensure listeners are unregistered in `awaitClose`
- Check repository cleanup

2. **Coroutines:**
- Use `viewModelScope` (auto-cancels on clear)
- Cancel manual jobs in `onCleared()`

3. **Memory profiler:**
```
View → Tool Windows → Profiler → Memory
```

### Device Connection Issues

#### Issue: Device Not Recognized (adb)

**Solutions:**

1. **Check USB connection:**
```bash
adb devices
```

2. **Enable USB Debugging:**
```
Settings → Developer Options → USB Debugging
```

3. **Enable Developer Options:**
```
Settings → About Phone → Tap Build Number 7 times
```

4. **Restart ADB:**
```bash
adb kill-server
adb start-server
```

5. **Check USB cable:**
- Use data cable (not charge-only)
- Try different USB port

### Performance Issues

#### Issue: App Runs Slowly

**Solutions:**

1. **Reduce monitoring frequency:**
- Move knob right for slower updates
- Less frequent updates = better performance

2. **Profile performance:**
```
View → Tool Windows → Profiler
```

3. **Check for:**
- Excessive recomposition
- Heavy computations in UI thread
- Memory leaks

#### Issue: High Battery Drain

**Solutions:**

1. **Lower sensor frequency:**
- Use 1.0s interval for less frequent updates

2. **Stop monitoring when not needed:**
- Pause in background
- Use lifecycle awareness

3. **Check sensor delay:**
- Currently uses `SENSOR_DELAY_GAME` (good balance)
- Could use `SENSOR_DELAY_NORMAL` for less power

### Testing Issues

#### Issue: Cannot Run Tests

**Solutions:**

1. **Unit tests:**
```bash
./gradlew test
```

2. **Instrumented tests:**
```bash
./gradlew connectedAndroidTest
```

3. **If tests fail:**
- Check test dependencies in `build.gradle.kts`
- Verify device/emulator connection
- Check test configuration

## Debugging Tips

### Enable Verbose Logging

Add to `MainActivity.kt`:
```kotlin
companion object {
    private const val TAG = "MotionMusic"
    private const val DEBUG = true
}

init {
    if (DEBUG) {
        Log.d(TAG, "Activity created")
    }
}
```

### Sensor Data Logging

Add to `SensorRepositoryImpl.kt`:
```kotlin
override fun observeSensorData(): Flow<MotionSensorData> = callbackFlow {
    // ... existing code ...
    
    accelerometerListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            Log.d(TAG, "Accel: ${event.values[0]}, ${event.values[1]}, ${event.values[2]}")
            // ... existing code ...
        }
    }
}
```

### ViewModel State Logging

Add to `SensorMonitorViewModel.kt`:
```kotlin
init {
    viewModelScope.launch {
        uiState.collect { state ->
            Log.d(TAG, "UI State: $state")
        }
    }
}
```

## Getting Help

If you're still experiencing issues:

1. **Check documentation:**
   - README.md
   - ARCHITECTURE.md
   - DEVELOPMENT_GUIDE.md

2. **Search existing issues:**
   - Check GitHub issues
   - Search Stack Overflow

3. **Create an issue:**
   - Include error messages
   - Provide device info
   - Share relevant code snippets
   - Include Logcat output

4. **Community support:**
   - Kotlin Slack
   - Android Developers forums
   - Stack Overflow

## Useful Commands

```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on device
./gradlew installDebug

# Run tests
./gradlew test

# Check for updates
./gradlew dependencyUpdates

# List tasks
./gradlew tasks

# Check device connection
adb devices

# View device logs
adb logcat

# Clear app data
adb shell pm clear com.goldentrash.motionmusic

# Restart ADB
adb kill-server && adb start-server
```

## Version Compatibility Matrix

| Kotlin Version | Compose Compiler | Android Gradle Plugin | Gradle Version |
|----------------|------------------|----------------------|----------------|
| 1.9.20         | 1.5.4           | 8.2.0               | 8.2+          |
| 1.9.10         | 1.5.3           | 8.1.0               | 8.0+          |
| 2.0.0          | 2.0.0 (plugin)  | 8.3.0+              | 8.4+          |

## Additional Resources

- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Android Gradle Plugin](https://developer.android.com/studio/releases/gradle-plugin)
- [Gradle Documentation](https://docs.gradle.org/)
- [Android Sensors Guide](https://developer.android.com/guide/topics/sensors/sensors_overview)

