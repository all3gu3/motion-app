package com.goldentrash.motionmusic.domain.model

/**
 * Configuration for the sphere ball physics simulation.
 * 
 * @property ballRadius Radius of the ball in meters (0.05 to 0.5m, step 0.05m)
 * @property ballMass Mass of the ball in kilograms (0.0 to 0.5kg, step 0.05kg)
 * @property cageRadius Radius of the spherical cage in meters (1.0 to 10.0m)
 * @property bounciness Coefficient of restitution (0.0 to 1.0, step 0.2)
 */
data class SphereBallConfig(
    val ballRadius: Float = 0.05f,      // 5cm default
    val ballMass: Float = 0.1f,         // 100g default
    val cageRadius: Float = 2.0f,       // 2m default
    val bounciness: Float = 0.8f        // 80% bounce default
) {
    init {
        require(ballRadius in 0.05f..0.5f) { "Ball radius must be between 0.05 and 0.5 meters" }
        require(ballMass in 0.0f..0.5f) { "Ball mass must be between 0 and 0.5 kg" }
        require(cageRadius in 1.0f..10.0f) { "Cage radius must be between 1 and 10 meters" }
        require(bounciness in 0.0f..1.0f) { "Bounciness must be between 0 and 1" }
    }

    companion object {
        const val MIN_BALL_RADIUS = 0.05f
        const val MAX_BALL_RADIUS = 0.5f
        const val BALL_RADIUS_STEP = 0.05f

        const val MIN_BALL_MASS = 0.0f
        const val MAX_BALL_MASS = 0.5f
        const val BALL_MASS_STEP = 0.05f

        const val MIN_CAGE_RADIUS = 1.0f
        const val MAX_CAGE_RADIUS = 10.0f

        const val MIN_BOUNCINESS = 0.0f
        const val MAX_BOUNCINESS = 1.0f
        const val BOUNCINESS_STEP = 0.2f
    }
}

/**
 * Represents the ball's state in the simulation.
 */
data class SphereBallState(
    val position: Vector3,
    val velocity: Vector3,
    val isActive: Boolean = false
)

/**
 * Stores the initial paddle/phone position when ball is placed.
 */
data class SphereBallInfo(
    val position: Vector3,
    val orientation: Vector3,  // Normal vector of paddle
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Paddle state tracked from phone sensors.
 */
data class PaddleState(
    val position: Vector3,
    val velocity: Vector3,
    val normal: Vector3,
    val radius: Float
)

