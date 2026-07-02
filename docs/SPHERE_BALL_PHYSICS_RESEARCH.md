# Sphere Ball Physics Research Document

## Overview

This document details the physics calculations required to simulate a ball bouncing within a spherical cage, controlled by phone movements acting as a paddle.

## Human Reference Parameters

### Individual Specifications
- **Height**: 1.65 m (165 cm)
- **Weight**: 68 kg
- **Strength**: Average adult human
- **Eye Height**: ~145 cm from ground (≈87.9% of total height)
- **Arm Reach**: ~60-65 cm from body center

### Initial Setup
- **Ball Position**: At eye height (145 cm), 30 cm in front of face
- **Paddle Position**: Vertical on sagittal plane, at eye height, 30 cm from face
- **Paddle Size**: Circular, diameter = 2 × ball radius
- **Coordinate System**: Origin at ground directly below person's center

## 1. Physics Fundamentals

### 1.1 Coordinate System

```
Y-axis: Vertical (up is positive)
X-axis: Horizontal left-right (right is positive)
Z-axis: Depth (forward/away from body, away is positive)

Initial Ball Position:
- X₀ = 0 (centered)
- Y₀ = 1.45 m (eye height)
- Z₀ = 0.30 m (30 cm in front)

Initial Paddle Position:
- Same as ball initially
```

### 1.2 Forces Acting on Ball

#### Gravity
```
F_gravity = m × g
Where:
  m = ball mass (kg)
  g = 9.81 m/s² (Earth's gravity)
```

#### Applied Force from Paddle
```
F_paddle = F_impact × n̂
Where:
  F_impact = magnitude of applied force (N)
  n̂ = unit normal vector of paddle surface
```

#### Air Resistance (simplified)
```
F_drag = -½ × ρ × C_d × A × v²
Where:
  ρ = air density ≈ 1.225 kg/m³
  C_d = drag coefficient ≈ 0.47 (sphere)
  A = cross-sectional area = π × r²
  v = velocity magnitude
```

For simplicity, we can ignore air resistance for indoor, slow-speed scenarios.

## 2. Paddle Impact Calculations

### 2.1 Human Force Application

Average human can apply forces:
- **Light tap**: 10-30 N
- **Medium hit**: 30-80 N
- **Strong hit**: 80-150 N
- **Maximum**: 150-300 N (trained athlete)

For our average person:
```
F_typical = 50 N (comfortable hitting force)
F_max = 120 N (strong effort)
```

### 2.2 Paddle Velocity from Phone Acceleration

From accelerometer data:
```
Acceleration: a = [a_x, a_y, a_z] (m/s²)

Velocity (integrated over time Δt):
v(t) = v₀ + ∫ a(t) dt ≈ v₀ + a × Δt

Position (integrated over time):
p(t) = p₀ + ∫ v(t) dt ≈ p₀ + v₀×Δt + ½×a×Δt²
```

### 2.3 Impact Velocity Calculation

When paddle hits ball:
```
v_paddle = magnitude of paddle velocity vector
v_ball_before = ball velocity before impact

Conservation of momentum (elastic collision):
m_paddle × v_paddle + m_ball × v_ball = (m_paddle + m_ball) × v_final

For paddle (phone + hand ≈ 0.5 kg):
m_paddle = 0.5 kg
m_ball = 0.05 - 0.5 kg (50g - 500g)

Coefficient of restitution (e):
v_separation = e × v_approach

For elastic collision (e = 1):
v_ball_after = ((m_ball - m_paddle)/(m_ball + m_paddle)) × v_ball_before + 
               ((2 × m_paddle)/(m_ball + m_paddle)) × v_paddle
```

### 2.4 Simplified Impact Model

