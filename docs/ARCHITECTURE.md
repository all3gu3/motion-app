# Architecture Documentation

## Overview

Motion Music follows a clean architecture approach with MVVM (Model-View-ViewModel) pattern, ensuring separation of concerns, testability, and maintainability.

## Architecture Layers

### 1. Domain Layer (`domain/`)

The domain layer contains the business logic and is independent of any framework or external dependencies.

#### Models (`domain/model/`)

**SensorData.kt**
- `AccelerometerData`: Represents accelerometer readings (x, y, z in m/s²)
- `GyroscopeData`: Represents gyroscope readings (x, y, z in rad/s)
- `MotionSensorData`: Aggregates both sensor types

**MonitorConfig.kt**
- `MonitorConfig`: Configuration for monitoring frequency
- Validates monitor time range (0.1s - 1.0s)
- Provides conversion to milliseconds

#### Repository Interfaces (`domain/repository/`)

**SensorRepository.kt**
- Defines contract for sensor data access
- Methods:
  - `observeSensorData()`: Flow of sensor updates
  - `startMonitoring(intervalMillis)`: Begin monitoring
  - `stopMonitoring()`: Stop monitoring
  - `isAccelerometerAvailable()`: Check sensor availability
  - `isGyroscopeAvailable()`: Check sensor availability

#### Use Cases (`domain/usecase/`)

**MonitorSensorsUseCase.kt**
- Encapsulates sensor monitoring business logic
- Controls emission frequency based on `intervalMillis`
- Provides sensor availability checking
- Follows Single Responsibility Principle

### 2. Data Layer (`data/`)

The data layer implements domain interfaces and handles data sources.

#### Repository Implementation (`data/repository/`)

**SensorRepositoryImpl.kt**
- Implements `SensorRepository` interface
- Uses Android `SensorManager` to access device sensors
- Manages `SensorEventListener` instances
- Converts sensor events to domain models
- Uses Kotlin Flow for reactive data streams

**Key Features:**
- Callback-based sensor listeners converted to Flow
- Automatic cleanup with `awaitClose`
- Conflated flow to prevent backpressure
- Null safety for unavailable sensors

### 3. Presentation Layer (`presentation/`)

The presentation layer handles UI and user interactions.

#### ViewModels (`presentation/viewmodel/`)

**SensorMonitorViewModel.kt**
- Manages UI state (`SensorMonitorUiState`)
- Coordinates with use cases
- Handles user actions (frequency changes)
- Lifecycle-aware (cancels jobs on clear)

**SensorMonitorUiState:**
```kotlin
data class SensorMonitorUiState(
    val monitorConfig: MonitorConfig,
    val sensorData: MotionSensorData,
    val isAccelerometerAvailable: Boolean,
    val isGyroscopeAvailable: Boolean
)
```

**ViewModelFactory.kt**
- Creates ViewModels with dependencies
- Manual dependency injection
- Provides context-based initialization

#### UI Components (`presentation/ui/`)

**Components (`components/`)**

1. **Knob.kt**
   - Interactive rotary control
   - Drag gesture handling
   - Angle-to-value conversion
   - Visual feedback with arc and indicator

2. **SensorDataDisplay.kt**
   - `AccelerometerDisplay`: Shows accelerometer data
   - `GyroscopeDisplay`: Shows gyroscope data
   - `SensorCard`: Reusable card container
   - `SensorAxisRow`: Individual axis display

**Screens (`screen/`)**

**SensorMonitorScreen.kt**
- Main screen composition
- Integrates knob and sensor displays
- Observes ViewModel state
- Scrollable layout for all screen sizes

**Theme (`theme/`)**

**Theme.kt**
- Material 3 color schemes (light/dark)
- System theme detection
- Status bar configuration

#### MainActivity

**MainActivity.kt**
- Single activity architecture
- Initializes ViewModel with factory
- Sets up Compose content
- Edge-to-edge display

## Data Flow

```
User Interaction
    ↓
UI Component (Knob)
    ↓
ViewModel.updateMonitorTime()
    ↓
ViewModel updates state
    ↓
UseCase.invoke(intervalMillis)
    ↓
Repository.observeSensorData()
    ↓
SensorManager (Android Framework)
    ↓
SensorEventListener callbacks
    ↓
Flow emission
    ↓
UseCase filters by interval
    ↓
ViewModel collects and updates state
    ↓
UI recomposes with new data
```

