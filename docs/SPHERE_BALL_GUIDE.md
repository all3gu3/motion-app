# Sphere Ball Physics Simulation Guide

## Overview

The Sphere Ball Physics Simulation is an interactive feature that allows users to control a virtual ball bouncing within a spherical cage using their phone's motion sensors. The phone acts as a paddle, and collisions trigger haptic feedback.

## Features

### 1. Interactive Controls

The app provides 6 intuitive controls at the top of the screen:

#### Ball Configuration Controls

- **Ball Size**: Adjusts the radius of the ball (0.05m to 0.5m, steps of 0.05m / 5cm to 50cm)
- **Ball Mass**: Controls the weight of the ball (0 to 0.5kg, steps of 0.05kg / 0 to 500g)
- **Cage Size**: Sets the radius of the spherical cage (1m to 10m)
- **Bounciness**: Determines the coefficient of restitution (0.0 to 1.0, steps of 0.2)
  - 0.0 = No bounce (perfectly inelastic)
  - 1.0 = Perfect bounce (perfectly elastic)

#### Simulation Controls

- **Ball Placer**: Red round button to place/reset the ball
  - **Inactive (Red "PLACE")**: Click to place ball at initial position
  - **Active (Green "RESET")**: Ball is active, click to reset
  - Initial position: Eye height (1.45m), 30cm in front of user
  
- **Monitor Time**: Controls sensor update frequency (0.0s to 0.5s)
  - Lower values = more frequent updates = smoother tracking

### 2. Ball Visualization

A real-time 2D visualization shows:
- **Gray circles**: Cage boundary and grid lines
- **Gray axes**: X and Y coordinate system
- **Blue circle**: Paddle position (your phone)
- **Red circle**: Ball position (alpha changes with depth)
- **Yellow line**: Velocity vector showing ball direction and speed

### 3. Physics Simulation

The simulation implements realistic physics:

#### Forces
- **Gravity**: Constant downward force (9.81 m/s²)
- **Paddle Impact**: Force from phone movement
- **Collisions**: Elastic or inelastic bouncing

#### Collision Detection
- **Cage Collision**: Ball bounces off spherical boundary
- **Paddle Collision**: Ball responds to phone movement
- Real-time collision detection with predictive algorithms

#### Energy Dynamics
- Energy loss on each bounce based on bounciness
- Momentum transfer from paddle to ball
- Realistic trajectory calculations

### 4. Haptic Feedback

Vibration feedback on collisions:
- **Intensity**: Proportional to impact speed
- **Duration**: 20-50ms based on collision strength
- **Amplitude**: Varies from light taps to strong hits

## How to Use

### Step 1: Configure the Ball

1. Use the control knobs to set desired parameters:
   - Start with default values (5cm radius, 100g mass)
   - Adjust cage size for play area
   - Set bounciness for desired bounce behavior

### Step 2: Place the Ball

1. Hold your phone comfortably at eye level, about 30cm from your face
2. Tap the red **"PLACE"** button
3. The ball appears at this initial position
4. Button turns green showing ball is **active**

### Step 3: Play

1. Move your phone like a paddle to hit the ball
2. Feel vibrations when ball touches paddle or cage
3. Watch the visualization to track ball movement
4. Try different movement patterns:
   - Quick swipes for fast hits
   - Gentle taps for controlled bounces
   - Circular motions for complex trajectories

### Step 4: Reset

1. Tap the green **"RESET"** button to deactivate ball
2. Adjust parameters if desired
3. Place ball again to restart

## Physics Reference

### Human Reference Model

The simulation is based on:
- **Height**: 1.65m (average adult)
- **Weight**: 68kg
- **Eye Height**: 1.45m (≈88% of height)
- **Arm Reach**: 60-65cm

### Initial Configuration

Default starting position:
```
Ball Position: (0, 1.45, 0.30) meters
  X = 0 (centered)
  Y = 1.45 (eye height)
  Z = 0.30 (30cm forward)

Paddle Position: Same as ball initially
Paddle Normal: (0, 0, -1) facing toward user
```

### Coordinate System

```
Y-axis: ↑ Vertical (up positive)
X-axis: → Horizontal (right positive)
Z-axis: ↗ Depth (away from body positive)

Origin: Ground below user's center
```

### Force Calculations

#### Paddle Impact
```
Transfer coefficient: k = 2×m_paddle / (m_paddle + m_ball)
New velocity: v_ball += paddle_normal × impact_strength × k

Where:
  m_paddle = 0.5 kg (phone + hand)
  m_ball = 0.05 - 0.5 kg (user-configured)
```

#### Gravity
```
Acceleration: a_y = -9.81 m/s²
Velocity: v_y(t) = v_y0 - g×t
Position: y(t) = y0 + v_y0×t - ½×g×t²
```