For game simulation:
```
v_ball_after = v_ball_before + k × v_paddle × n̂

Where:
  k = transfer coefficient (0.5 - 2.0)
  n̂ = normal vector at impact point
  
k calculation:
  k = 2 × m_paddle / (m_paddle + m_ball)
  
For m_paddle = 0.5 kg, m_ball = 0.05-0.5 kg:
  k ≈ 1.0 - 1.8
```

## 3. Ball Trajectory Calculations

### 3.1 Projectile Motion with Gravity

```
Position at time t:
x(t) = x₀ + v_x₀ × t
y(t) = y₀ + v_y₀ × t - ½ × g × t²
z(t) = z₀ + v_z₀ × t

Velocity at time t:
v_x(t) = v_x₀
v_y(t) = v_y₀ - g × t
v_z(t) = v_z₀

Where:
  (x₀, y₀, z₀) = initial position
  (v_x₀, v_y₀, v_z₀) = initial velocity after impact
  g = 9.81 m/s²
```

### 3.2 Time to Collision with Sphere Cage

Sphere cage equation:
```
x² + y² + z² = R_cage²

Where R_cage = radius of spherical cage
```

Ray-sphere intersection:
```
Ball trajectory: P(t) = P₀ + V × t
Sphere: ||P - C||² = R²

Where:
  P₀ = current ball position
  V = ball velocity vector
  C = cage center (origin or human position)
  R = R_cage - R_ball (accounting for ball radius)

Quadratic equation:
(V·V)t² + 2(P₀·V)t + (P₀·P₀ - R²) = 0

Solutions:
t = [-2(P₀·V) ± √(4(P₀·V)² - 4(V·V)(P₀·P₀ - R²))] / (2(V·V))

Simplified:
a = V·V
b = 2(P₀·V)
c = P₀·P₀ - R²

t = (-b ± √(b² - 4ac)) / (2a)

Take positive t value for future collision.
```

### 3.3 Collision Detection Algorithm

```kotlin
fun timeToCollision(
    position: Vector3,
    velocity: Vector3,
    cageRadius: Float,
    ballRadius: Float
): Float {
    val effectiveRadius = cageRadius - ballRadius
    
    val a = velocity.dot(velocity)
    val b = 2.0f * position.dot(velocity)
    val c = position.dot(position) - effectiveRadius * effectiveRadius
    
    val discriminant = b * b - 4 * a * c
    
    if (discriminant < 0) return Float.POSITIVE_INFINITY // No collision
    
    val t1 = (-b - sqrt(discriminant)) / (2 * a)
    val t2 = (-b + sqrt(discriminant)) / (2 * a)
    
    // Return earliest positive time
    return when {
        t1 > 0 -> t1
        t2 > 0 -> t2
        else -> Float.POSITIVE_INFINITY
    }
}
```

## 4. Bouncing Physics

### 4.1 Coefficient of Restitution (Bounciness)

```
e = v_separation / v_approach

Where:
  e = 0: Perfectly inelastic (no bounce)
  e = 1: Perfectly elastic (full bounce)
  
Common values:
  - Basketball: e ≈ 0.75
  - Tennis ball: e ≈ 0.75-0.85
  - Rubber ball: e ≈ 0.80-0.90
  - Steel ball: e ≈ 0.90-0.95
  - Dead ball: e ≈ 0.10-0.30
```

### 4.2 Velocity After Bounce

```
At collision with cage wall:

Normal component:
v_n = (V · n̂) × n̂

Tangential component:
v_t = V - v_n

After bounce:
v_n_new = -e × v_n
v_t_new = v_t (assuming frictionless)

New velocity:
V_new = v_n_new + v_t_new

Simplified:
V_new = V - (1 + e) × (V · n̂) × n̂

Where:
  V = velocity before collision
  n̂ = normal vector at collision point
  e = coefficient of restitution
```

### 4.3 Collision Point Normal Vector

For spherical cage centered at origin:
```
Collision point: P_collision
Normal vector: n̂ = P_collision / ||P_collision||

(Points from center toward collision point)
```

### 4.4 Energy Loss

