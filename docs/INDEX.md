# Motion Music Documentation Index

Welcome to the Motion Music documentation! This index will help you find the information you need.

## 📚 Documentation Overview

### Getting Started

1. **[README.md](../README.md)** - Start here!
   - Project overview
   - Features and capabilities
   - Installation instructions
   - Basic usage guide
   - Future roadmap

2. **[QUICK_START.md](QUICK_START.md)** - Get running in 5 minutes
   - Prerequisites
   - Setup steps
   - First run guide
   - Troubleshooting basics
   - Common commands

### Architecture & Design

3. **[ARCHITECTURE.md](ARCHITECTURE.md)** - Deep dive into architecture
   - MVVM pattern explanation
   - Layer structure (Domain, Data, Presentation)
   - SOLID principles application
   - Data flow diagrams
   - State management
   - Threading model
   - Performance considerations

4. **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** - High-level project overview
   - Current status and features
   - Technical stack
   - Architecture summary
   - File structure
   - Key variables (monitorTime)
   - Future roadmap
   - Success metrics

### Development

5. **[DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md)** - Complete development guide
   - Development workflow
   - Creating new features
   - Code style guidelines
   - Testing strategy
   - Debugging tips
   - Building and deployment
   - Version control practices
   - Performance optimization

6. **[CONTRIBUTING.md](../CONTRIBUTING.md)** - How to contribute
   - Code of conduct
   - Reporting bugs
   - Suggesting features
   - Pull request process
   - Development guidelines
   - Areas for contribution

### Technical Reference

7. **[API.md](API.md)** - Complete API reference
   - Domain models documentation
   - Repository interfaces
   - Use cases
   - ViewModel APIs
   - UI components
   - Constants and configuration
   - Error handling
   - Flow operators

8. **[SENSOR_GUIDE.md](SENSOR_GUIDE.md)** - Sensor usage guide
   - Supported sensors (Accelerometer, Gyroscope)
   - Data interpretation
   - Monitoring frequency
   - Common use cases
   - Filtering and smoothing
   - Best practices
   - Troubleshooting

9. **[TROUBLESHOOTING.md](TROUBLESHOOTING.md)** - Troubleshooting guide
   - Gradle configuration issues
   - Missing resources (icons, etc.)
   - Sensor issues
   - Build issues
   - Runtime issues
   - Performance issues
   - Debugging tips

10. **[ICONS_GUIDE.md](ICONS_GUIDE.md)** - App icons guide
    - Current icon configuration
    - How to customize icons
    - Using Image Asset Studio
    - Design guidelines
    - Testing icons

11. **[TIMETILER_GUIDE.md](TIMETILER_GUIDE.md)** - TimeTiler visualization guide
    - Component overview
    - Visual design and patterns
    - API reference
    - Integration examples
    - Sensor ranges
    - Interpreting visualizations

12. **[SPHERE_BALL_GUIDE.md](SPHERE_BALL_GUIDE.md)** - Sphere Ball Physics Simulation
    - Interactive controls and configuration
    - Ball visualization
    - Physics simulation details
    - Haptic feedback
    - How to use guide
    - Technical implementation
    - Troubleshooting

13. **[SPHERE_BALL_PHYSICS_RESEARCH.md](SPHERE_BALL_PHYSICS_RESEARCH.md)** - Physics Research
    - Comprehensive physics calculations
    - Human reference parameters
    - Force and trajectory equations
    - Collision detection algorithms
    - Bouncing physics
    - Sensor fusion techniques
    - Implementation formulas

14. **[UI_REDESIGN_SLIDERS.md](../UI_REDESIGN_SLIDERS.md)** - UI Redesign Documentation
    - CustomSlider component
    - Layout reorganization (2x2 grid)
    - SphereBall visualization changes
    - Monitor frequency section
    - Visual improvements
    - Color scheme and styling

15. **[COLOR_PALETTE_UPDATE.md](../COLOR_PALETTE_UPDATE.md)** - Color Palette Guide
    - Complete color definitions
    - Material 3 theme integration
    - Component color usage
    - Accessibility (WCAG AAA)
    - How to use colors in components

16. **[DARK_MODE_FIX.md](../DARK_MODE_FIX.md)** - Dark Mode Fix Documentation
    - Consistent Starshine background in both modes
    - Status bar appearance updates
    - Color scheme comparison
    - Design rationale

17. **[BALL_PLACER_IMAGE_UPDATE.md](../BALL_PLACER_IMAGE_UPDATE.md)** - Ball Placer Image Update
    - Replaced colored circles with PNG images
    - Dynamic image switching (hold.png / reset.png)
    - Improved visual design
    - Implementation details

18. **[SLIDER_3D_GREY_UPDATE.md](../SLIDER_3D_GREY_UPDATE.md)** - Slider 3D Grey Scale Update
    - Grey scale colors matching text theme
    - 3D effects (shadow, gradient)
    - Professional, subtle design
    - Enhanced visual depth

