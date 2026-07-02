# Development Guide

## Getting Started with Development

### Prerequisites

- **Android Studio**: Hedgehog (2023.1.1) or later
- **JDK**: 17 or later
- **Android SDK**: API 26+ (Android 8.0)
- **Kotlin**: 1.9.20+
- **Physical Device**: Recommended for sensor testing

### Project Setup

1. **Clone and Open**
```bash
git clone <repository-url>
cd golden-trash
```

2. **Open in Android Studio**
   - File → Open → Select project directory
   - Wait for Gradle sync to complete

3. **Configure Device**
   - Connect physical Android device via USB
   - Enable Developer Options and USB Debugging
   - Run: `adb devices` to verify connection

### Project Structure

```
golden-trash/
├── app/
│   ├── build.gradle.kts          # App-level dependencies
│   ├── proguard-rules.pro        # ProGuard configuration
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/goldentrash/motionmusic/
│           │   ├── data/         # Data layer
│           │   ├── domain/       # Domain layer
│           │   └── presentation/ # Presentation layer
│           └── res/              # Resources
├── build.gradle.kts              # Project-level build config
├── settings.gradle.kts           # Project settings
├── gradle.properties             # Gradle properties
├── docs/                         # Documentation
└── README.md                     # Main documentation
```

## Development Workflow

### 1. Creating New Features

Follow the MVVM architecture pattern:

#### Step 1: Define Domain Models

Create models in `domain/model/`:

```kotlin
// domain/model/NewFeature.kt
package com.goldentrash.motionmusic.domain.model

data class NewFeatureData(
    val value: Float,
    val timestamp: Long = System.currentTimeMillis()
)
```

#### Step 2: Define Repository Interface

Create interface in `domain/repository/`:

```kotlin
// domain/repository/NewFeatureRepository.kt
package com.goldentrash.motionmusic.domain.repository

import kotlinx.coroutines.flow.Flow

interface NewFeatureRepository {
    fun observeData(): Flow<NewFeatureData>
}
```

#### Step 3: Implement Repository

Create implementation in `data/repository/`:

```kotlin
// data/repository/NewFeatureRepositoryImpl.kt
package com.goldentrash.motionmusic.data.repository

import com.goldentrash.motionmusic.domain.model.NewFeatureData
import com.goldentrash.motionmusic.domain.repository.NewFeatureRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class NewFeatureRepositoryImpl : NewFeatureRepository {
    override fun observeData(): Flow<NewFeatureData> = flow {
        // Implementation
    }
}
```

#### Step 4: Create Use Case

Create use case in `domain/usecase/`:

```kotlin
// domain/usecase/NewFeatureUseCase.kt
package com.goldentrash.motionmusic.domain.usecase

class NewFeatureUseCase(
    private val repository: NewFeatureRepository
) {
    operator fun invoke(): Flow<NewFeatureData> {
        return repository.observeData()
    }
}
```

#### Step 5: Update ViewModel

Add to existing ViewModel or create new one:

```kotlin
// presentation/viewmodel/NewFeatureViewModel.kt
class NewFeatureViewModel(
    private val useCase: NewFeatureUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewFeatureUiState())
    val uiState: StateFlow<NewFeatureUiState> = _uiState.asStateFlow()
    
    init {
        viewModelScope.launch {
            useCase().collect { data ->
                _uiState.update { it.copy(data = data) }
            }
        }
    }
}
```

#### Step 6: Create UI Components

Create composables in `presentation/ui/components/`:

```kotlin
// presentation/ui/components/NewFeatureDisplay.kt
@Composable
fun NewFeatureDisplay(
    data: NewFeatureData,
    modifier: Modifier = Modifier
) {
    // UI implementation
}
```

#### Step 7: Update Screen

Add to screen in `presentation/ui/screen/`:

```kotlin
// presentation/ui/screen/MainScreen.kt
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column {
        // Existing components
        NewFeatureDisplay(data = uiState.newFeatureData)
    }
}
```

### 2. Adding Dependencies

Edit `app/build.gradle.kts`:

```kotlin
dependencies {
    // Add new dependency
    implementation("com.example:library:1.0.0")
}
```

Sync Gradle after changes.

### 3. Code Style

#### Kotlin Conventions

- Use camelCase for variables and functions
- Use PascalCase for classes and interfaces
- Use UPPER_SNAKE_CASE for constants
- Prefer `val` over `var`
- Use meaningful names

**Good:**
```kotlin
private val sensorRepository: SensorRepository
fun updateMonitorTime(monitorTime: Float)
const val MAX_MONITOR_TIME = 1.0f
```

**Bad:**
```kotlin
private val sr: SensorRepository
fun update(mt: Float)
const val maxTime = 1.0f
```

#### Documentation

Document all public APIs:

```kotlin
/**
 * Brief description of the class or function.
 * 
 * Detailed explanation if needed.
 * 
 * @property propertyName Description of property
 * @param paramName Description of parameter
 * @return Description of return value
 */
```

#### Composable Guidelines

- Keep composables small and focused
- Extract reusable components
- Use `remember` for state that shouldn't recompose
- Use `derivedStateOf` for computed values