```
Kinetic energy before: KE₀ = ½ × m × v²
Kinetic energy after: KE₁ = ½ × m × (e × v)²

Energy retained: η = KE₁ / KE₀ = e²

Energy lost: ΔKE = KE₀ × (1 - e²)

Examples:
  e = 0.9 → 19% energy lost per bounce
  e = 0.7 → 51% energy lost per bounce
  e = 0.5 → 75% energy lost per bounce
```

## 5. Paddle Position Tracking

### 5.1 Accelerometer Integration

Raw accelerometer gives proper acceleration (excludes gravity):
```
a_measured = a_device - g

To get actual acceleration:
a_actual = rotation_matrix × a_measured + g_vector

Where:
  rotation_matrix = from gyroscope orientation
  g_vector = [0, -9.81, 0] in world coordinates
```

### 5.2 Gyroscope for Orientation

```
Gyroscope measures angular velocity:
ω = [ω_x, ω_y, ω_z] (rad/s)

Orientation update (quaternion method):
q(t + Δt) = q(t) + ½ × Ω(ω) × q(t) × Δt

Where:
  Ω(ω) = [0    -ω_x  -ω_y  -ω_z]
         [ω_x   0     ω_z  -ω_y]
         [ω_y  -ω_z   0     ω_x]
         [ω_z   ω_y  -ω_x   0  ]
```

### 5.3 Position Estimation

```
Double integration of acceleration:
v(t) = v₀ + ∫ a(t) dt
p(t) = p₀ + ∫ v(t) dt

Discrete form:
v[n] = v[n-1] + a[n] × Δt
p[n] = p[n-1] + v[n] × Δt

Drift correction (high-pass filter):
v_corrected = α × v_measured + (1 - α) × v_previous
α = 0.8 - 0.95 (typical)
```

### 5.4 Paddle Normal Vector

Assuming phone held vertically (screen facing user):
```
Initial paddle normal (facing toward user):
n̂₀ = [0, 0, -1]  (pointing back toward person)

After rotation R:
n̂ = R × n̂₀

Where R is rotation matrix from gyroscope integration.
```

## 6. Collision Detection with Paddle

### 6.1 Paddle-Ball Intersection

Paddle as disk:
```
Paddle center: P_paddle
Paddle radius: R_paddle = 2 × R_ball
Paddle normal: n̂_paddle

Ball center: P_ball
Ball radius: R_ball

Distance to paddle plane:
d = (P_ball - P_paddle) · n̂_paddle

Projection on paddle plane:
P_proj = P_ball - d × n̂_paddle

Distance from paddle center:
r = ||P_proj - P_paddle||

Collision occurs when:
  |d| < R_ball AND r < R_paddle
```

### 6.2 Time to Paddle Collision

```
Relative position: P_rel = P_ball - P_paddle
Relative velocity: V_rel = V_ball - V_paddle

Time when ball plane-distance becomes zero:
t_plane = -(P_rel · n̂) / (V_rel · n̂)

Position at t_plane:
P_at_impact = P_ball + V_ball × t_plane
P_paddle_at_impact = P_paddle + V_paddle × t_plane

Check if within paddle radius:
r_impact = ||P_at_impact - P_paddle_at_impact||

Collision if: r_impact < R_paddle AND t_plane > 0
```

## 7. Simulation Loop

### 7.1 Physics Update Cycle

```
1. Read sensor data (accelerometer, gyroscope)
2. Update paddle orientation and velocity
3. Integrate paddle position
4. Update ball velocity (gravity)
5. Update ball position
6. Check collision with paddle
   - If collision: apply impact, trigger vibration
7. Check collision with cage
   - If collision: apply bounce, trigger vibration
8. Render ball and cage
9. Repeat at fixed timestep (e.g., 60 Hz)
```

### 7.2 Fixed Timestep Integration