19. **[RESOURCE_RESTORATION.md](../RESOURCE_RESTORATION.md)** - Resource Files Restoration
    - Restored missing strings.xml, themes.xml, colors.xml
    - Recreated launcher icon XML files
    - Complete color palette reference
    - Build error fixes

20. **[LAUNCHER_ICON_FIX.md](../LAUNCHER_ICON_FIX.md)** - Launcher Icon Duplicate Fix
    - Fixed duplicate resources error
    - Removed conflicting XML files from density folders
    - Correct Android launcher icon structure
    - Adaptive icons vs PNG fallbacks

21. **[THEME_XML_FIX.md](../THEME_XML_FIX.md)** - Theme XML Linking Fix
    - Fixed Material 3 attribute linking errors
    - Simplified XML theme for Compose apps
    - Separated XML vs Compose theming
    - Removed unnecessary color mappings

22. **[SPACETILER_IMPLEMENTATION.md](../SPACETILER_IMPLEMENTATION.md)** - SpaceTiler 3D Visualization
    - Real-time 3D phone orientation display
    - ASCII-art style wireframe rendering
    - Calibration system for neutral position
    - Integrated into Accelerometer section
    - Isometric projection and rotation math

23. **[SPACETILER_INITIAL_POSITION_UPDATE.md](../SPACETILER_INITIAL_POSITION_UPDATE.md)** - SpaceTiler Position Clarification
    - Initial vertical phone position explained
    - Coordinate system (X=width, Y=height, Z=depth)
    - Calibration button behavior detailed
    - User experience guide
    - Updated code comments

24. **[PHONE_ORIENTATION_DISPLAY.md](../PHONE_ORIENTATION_DISPLAY.md)** - Phone Orientation Display
    - Real-time phone position detection (Flat/Vertical/Horizontal)
    - Inclination percentages for X, Y, Z axes
    - Visual icon representing phone orientation
    - Integration with accelerometer data
    - Updates at monitor frequency

25. **[PHONE_ORIENTATION_AESTHETIC_UPDATE.md](../PHONE_ORIENTATION_AESTHETIC_UPDATE.md)** - Phone Orientation Aesthetic Update
    - 3D inset glass container implementation
    - Matches TimeTiler/SpaceTiler aesthetic
    - Detailed container structure and colors
    - Visual design principles
    - Before/after comparison

26. **[PROXIMITY_SENSOR_IMPLEMENTATION.md](../PROXIMITY_SENSOR_IMPLEMENTATION.md)** - Proximity Sensor Implementation
    - Real-time distance measurement (cm, 2 decimal precision)
    - LED indicator (green when < 0.50cm)
    - Sound alert (`strum.wav`) on proximity threshold
    - Complete implementation guide
    - Audio file placement instructions

### Project Files

27. **[.cursorrules](../.cursorrules)** - AI assistant guidelines
    - Project overview for AI
    - Architecture guidelines
    - SOLID principles reference
    - Code style rules
    - Jetpack Compose guidelines
    - Testing guidelines
    - Key variables reference

28. **[LICENSE](../LICENSE)** - MIT License
    - Open source license terms

## 🎯 Quick Navigation by Task

### I want to...

#### Understand the Project
→ Start with [README.md](../README.md)  
→ Then read [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)

#### Get the App Running
→ Follow [QUICK_START.md](QUICK_START.md)  
→ Troubleshoot with [TROUBLESHOOTING.md](TROUBLESHOOTING.md)

