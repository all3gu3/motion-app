# Motion Music - Android Sensor Monitoring App

An Android application built with Kotlin and Jetpack Compose that monitors device motion sensors in real-time. This app serves as the foundation for creating music through phone movement.

## 🎯 Features

### Core Features
- **Real-time Sensor Monitoring**: Display accelerometer and gyroscope data in real-time
- **Time-Series Visualization**: Interactive `TimeTiler` components showing sensor history
- **Adjustable Frequency**: Control monitoring frequency from 0.0 to 0.5 seconds using an interactive knob
- **Clean Architecture**: Built with MVVM architecture following SOLID principles
- **Modern UI**: Beautiful Material Design 3 interface with Jetpack Compose
- **Sensor Availability Detection**: Automatically detects and displays sensor availability

### 🎮 Sphere Ball Physics Simulation (NEW!)
- **Interactive Physics Game**: Use your phone as a paddle to hit a virtual ball in a spherical cage
- **Realistic Physics**: Gravity, collisions, momentum transfer, and energy loss
- **Configurable Parameters**:
  - Ball size (5cm - 50cm)
  - Ball mass (0g - 500g)
  - Cage radius (1m - 10m)
  - Bounciness (0.0 - 1.0)
- **Real-time Visualization**: 2D rendering of ball, cage, and paddle
- **Haptic Feedback**: Vibration on collisions with intensity based on impact speed
- **Sensor Fusion**: Accelerometer and gyroscope integration for paddle tracking

## 📱 Sensors Monitored

### Accelerometer
- **X-axis**: Acceleration force along the x-axis (m/s²)
- **Y-axis**: Acceleration force along the y-axis (m/s²)
- **Z-axis**: Acceleration force along the z-axis (m/s²)

### Gyroscope
- **X-axis**: Rate of rotation around the x-axis (rad/s)
- **Y-axis**: Rate of rotation around the y-axis (rad/s)
- **Z-axis**: Rate of rotation around the z-axis (rad/s)

### Phone Orientation Display
- **Position Detection**: Automatically detects phone orientation (Flat, Vertical, Horizontal)
- **Inclination Percentages**: Shows X, Y, Z axis inclination (0-100%)
- **Visual Icon**: Graphical representation of phone position relative to floor
- **Real-time Updates**: Updates at monitor frequency

### Proximity Sensor (NEW!)
- **Distance Measurement**: Real-time distance in cm (2 decimal precision)
- **LED Indicator**: Green light when proximity < 0.50cm
- **Sound Alert**: Plays `strum.wav` on threshold crossing
- **Monitor Frequency**: Updates at adjustable frequency (0.0-0.5s)

## 🏗️ Architecture

The application follows **MVVM (Model-View-ViewModel)** architecture with clear separation of concerns:

```
app/
├── domain/                    # Business logic layer
│   ├── model/                # Domain models
│   │   ├── SensorData.kt    # Sensor data models
│   │   ├── MonitorConfig.kt # Configuration model
│   │   ├── Vector3.kt       # 3D vector math
│   │   └── SphereBallConfig.kt # Ball physics models
│   ├── physics/              # Physics engine
│   │   └── PhysicsEngine.kt # Ball physics simulation
│   ├── repository/           # Repository interfaces
│   │   └── SensorRepository.kt
│   └── usecase/              # Use cases
│       └── MonitorSensorsUseCase.kt
├── data/                     # Data layer
│   └── repository/           # Repository implementations
│       └── SensorRepositoryImpl.kt
└── presentation/             # Presentation layer
    ├── viewmodel/            # ViewModels
    │   ├── SensorMonitorViewModel.kt
    │   └── ViewModelFactory.kt
    ├── ui/                   # UI components
    │   ├── components/       # Reusable components
    │   │   ├── Knob.kt
    │   │   ├── ControlKnob.kt
    │   │   ├── BallPlacerButton.kt
    │   │   ├── SensorDataDisplay.kt
    │   │   ├── TimeTiler.kt
    │   │   └── SphereBallVisualization.kt
    │   ├── screen/           # Screens
    │   │   └── SensorMonitorScreen.kt
    │   └── theme/            # Theme configuration
    │       └── Theme.kt
    └── MainActivity.kt       # Main activity
```