```
const val PHYSICS_TIMESTEP = 1.0f / 60.0f // 60 Hz

var accumulator = 0.0f

fun update(deltaTime: Float) {
    accumulator += deltaTime
    
    while (accumulator >= PHYSICS_TIMESTEP) {
        physicsUpdate(PHYSICS_TIMESTEP)
        accumulator -= PHYSICS_TIMESTEP
    }
    
    render(accumulator / PHYSICS_TIMESTEP)
}
```

## 8. Practical Calculations

### 8.1 Example Scenario

```
Ball: 100g (0.1 kg), 5cm radius
Cage: 2m radius
Bounciness: 0.8
Paddle: 10cm radius, moving at 2 m/s

Impact calculation:
k = 2 × 0.5 / (0.5 + 0.1) = 1.67
v_ball_after = 0 + 1.67 × 2 = 3.34 m/s

Time to cage:
Distance: 2m - 0.05m = 1.95m
Average velocity: ~2 m/s (accounting for gravity)
Time: ~1 second

Bounce back:
v_return = 0.8 × v_impact
Energy retained: 64%
```

### 8.2 Vibration Timing

```
Collision intensity (for vibration strength):
I = min(v_impact / v_max, 1.0)

Vibration duration:
duration_ms = 10 + I × 40  (10-50 ms)

Vibration amplitude:
amplitude = I × 255  (0-255 for Android)
```

## 9. Optimization Considerations

### 9.1 Collision Prediction

Instead of checking every frame:
```
t_next_collision = min(
    timeToCollisionWithCage(),
    timeToCollisionWithPaddle()
)

Only check collision when t_elapsed >= t_next_collision
```

### 9.2 Sensor Noise Filtering

```
Low-pass filter for accelerometer:
a_filtered = α × a_measured + (1 - α) × a_previous
α = 0.9 (retain 90% of new reading)

Deadzone for small movements:
if ||a_filtered|| < threshold:
    a_filtered = 0
```

## 10. Implementation Formulas Summary

### Key Equations for Code

```kotlin
// 1. Ball position update
position += velocity * dt
velocity.y -= GRAVITY * dt

// 2. Collision with cage
val distanceFromCenter = position.length()
if (distanceFromCenter + ballRadius >= cageRadius) {
    val normal = position.normalized()
    velocity = velocity.reflect(normal, bounciness)
    position = normal * (cageRadius - ballRadius)
}

// 3. Paddle impact
val relativeVelocity = paddleVelocity - ballVelocity
val impactStrength = relativeVelocity.dot(paddleNormal)
if (impactStrength > 0) {
    val k = 2.0f * paddleMass / (paddleMass + ballMass)
    ballVelocity += paddleNormal * impactStrength * k
}

// 4. Reflection formula
fun reflect(v: Vector3, n: Vector3, e: Float): Vector3 {
    return v - n * ((1 + e) * v.dot(n))
}
```

## 11. Android Vibration Integration

```kotlin
// Haptic feedback on collision
val vibrator = context.getSystemService(Vibrator::class.java)

fun vibrateOnCollision(intensity: Float) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val effect = VibrationEffect.createOneShot(
            (20 + intensity * 30).toLong(),  // 20-50ms
            (128 + intensity * 127).toInt()   // 128-255 amplitude
        )
        vibrator.vibrate(effect)
    } else {
        vibrator.vibrate((20 + intensity * 30).toLong())
    }
}
```

## 12. References and Further Reading

### Physics
- Classical Mechanics - Goldstein
- Game Physics Engine Development - Ian Millington
- Real-Time Collision Detection - Christer Ericson

### Sensor Fusion
- "Sensor Fusion on Android Devices" - Paul Lawitzki
- Android Sensors Overview - Google Developers

### Game Physics
- "Physics for Game Developers" - David M. Bourg
- "Game Programming Gems" series

---

**Document Version**: 1.0  
**Last Updated**: November 2025  
**Status**: Ready for Implementation

