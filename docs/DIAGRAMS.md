# Motion Music - Visual Diagrams

This document contains visual representations of the architecture, data flow, and component relationships.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     PRESENTATION LAYER                       │
│                                                              │
│  ┌──────────────┐         ┌─────────────────────────────┐  │
│  │  MainActivity │────────▶│  SensorMonitorViewModel     │  │
│  └──────────────┘         │  - uiState: StateFlow       │  │
│                           │  - updateMonitorTime()      │  │
│                           └─────────────────────────────┘  │
│                                       │                      │
│  ┌────────────────────────────────────┼──────────────────┐ │
│  │           UI Components            │                  │ │
│  │  ┌──────────────────────┐          │                  │ │
│  │  │ SensorMonitorScreen  │◀─────────┘                  │ │
│  │  │  - Knob              │                             │ │
│  │  │  - AccelerometerDisplay                           │ │
│  │  │  - GyroscopeDisplay  │                             │ │
│  │  └──────────────────────┘                             │ │
│  └────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                              │
                              │ depends on
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                       DOMAIN LAYER                           │
│                                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              MonitorSensorsUseCase                   │   │
│  │  - invoke(intervalMillis): Flow<MotionSensorData>   │   │
│  │  - checkSensorAvailability()                        │   │
│  └─────────────────────────────────────────────────────┘   │
│                              │                               │
│                              │ depends on                    │
│                              ▼                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │          SensorRepository (Interface)                │   │
│  │  - observeSensorData(): Flow<MotionSensorData>      │   │
│  │  - startMonitoring(intervalMillis)                  │   │
│  │  - stopMonitoring()                                 │   │
│  │  - isAccelerometerAvailable(): Boolean              │   │
│  │  - isGyroscopeAvailable(): Boolean                  │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                              │
│  ┌──────────────────┐  ┌──────────────────┐               │
│  │ AccelerometerData│  │  GyroscopeData   │               │
│  │ - x, y, z        │  │  - x, y, z       │               │
│  │ - timestamp      │  │  - timestamp     │               │
│  └──────────────────┘  └──────────────────┘               │
│                                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              MonitorConfig                           │   │
│  │  - monitorTime: Float (0.1 to 1.0)                  │   │
│  │  - toMilliseconds(): Long                           │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              │
                              │ implemented by
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                        DATA LAYER                            │
│                                                              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │          SensorRepositoryImpl                        │   │
│  │  - sensorManager: SensorManager                     │   │
│  │  - observeSensorData(): Flow<MotionSensorData>      │   │
│  │  - Manages SensorEventListeners                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                              │                               │
│                              │ uses                          │
│                              ▼                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │        Android SensorManager (Framework)             │   │
│  │  - TYPE_ACCELEROMETER                                │   │
│  │  - TYPE_GYROSCOPE                                    │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

## Data Flow Diagram