#### Understand the Architecture
→ Read [ARCHITECTURE.md](ARCHITECTURE.md)  
→ Review [PROJECT_SUMMARY.md#architecture](PROJECT_SUMMARY.md#architecture)

#### Start Developing
→ Follow [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md)  
→ Check [.cursorrules](../.cursorrules) for guidelines  
→ Read [CONTRIBUTING.md](../CONTRIBUTING.md) for process

#### Use the API
→ Reference [API.md](API.md)  
→ Check code examples in source files

#### Work with Sensors
→ Read [SENSOR_GUIDE.md](SENSOR_GUIDE.md)  
→ See examples in [SENSOR_GUIDE.md#common-use-cases](SENSOR_GUIDE.md#common-use-cases)

#### Use Sphere Ball Simulation
→ Read [SPHERE_BALL_GUIDE.md](SPHERE_BALL_GUIDE.md)  
→ Understand physics in [SPHERE_BALL_PHYSICS_RESEARCH.md](SPHERE_BALL_PHYSICS_RESEARCH.md)

#### Contribute to the Project
→ Read [CONTRIBUTING.md](../CONTRIBUTING.md)  
→ Follow [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md)  
→ Check [.cursorrules](../.cursorrules)

## 📖 Reading Paths

### For New Users

1. [README.md](../README.md) - Understand what the app does
2. [QUICK_START.md](QUICK_START.md) - Get it running
3. [SENSOR_GUIDE.md](SENSOR_GUIDE.md) - Understand sensor data
4. Experiment with the app!

### For Developers

1. [README.md](../README.md) - Project overview
2. [ARCHITECTURE.md](ARCHITECTURE.md) - Understand the design
3. [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md) - Development workflow
4. [API.md](API.md) - Technical reference
5. [.cursorrules](../.cursorrules) - Guidelines and best practices

### For Contributors

1. [CONTRIBUTING.md](../CONTRIBUTING.md) - Contribution process
2. [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md) - Development setup
3. [ARCHITECTURE.md](ARCHITECTURE.md) - Architecture principles
4. [.cursorrules](../.cursorrules) - Code standards

### For Architects

1. [ARCHITECTURE.md](ARCHITECTURE.md) - Architecture deep dive
2. [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - High-level overview
3. [API.md](API.md) - Interface contracts
4. Source code - Implementation details

## 🔑 Key Concepts

### MVVM Architecture
- **Model**: Domain models (`domain/model/`)
- **View**: Compose UI (`presentation/ui/`)
- **ViewModel**: State management (`presentation/viewmodel/`)

Learn more: [ARCHITECTURE.md#architecture-layers](ARCHITECTURE.md#architecture-layers)

### SOLID Principles
- **S**ingle Responsibility
- **O**pen/Closed
- **L**iskov Substitution
- **I**nterface Segregation
- **D**ependency Inversion

Learn more: [ARCHITECTURE.md#solid-principles-in-practice](ARCHITECTURE.md#solid-principles-in-practice)

### Clean Architecture
- Domain Layer (business logic)
- Data Layer (data access)
- Presentation Layer (UI)

Learn more: [ARCHITECTURE.md#architecture-layers](ARCHITECTURE.md#architecture-layers)

### Key Variable: monitorTime
- Controls sensor sampling frequency
- Range: 0.1s to 1.0s
- Adjustable via knob UI
- Stored in `MonitorConfig`

Learn more: [PROJECT_SUMMARY.md#key-variables](PROJECT_SUMMARY.md#key-variables)

## 📂 File Structure Reference

```
golden-trash/
├── README.md                      # Main documentation
├── CONTRIBUTING.md                # Contribution guide
├── LICENSE                        # MIT License
├── .cursorrules                   # AI guidelines
├── .gitignore                     # Git ignore rules
├── build.gradle.kts              # Project build
├── settings.gradle.kts           # Project settings
├── gradle.properties             # Gradle config
├── gradlew                       # Gradle wrapper
├── docs/                         # Documentation
│   ├── INDEX.md                  # This file
│   ├── QUICK_START.md            # Quick start
│   ├── ARCHITECTURE.md           # Architecture
│   ├── API.md                    # API reference
│   ├── DEVELOPMENT_GUIDE.md      # Development
│   ├── SENSOR_GUIDE.md           # Sensors
│   └── PROJECT_SUMMARY.md        # Summary
└── app/                          # Application
    ├── build.gradle.kts          # App build
    └── src/main/
        ├── AndroidManifest.xml   # Manifest
        ├── java/com/goldentrash/motionmusic/
        │   ├── domain/           # Business logic
        │   ├── data/             # Data access
        │   └── presentation/     # UI
        └── res/                  # Resources
```

## 🔗 External Resources

### Official Documentation
- [Kotlin](https://kotlinlang.org/docs/home.html)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Android Sensors](https://developer.android.com/guide/topics/sensors/sensors_overview)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Material Design 3](https://m3.material.io/)

### Community
- [Kotlin Slack](https://surveys.jetbrains.com/s3/kotlin-slack-sign-up)
- [Android Developers](https://developer.android.com/)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/android)

## 💡 Tips

### For Reading Code
1. Start with `MainActivity.kt`
2. Follow the data flow from UI → ViewModel → UseCase → Repository
3. Check `.cursorrules` for conventions
4. Read KDoc comments for context

### For Writing Code
1. Follow MVVM pattern
2. Apply SOLID principles
3. Write tests for new features
4. Document public APIs
5. Update relevant documentation

### For Understanding Sensors
1. Read [SENSOR_GUIDE.md](SENSOR_GUIDE.md) first
2. Test on a physical device
3. Experiment with different movements
4. Use the examples provided

## 🆘 Getting Help

1. **Check documentation** - Most questions are answered here
2. **Search issues** - Someone may have asked already
3. **Open an issue** - For bugs or questions
4. **Discussions** - For general questions
5. **Code comments** - Well documented inline

## 📝 Documentation Maintenance

This documentation is maintained alongside the code. When making changes:

1. Update relevant documentation files
2. Keep examples current
3. Update version numbers
4. Add new sections as needed
5. Keep the index up to date

## ✨ Next Steps

Choose your path:

- **New to the project?** → [README.md](../README.md)
- **Want to run it?** → [QUICK_START.md](QUICK_START.md)
- **Want to develop?** → [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md)
- **Want to contribute?** → [CONTRIBUTING.md](../CONTRIBUTING.md)
- **Need API reference?** → [API.md](API.md)

---

**Last Updated**: November 2025  
**Version**: 1.0.0  
**Status**: Complete ✅