#### Bouncing
```
Reflection: v_new = v_old - (1 + e)×(v_old · n)×n

Where:
  e = bounciness (0 to 1)
  n = normal vector at collision
```

### Sensor Integration

#### Accelerometer
- Measures proper acceleration (m/s²)
- Used to track paddle velocity and position
- Double integration: acceleration → velocity → position
- Drift correction applied

#### Gyroscope
- Measures angular velocity (rad/s)
- Used for paddle orientation
- Determines paddle normal direction

## Technical Details

### Component Architecture

#### Domain Layer

**Models**:
- `Vector3`: 3D vector math operations
- `SphereBallConfig`: Configuration parameters
- `SphereBallState`: Current ball state
- `SphereBallInfo`: Initial placement info
- `PaddleState`: Phone/paddle tracking

**Physics Engine**:
- `PhysicsEngine`: Core physics calculations
- `CollisionInfo`: Collision detection results

#### Presentation Layer

**UI Components**:
- `ControlKnob`: Adjustable parameter controls
- `BallPlacerButton`: Ball placement control
- `SphereBallVisualization`: 2D ball/cage rendering

**ViewModel**:
- `SensorMonitorViewModel`: State management
- Physics simulation loop (60 Hz)
- Sensor data integration
- Vibration control

### Performance Characteristics

- **Physics Update Rate**: 60 Hz (16.67ms per frame)
- **Sensor Sampling**: User-configurable (0-0.5s)
- **Collision Detection**: Real-time with predictive algorithms
- **Memory**: Minimal overhead, ~1-2MB for simulation state

### Limitations and Considerations

#### Sensor Drift
- Accelerometer integration accumulates error over time
- Position tracking uses damping to reduce drift
- Paddle movement limited to cage radius × 0.5

#### Simplified Physics
- Air resistance ignored
- Paddle modeled as flat disk
- No paddle rotation effects on ball spin
- Simplified sensor fusion (no Kalman filtering)

#### Device Variations
- Sensor quality varies by device
- Older devices may have noisy sensors
- Vibration strength may differ

## Troubleshooting

### Ball doesn't respond to movement
- Ensure accelerometer is available
- Check monitor time isn't too large
- Verify ball is placed (green button)
- Try larger, more deliberate movements

### Ball moves erratically
- Reduce sensor update frequency
- Increase ball mass for stability
- Check for sensor interference
- Recalibrate by resetting ball

### Weak or no vibration
- Check device vibration settings
- Ensure VIBRATE permission granted
- Try increasing collision speed
- Some devices have weak vibrators

### Ball escapes cage
- Physics engine prevents this by design
- If it happens, it's a rendering issue
- Reset ball to fix

## Advanced Usage

### Optimal Settings

**For realistic physics**:
- Ball: 6cm radius, 100g
- Cage: 2-3m
- Bounciness: 0.75-0.85
- Monitor: 0.1s

**For responsive gameplay**:
- Ball: 5cm radius, 50g
- Cage: 1.5m
- Bounciness: 0.9
- Monitor: 0.05s

**For challenging control**:
- Ball: 10cm radius, 200g
- Cage: 5m
- Bounciness: 0.6
- Monitor: 0.15s

### Experimenting with Physics

Try these scenarios:

1. **Dead Ball**: Set bounciness to 0.0
   - Ball stops immediately on collision
   - Requires constant paddle hits

2. **Super Ball**: Set bounciness to 1.0
   - Ball never loses energy
   - Creates perpetual motion

3. **Heavy Ball**: Set mass to 500g
   - Harder to accelerate
   - More momentum

4. **Large Cage**: Set cage to 10m
   - Longer travel times
   - More room for trajectories

5. **Tiny Ball**: Set radius to 5cm, mass to 50g
   - Quick, responsive
   - Harder to control

## Future Enhancements

Potential additions:

1. **3D Visualization**: Proper perspective rendering
2. **Spin Physics**: Ball rotation and Magnus effect
3. **Multiple Balls**: Juggling simulation
4. **Sound Synthesis**: Audio feedback on collisions
5. **Recording/Replay**: Save and playback sessions
6. **Multiplayer**: Shared virtual space
7. **Game Modes**: Targets, obstacles, challenges
8. **Advanced Sensors**: Magnetometer for orientation
9. **Machine Learning**: Gesture recognition
10. **VR Integration**: Immersive experience

## Related Documentation

- [Physics Research Document](./SPHERE_BALL_PHYSICS_RESEARCH.md)
- [Architecture Guide](./ARCHITECTURE.md)
- [Sensor Guide](./SENSOR_GUIDE.md)
- [API Reference](./API.md)

## References

### Physics
- Classical Mechanics Principles
- Game Physics Engine Development
- Real-Time Collision Detection

### Implementation
- Android Sensor Framework
- Jetpack Compose Canvas
- Kotlin Coroutines

---

**Version**: 1.0  
**Last Updated**: November 2025  
**Author**: Motion Music Project