```
┌────────────────────────────────────────────────────────────┐
│                      USER INTERACTION                       │
└────────────────────────────────────────────────────────────┘
                              │
                              │ Drags Knob
                              ▼
┌────────────────────────────────────────────────────────────┐
│                    Knob Component                           │
│                  onValueChange(0.5f)                        │
└────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌────────────────────────────────────────────────────────────┐
│              ViewModel.updateMonitorTime(0.5f)              │
│                                                             │
│  _uiState.update {                                         │
│    it.copy(monitorConfig = MonitorConfig(0.5f))           │
│  }                                                         │
└────────────────────────────────────────────────────────────┘
                              │
                              │ Restarts monitoring
                              ▼
┌────────────────────────────────────────────────────────────┐
│         MonitorSensorsUseCase.invoke(500L)                 │
│                                                             │
│  Flow {                                                    │
│    repository.observeSensorData()                         │
│      .collect { data ->                                   │
│        if (enough time passed) emit(data)                │
│      }                                                     │
│  }                                                         │
└────────────────────────────────────────────────────────────┘
                              │
                              │ Observes
                              ▼
┌────────────────────────────────────────────────────────────┐
│      SensorRepositoryImpl.observeSensorData()              │
│                                                             │
│  callbackFlow {                                            │
│    registerListener(accelerometer) { event ->             │
│      trySend(AccelerometerData(x, y, z))                 │
│    }                                                       │
│    registerListener(gyroscope) { event ->                 │
│      trySend(GyroscopeData(x, y, z))                     │
│    }                                                       │
│  }                                                         │
└────────────────────────────────────────────────────────────┘
                              │
                              │ Listens to
                              ▼
┌────────────────────────────────────────────────────────────┐
│              Android SensorManager                          │
│                                                             │
│  ┌──────────────────┐    ┌──────────────────┐            │
│  │  Accelerometer   │    │    Gyroscope     │            │
│  │  Hardware Sensor │    │  Hardware Sensor │            │
│  └──────────────────┘    └──────────────────┘            │
└────────────────────────────────────────────────────────────┘
                              │
                              │ Sensor events
                              ▼
┌────────────────────────────────────────────────────────────┐
│                  Flow Emissions                             │
│                                                             │
│  MotionSensorData(                                         │
│    accelerometer = AccelerometerData(0.1, -2.3, 9.8),     │
│    gyroscope = GyroscopeData(0.01, -0.04, 0.07)           │
│  )                                                         │
└────────────────────────────────────────────────────────────┘
                              │
                              │ Filtered by interval
                              ▼
┌────────────────────────────────────────────────────────────┐
│            UseCase emits to ViewModel                       │
└────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌────────────────────────────────────────────────────────────┐
│         ViewModel updates UI State                          │
│                                                             │
│  _uiState.update {                                         │
│    it.copy(sensorData = newSensorData)                    │
│  }                                                         │
└────────────────────────────────────────────────────────────┘
                              │
                              │ StateFlow emission
                              ▼
┌────────────────────────────────────────────────────────────┐
│              UI Recomposes                                  │
│                                                             │
│  SensorMonitorScreen observes uiState                      │
│  - Updates Knob display                                    │
│  - Updates AccelerometerDisplay                            │
│  - Updates GyroscopeDisplay                                │
└────────────────────────────────────────────────────────────┘
                              │
                              │ Renders
                              ▼
┌────────────────────────────────────────────────────────────┐
│                    SCREEN UPDATE                            │
│                                                             │
│  User sees new sensor values                               │
└────────────────────────────────────────────────────────────┘
```

## Component Relationship Diagram

```
┌──────────────────────────────────────────────────────────────┐
│                        MainActivity                           │
│  - Entry point                                               │
│  - Sets up Compose content                                   │
│  - Creates ViewModel via Factory                             │
└──────────────────────────────────────────────────────────────┘
                              │
                              │ creates
                              ▼
┌──────────────────────────────────────────────────────────────┐
│                     ViewModelFactory                          │
│  - Creates SensorManager                                     │
│  - Creates SensorRepositoryImpl                              │
│  - Creates MonitorSensorsUseCase                             │
│  - Creates SensorMonitorViewModel                            │
└──────────────────────────────────────────────────────────────┘
                              │
                              │ provides
                              ▼
┌──────────────────────────────────────────────────────────────┐
│                  SensorMonitorViewModel                       │
│                                                              │
│  Properties:                                                 │
│  - uiState: StateFlow<SensorMonitorUiState>                 │
│                                                              │
│  Methods:                                                    │
│  - updateMonitorTime(Float)                                 │
│                                                              │
│  Dependencies:                                               │
│  - monitorSensorsUseCase: MonitorSensorsUseCase             │
└──────────────────────────────────────────────────────────────┘
                              │
                              │ passed to
                              ▼
┌──────────────────────────────────────────────────────────────┐
│                  SensorMonitorScreen                          │
│  @Composable                                                 │
│                                                              │
│  Observes: viewModel.uiState                                │
│                                                              │
│  Contains:                                                   │
│  ├─ Title Text                                              │
│  ├─ Knob (frequency control)                                │
│  ├─ AccelerometerDisplay                                    │
│  └─ GyroscopeDisplay                                        │
└──────────────────────────────────────────────────────────────┘
                              │
                              │ composed of
                              ▼
┌─────────────────────────────┬────────────────────────────────┐
│           Knob              │    SensorDataDisplay           │
│  @Composable                │    @Composable                 │
│                             │                                │
│  - Circular control         │  ├─ AccelerometerDisplay      │
│  - Drag gesture handling    │  │   - Shows X, Y, Z          │
│  - Visual feedback          │  │   - Shows availability     │
│  - Value display            │  │                            │
│                             │  └─ GyroscopeDisplay          │
│  Calls:                     │      - Shows X, Y, Z          │
│  onValueChange(Float)       │      - Shows availability     │
└─────────────────────────────┴────────────────────────────────┘
```