### SOLID Principles Implementation

1. **Single Responsibility Principle (SRP)**
   - Each class has one clear responsibility
   - `SensorRepositoryImpl`: Manages sensor data access
   - `MonitorSensorsUseCase`: Handles sensor monitoring business logic
   - `SensorMonitorViewModel`: Manages UI state and presentation logic

2. **Open/Closed Principle (OCP)**
   - Use cases and repositories are open for extension but closed for modification
   - New sensor types can be added without modifying existing code

3. **Liskov Substitution Principle (LSP)**
   - Repository implementations can be substituted without breaking functionality
   - Enables easy testing with mock implementations

4. **Interface Segregation Principle (ISP)**
   - `SensorRepository` interface contains only necessary methods
   - No client is forced to depend on methods it doesn't use

5. **Dependency Inversion Principle (DIP)**
   - High-level modules depend on abstractions (interfaces)
   - `ViewModel` depends on `UseCase`, not concrete implementations
   - `UseCase` depends on `Repository` interface, not implementation

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- Android SDK 26 or higher
- Kotlin 1.9.20 or later
- Physical Android device (sensors don't work well in emulators)

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd golden-trash
```

2. Open the project in Android Studio

3. Sync Gradle files

4. Build and run on a physical device:
```bash
./gradlew installDebug
```

### Building the APK

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease
```

## 🎮 Usage

1. **Launch the app** on your Android device
2. **Adjust the knob** at the top to control monitoring frequency (0.0s - 0.5s)
3. **Move your device** to see real-time sensor data updates
4. **View sensor readings** for both accelerometer and gyroscope

### Understanding the Data

- **Accelerometer**: Measures linear acceleration including gravity
  - Positive X: Device tilted right
  - Positive Y: Device tilted forward
  - Positive Z: Device facing up
  
- **Gyroscope**: Measures angular velocity (rotation speed)
  - Positive values indicate clockwise rotation
  - Negative values indicate counter-clockwise rotation

## 🔧 Configuration

### Monitoring Frequency

The `monitorTime` variable controls how frequently sensor data is sampled:

- **Minimum**: 0.1 seconds (10 Hz)
- **Maximum**: 1.0 second (1 Hz)
- **Default**: 0.5 seconds (2 Hz)

Adjust this in the UI using the knob control or programmatically in `MonitorConfig.kt`.

## 📦 Dependencies

- **Jetpack Compose**: Modern UI toolkit
- **Material 3**: Material Design components
- **Kotlin Coroutines**: Asynchronous programming
- **Lifecycle**: ViewModel and lifecycle-aware components
- **SensorManager**: Android sensor access

See `app/build.gradle.kts` for complete dependency list.

### Version Compatibility

- **Kotlin**: 1.9.20
- **Compose Compiler**: 1.5.4 (compatible with Kotlin 1.9.20)
- **Android Gradle Plugin**: 8.2.0
- **Gradle**: 8.5
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)

**Note**: If you encounter Gradle issues related to the Compose plugin, see [TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md).

## 🧪 Testing

```bash
# Run unit tests
./gradlew test

# Run instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest
```

## 🔮 Future Enhancements

- [ ] Add audio synthesis based on sensor data
- [ ] Implement different sound mapping algorithms
- [ ] Add recording and playback functionality
- [ ] Support for additional sensors (magnetometer, pressure)
- [ ] Preset configurations for different musical modes
- [ ] Export sensor data to file
- [ ] Visualizations (graphs, waveforms)

## 📄 License

This project is open source and available under the MIT License.

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📞 Support

For issues, questions, or suggestions, please open an issue on GitHub.

## 🙏 Acknowledgments

- Android Sensor Framework documentation
- Jetpack Compose community
- Material Design guidelines