## SOLID Principles in Practice

### Single Responsibility Principle (SRP)

Each class has one reason to change:
- `SensorRepositoryImpl`: Sensor data access only
- `MonitorSensorsUseCase`: Monitoring logic only
- `SensorMonitorViewModel`: UI state management only
- `Knob`: Rotary control rendering only

### Open/Closed Principle (OCP)

- New sensor types can be added by extending models
- New use cases can be created without modifying existing ones
- Repository can be extended with new methods

### Liskov Substitution Principle (LSP)

- Any `SensorRepository` implementation can replace `SensorRepositoryImpl`
- Enables testing with mock repositories
- Contracts defined by interfaces are honored

### Interface Segregation Principle (ISP)

- `SensorRepository` contains only sensor-related methods
- Clients depend only on methods they use
- No "fat" interfaces with unused methods

### Dependency Inversion Principle (DIP)

- ViewModel depends on `MonitorSensorsUseCase` (abstraction)
- UseCase depends on `SensorRepository` interface (abstraction)
- Concrete implementations injected at runtime
- High-level modules don't depend on low-level modules

## State Management

### ViewModel State

State is managed using `StateFlow`:
```kotlin
private val _uiState = MutableStateFlow(SensorMonitorUiState())
val uiState: StateFlow<SensorMonitorUiState> = _uiState.asStateFlow()
```

**Benefits:**
- Type-safe state updates
- Lifecycle-aware collection
- Automatic recomposition
- Thread-safe

### Flow-based Sensor Data

Sensor data uses Kotlin Flow:
```kotlin
fun observeSensorData(): Flow<MotionSensorData> = callbackFlow {
    // Register listeners
    // Emit data
    awaitClose { /* cleanup */ }
}
```

**Benefits:**
- Reactive data streams
- Automatic cleanup
- Backpressure handling with `conflate()`
- Composable operators

## Threading Model

- **Main Thread**: UI rendering and user interactions
- **Background**: Sensor data collection (handled by SensorManager)
- **Coroutines**: Flow collection and state updates
- **ViewModelScope**: Automatic cancellation on ViewModel clear

## Error Handling

- Null safety for unavailable sensors
- Validation in `MonitorConfig` constructor
- Graceful degradation when sensors unavailable
- UI feedback for sensor status

## Testing Strategy

### Unit Tests
- Domain models (validation logic)
- Use cases (business logic)
- ViewModels (state management)

### Integration Tests
- Repository with mock SensorManager
- Use case with mock repository
- ViewModel with mock use case

### UI Tests
- Compose UI testing
- User interaction flows
- State-driven UI updates

## Performance Considerations

1. **Flow Conflation**: Only latest sensor value kept
2. **Frequency Control**: Prevents excessive updates
3. **Lifecycle Awareness**: Automatic cleanup
4. **Lazy Initialization**: Sensors initialized on demand
5. **Efficient Recomposition**: State-driven UI updates

## Security & Permissions

- `BODY_SENSORS`: Required for sensor access
- `HIGH_SAMPLING_RATE_SENSORS`: Optional for faster sampling
- No network permissions required
- No data persistence (privacy-friendly)

## Scalability

The architecture supports future enhancements:

1. **New Sensors**: Add to domain models and repository
2. **Audio Synthesis**: New use case for sound generation
3. **Data Export**: New repository for file operations
4. **Settings**: New screen and ViewModel
5. **Recording**: New use case and repository

## Code Organization

```
Clean Architecture Layers:
┌─────────────────────────────────────┐
│         Presentation Layer          │
│  (UI, ViewModels, Compose)         │
├─────────────────────────────────────┤
│          Domain Layer               │
│  (Models, UseCases, Interfaces)    │
├─────────────────────────────────────┤
│           Data Layer                │
│  (Repositories, Data Sources)      │
├─────────────────────────────────────┤
│        Framework Layer              │
│  (Android SDK, SensorManager)      │
└─────────────────────────────────────┘
```

Dependencies point inward:
- Presentation → Domain
- Data → Domain
- Domain → Independent

This ensures the domain layer remains pure and testable.