## State Flow Diagram

```
┌────────────────────────────────────────────────────────────┐
│                  SensorMonitorUiState                       │
│                                                             │
│  data class SensorMonitorUiState(                          │
│    val monitorConfig: MonitorConfig,                       │
│    val sensorData: MotionSensorData,                       │
│    val isAccelerometerAvailable: Boolean,                  │
│    val isGyroscopeAvailable: Boolean                       │
│  )                                                         │
└────────────────────────────────────────────────────────────┘
                              │
                              │ contains
                              ▼
┌─────────────────────┬──────────────────┬───────────────────┐
│   MonitorConfig     │ MotionSensorData │  Availability     │
│                     │                  │                   │
│  - monitorTime      │  - accelerometer │  - isAccel...     │
│    (0.1 to 1.0)     │  - gyroscope     │  - isGyro...      │
│                     │                  │                   │
│  Default: 0.5s      │  Both nullable   │  Both Boolean     │
└─────────────────────┴──────────────────┴───────────────────┘
                              │
                              │ flows to
                              ▼
┌────────────────────────────────────────────────────────────┐
│                      UI Components                          │
│                                                             │
│  Knob                    AccelerometerDisplay              │
│  ├─ value = monitorTime  ├─ data = accelerometer          │
│  └─ range = 0.1 to 1.0   ├─ isAvailable = isAccel...      │
│                          └─ shows X, Y, Z                  │
│                                                             │
│  GyroscopeDisplay                                          │
│  ├─ data = gyroscope                                       │
│  ├─ isAvailable = isGyro...                                │
│  └─ shows X, Y, Z                                          │
└────────────────────────────────────────────────────────────┘
```

## SOLID Principles Visualization

```
┌────────────────────────────────────────────────────────────┐
│         Single Responsibility Principle (SRP)               │
├────────────────────────────────────────────────────────────┤
│                                                             │
│  SensorRepositoryImpl    →  Manages sensor data access     │
│  MonitorSensorsUseCase   →  Controls monitoring logic      │
│  SensorMonitorViewModel  →  Manages UI state               │
│  Knob                    →  Renders knob control           │
│                                                             │
│  Each class has ONE clear responsibility                    │
└────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────┐
│           Open/Closed Principle (OCP)                       │
├────────────────────────────────────────────────────────────┤
│                                                             │
│  SensorRepository (Interface)                              │
│       ↑                                                     │
│       │ implements                                          │
│       │                                                     │
│  SensorRepositoryImpl                                      │
│                                                             │
│  Open for extension (new implementations)                   │
│  Closed for modification (interface stable)                │
└────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────┐
│        Liskov Substitution Principle (LSP)                  │
├────────────────────────────────────────────────────────────┤
│                                                             │
│  SensorRepository                                          │
│       ↑                                                     │
│       ├── SensorRepositoryImpl                             │
│       ├── MockSensorRepository (for testing)               │
│       └── Any other implementation                          │
│                                                             │
│  All implementations can be substituted                     │
└────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────┐
│      Interface Segregation Principle (ISP)                  │
├────────────────────────────────────────────────────────────┤
│                                                             │
│  SensorRepository                                          │
│  ├─ observeSensorData()        ← Needed by UseCase        │
│  ├─ startMonitoring()          ← Needed by UseCase        │
│  ├─ stopMonitoring()           ← Needed by UseCase        │
│  ├─ isAccelerometerAvailable() ← Needed by ViewModel      │
│  └─ isGyroscopeAvailable()     ← Needed by ViewModel      │
│                                                             │
│  Small, focused interface - no unnecessary methods          │
└────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────┐
│       Dependency Inversion Principle (DIP)                  │
├────────────────────────────────────────────────────────────┤
│                                                             │
│  ViewModel                                                 │
│      ↓ depends on                                          │
│  MonitorSensorsUseCase (abstraction)                       │
│      ↓ depends on                                          │
│  SensorRepository (interface/abstraction)                  │
│      ↑ implemented by                                       │
│  SensorRepositoryImpl (concrete)                           │
│                                                             │
│  High-level modules depend on abstractions                  │
│  Low-level modules implement abstractions                   │
└────────────────────────────────────────────────────────────┘
```