```kotlin
@Composable
fun MyComponent(
    data: Data,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Implementation
}
```

### 4. Testing

#### Unit Tests

Create tests in `src/test/`:

```kotlin
// test/java/com/goldentrash/motionmusic/domain/model/MonitorConfigTest.kt
class MonitorConfigTest {
    @Test
    fun `valid monitor time creates config`() {
        val config = MonitorConfig(0.5f)
        assertEquals(0.5f, config.monitorTime)
    }
    
    @Test(expected = IllegalArgumentException::class)
    fun `invalid monitor time throws exception`() {
        MonitorConfig(2.0f)
    }
}
```

Run tests:
```bash
./gradlew test
```

#### UI Tests

Create tests in `src/androidTest/`:

```kotlin
// androidTest/java/com/goldentrash/motionmusic/KnobTest.kt
@RunWith(AndroidJUnit4::class)
class KnobTest {
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun knobDisplaysValue() {
        composeTestRule.setContent {
            Knob(value = 0.5f, onValueChange = {}, minValue = 0.1f, maxValue = 1.0f)
        }
        
        composeTestRule.onNodeWithText("0.50s").assertExists()
    }
}
```

Run UI tests:
```bash
./gradlew connectedAndroidTest
```

### 5. Debugging

#### Logcat

Use Android Studio Logcat to view logs:

```kotlin
import android.util.Log

private const val TAG = "SensorMonitor"

Log.d(TAG, "Sensor data: $sensorData")
Log.e(TAG, "Error occurred", exception)
```

Filter by tag in Logcat: `tag:SensorMonitor`

#### Compose Layout Inspector

Tools → Layout Inspector → Select device and process

Inspect composable hierarchy and recomposition counts.

#### Sensor Debugging

Print sensor values:

```kotlin
sensorData.accelerometer?.let { accel ->
    Log.d(TAG, "Accel: x=${accel.x}, y=${accel.y}, z=${accel.z}")
}
```

### 6. Building

#### Debug Build

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

#### Release Build

1. Create keystore:
```bash
keytool -genkey -v -keystore release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias release
```

2. Configure signing in `app/build.gradle.kts`:
```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("release-key.jks")
            storePassword = "password"
            keyAlias = "release"
            keyPassword = "password"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

3. Build:
```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

### 7. Version Control

#### Git Workflow

1. Create feature branch:
```bash
git checkout -b feature/new-feature
```

2. Make changes and commit:
```bash
git add .
git commit -m "Add new feature"
```

3. Push and create PR:
```bash
git push origin feature/new-feature
```

#### Commit Messages

Follow conventional commits:

- `feat: Add new sensor type support`
- `fix: Correct knob angle calculation`
- `docs: Update API documentation`
- `refactor: Simplify sensor data flow`
- `test: Add unit tests for MonitorConfig`
- `style: Format code according to style guide`

### 8. Performance Optimization

#### Compose Performance

- Use `remember` to avoid unnecessary recomposition
- Use `derivedStateOf` for computed values
- Use `key` in lists to help Compose identify items
- Avoid creating new lambdas in composition

```kotlin
@Composable
fun OptimizedComponent(data: Data) {
    val processedData = remember(data) {
        // Expensive computation
        processData(data)
    }
    
    // Use processedData
}
```

#### Flow Optimization

- Use `conflate()` to drop intermediate values
- Use `debounce()` to limit emission rate
- Use `distinctUntilChanged()` to avoid duplicate emissions

```kotlin
repository.observeSensorData()
    .conflate()
    .distinctUntilChanged()
    .collect { data -> /* Handle */ }
```

### 9. Common Issues

#### Sensors Not Working

**Problem**: Sensors return null or no data

**Solutions**:
1. Test on physical device (emulators have limited sensor support)
2. Check permissions in AndroidManifest.xml
3. Verify sensor availability with `isAccelerometerAvailable()`

#### Gradle Sync Failed

**Problem**: Gradle sync errors

**Solutions**:
1. File → Invalidate Caches → Invalidate and Restart
2. Delete `.gradle` folder and sync again
3. Update Gradle wrapper: `./gradlew wrapper --gradle-version=8.2`

#### App Crashes on Launch

**Problem**: App crashes immediately

**Solutions**:
1. Check Logcat for stack trace
2. Verify all dependencies are compatible
3. Check for missing permissions
4. Ensure ViewModel factory is properly configured

### 10. Resources

#### Official Documentation

- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Android Sensors](https://developer.android.com/guide/topics/sensors/sensors_overview)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

#### Community

- [Kotlin Slack](https://surveys.jetbrains.com/s3/kotlin-slack-sign-up)
- [Android Developers](https://developer.android.com/)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/android)

## Next Steps

1. **Implement Audio Synthesis**: Add sound generation based on sensor data
2. **Add More Sensors**: Magnetometer, pressure, proximity
3. **Create Presets**: Different mapping modes for different musical styles
4. **Add Recording**: Save and replay sensor data
5. **Visualizations**: Add real-time graphs and visualizations