## File Dependency Graph

```
MainActivity.kt
    │
    ├─→ ViewModelFactory.kt
    │       │
    │       ├─→ SensorManager (Android)
    │       ├─→ SensorRepositoryImpl.kt
    │       │       │
    │       │       └─→ SensorRepository.kt (interface)
    │       │
    │       ├─→ MonitorSensorsUseCase.kt
    │       │       │
    │       │       └─→ SensorRepository.kt (interface)
    │       │
    │       └─→ SensorMonitorViewModel.kt
    │               │
    │               └─→ MonitorSensorsUseCase.kt
    │
    └─→ SensorMonitorScreen.kt
            │
            ├─→ Knob.kt
            ├─→ SensorDataDisplay.kt
            │       │
            │       ├─→ AccelerometerDisplay
            │       └─→ GyroscopeDisplay
            │
            └─→ Theme.kt

Domain Models (used by all):
    ├─→ SensorData.kt
    │       ├─→ AccelerometerData
    │       ├─→ GyroscopeData
    │       └─→ MotionSensorData
    │
    └─→ MonitorConfig.kt
```

## Sensor Data Flow

```
Physical Device Movement
         │
         ▼
┌─────────────────────┐
│  Hardware Sensors   │
│  ├─ Accelerometer   │
│  └─ Gyroscope       │
└─────────────────────┘
         │
         │ Raw sensor events
         ▼
┌─────────────────────┐
│   SensorManager     │
│   (Android)         │
└─────────────────────┘
         │
         │ SensorEvent callbacks
         ▼
┌─────────────────────┐
│ SensorEventListener │
│ (in Repository)     │
└─────────────────────┘
         │
         │ Convert to domain models
         ▼
┌─────────────────────┐
│ AccelerometerData   │
│ GyroscopeData       │
└─────────────────────┘
         │
         │ Emit via Flow
         ▼
┌─────────────────────┐
│ MotionSensorData    │
│ (combined)          │
└─────────────────────┘
         │
         │ Filter by interval
         ▼
┌─────────────────────┐
│ UseCase             │
│ (throttled)         │
└─────────────────────┘
         │
         │ Update state
         ▼
┌─────────────────────┐
│ ViewModel           │
│ (StateFlow)         │
└─────────────────────┘
         │
         │ Observe and recompose
         ▼
┌─────────────────────┐
│ UI Components       │
│ (Compose)           │
└─────────────────────┘
         │
         │ Display to user
         ▼
┌─────────────────────┐
│ Screen              │
│ (Visual output)     │
└─────────────────────┘
```

## Legend

```
┌─────────────────────────────────────────────────────────┐
│  Symbol Guide                                            │
├─────────────────────────────────────────────────────────┤
│  →   Dependency / Uses                                   │
│  ↑   Implements / Extends                                │
│  ↓   Flows to / Calls                                    │
│  ▼   Data flow direction                                 │
│  ├─  Contains / Has                                      │
│  └─  Last item in list                                   │
│  │   Connection / Relationship                           │
└─────────────────────────────────────────────────────────┘
```

---

These diagrams provide visual representations of the architecture, helping developers understand the structure, relationships, and data flow in the Motion Music application.

