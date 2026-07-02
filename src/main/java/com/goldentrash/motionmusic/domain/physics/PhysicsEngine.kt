package com.goldentrash.motionmusic.domain.physics

import com.goldentrash.motionmusic.domain.model.*
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Physics engine for sphere ball simulation.
 * Handles collision detection, bouncing, and trajectory calculations.
 */
class PhysicsEngine {
    companion object {
        const val GRAVITY = 9.81f  // m/s²
        const val PADDLE_MASS = 0.5f  // kg (phone + hand)
        private const val COLLISION_THRESHOLD = 0.001f  // 1mm threshold
    }

    /**
     * Update ball state based on physics simulation.
     * 
     * @param ballState Current ball state
     * @param config Ball configuration
     * @param paddleState Current paddle state
     * @param deltaTime Time step in seconds
     * @return Updated ball state and collision info
     */
    fun updateBallState(
        ballState: SphereBallState,
        config: SphereBallConfig,
        paddleState: PaddleState,
        deltaTime: Float
    ): Pair<SphereBallState, CollisionInfo> {
        if (!ballState.isActive) {
            return ballState to CollisionInfo.None
        }

        var newPosition = ballState.position
        var newVelocity = ballState.velocity

        // Apply gravity
        newVelocity = newVelocity + Vector3(0f, -GRAVITY * deltaTime, 0f)

        // Update position
        newPosition = newPosition + newVelocity * deltaTime

        // Check collision with cage
        val cageCollision = checkCageCollision(
            newPosition,
            newVelocity,
            config.ballRadius,
            config.cageRadius
        )

        if (cageCollision is CollisionInfo.CageCollision) {
            newVelocity = newVelocity.reflect(cageCollision.normal, config.bounciness)
            // Adjust position to be exactly at cage boundary
            newPosition = cageCollision.normal * (config.cageRadius - config.ballRadius)
            return SphereBallState(newPosition, newVelocity, true) to cageCollision
        }

        // Check collision with paddle
        val paddleCollision = checkPaddleCollision(
            newPosition,
            newVelocity,
            config.ballRadius,
            paddleState
        )

        if (paddleCollision is CollisionInfo.PaddleCollision) {
            // Apply paddle impact
            val impactVelocity = applyPaddleImpact(
                newVelocity,
                paddleState.velocity,
                paddleState.normal,
                config.ballMass
            )
            newVelocity = impactVelocity
            return SphereBallState(newPosition, newVelocity, true) to paddleCollision
        }

        return SphereBallState(newPosition, newVelocity, true) to CollisionInfo.None
    }

    /**
     * Check if ball collides with spherical cage.
     */
    private fun checkCageCollision(
        position: Vector3,
        velocity: Vector3,
        ballRadius: Float,
        cageRadius: Float
    ): CollisionInfo {
        val distanceFromCenter = position.length()
        val effectiveRadius = cageRadius - ballRadius

        return if (distanceFromCenter >= effectiveRadius) {
            val normal = position.normalized()
            val impactSpeed = abs(velocity.dot(normal))
            CollisionInfo.CageCollision(normal, impactSpeed)
        } else {
            CollisionInfo.None
        }
    }

    /**
     * Check if ball collides with paddle.
     */
    private fun checkPaddleCollision(
        ballPosition: Vector3,
        ballVelocity: Vector3,
        ballRadius: Float,
        paddle: PaddleState
    ): CollisionInfo {
        // Calculate distance from ball to paddle plane
        val toBall = ballPosition - paddle.position
        val distanceToPlane = toBall.dot(paddle.normal)

        // Check if ball is close to paddle plane
        if (abs(distanceToPlane) > ballRadius + COLLISION_THRESHOLD) {
            return CollisionInfo.None
        }

        // Project ball onto paddle plane
        val projectionOnPlane = ballPosition - paddle.normal * distanceToPlane
        val distanceFromPaddleCenter = (projectionOnPlane - paddle.position).length()

        // Check if within paddle radius
        return if (distanceFromPaddleCenter <= paddle.radius) {
            // Check if approaching paddle (not moving away)
            val relativeVelocity = ballVelocity - paddle.velocity
            val approachSpeed = relativeVelocity.dot(paddle.normal)
            
            if (approachSpeed < 0) {  // Negative means approaching
                CollisionInfo.PaddleCollision(paddle.normal, abs(approachSpeed))
            } else {
                CollisionInfo.None
            }
        } else {
            CollisionInfo.None
        }
    }

    /**
     * Apply paddle impact to ball velocity.
     */
    private fun applyPaddleImpact(
        ballVelocity: Vector3,
        paddleVelocity: Vector3,
        paddleNormal: Vector3,
        ballMass: Float
    ): Vector3 {
        // Calculate transfer coefficient
        val k = 2.0f * PADDLE_MASS / (PADDLE_MASS + ballMass)

        // Relative velocity
        val relativeVelocity = paddleVelocity - ballVelocity

        // Impact strength (component in normal direction)
        val impactStrength = relativeVelocity.dot(paddleNormal)

        // Apply impact if paddle is moving toward ball
        return if (impactStrength > 0) {
            ballVelocity + paddleNormal * impactStrength * k
        } else {
            ballVelocity
        }
    }

    /**
     * Calculate time until next collision.
     */
    fun timeToNextCollision(
        ballState: SphereBallState,
        config: SphereBallConfig,
        paddleState: PaddleState
    ): Float {
        val timeToCage = timeToCollisionWithCage(
            ballState.position,
            ballState.velocity,
            config.cageRadius,
            config.ballRadius
        )

        val timeToPaddle = timeToCollisionWithPaddle(
            ballState.position,
            ballState.velocity,
            config.ballRadius,
            paddleState
        )

        return minOf(timeToCage, timeToPaddle)
    }

    /**
     * Calculate time to collision with cage.
     */
    private fun timeToCollisionWithCage(
        position: Vector3,
        velocity: Vector3,
        cageRadius: Float,
        ballRadius: Float
    ): Float {
        val effectiveRadius = cageRadius - ballRadius

        val a = velocity.dot(velocity)
        if (a < 0.001f) return Float.POSITIVE_INFINITY  // Ball not moving

        val b = 2.0f * position.dot(velocity)
        val c = position.dot(position) - effectiveRadius * effectiveRadius

        val discriminant = b * b - 4 * a * c

        if (discriminant < 0) return Float.POSITIVE_INFINITY

        val sqrtDisc = sqrt(discriminant)
        val t1 = (-b - sqrtDisc) / (2 * a)
        val t2 = (-b + sqrtDisc) / (2 * a)

        return when {
            t1 > 0 -> t1
            t2 > 0 -> t2
            else -> Float.POSITIVE_INFINITY
        }
    }

    /**
     * Calculate time to collision with paddle.
     */
    private fun timeToCollisionWithPaddle(
        ballPosition: Vector3,
        ballVelocity: Vector3,
        ballRadius: Float,
        paddle: PaddleState
    ): Float {
        val relativePosition = ballPosition - paddle.position
        val relativeVelocity = ballVelocity - paddle.velocity

        val vn = relativeVelocity.dot(paddle.normal)
        if (vn >= 0) return Float.POSITIVE_INFINITY  // Moving away

        val dn = relativePosition.dot(paddle.normal)
        val timeToPlane = -dn / vn

        if (timeToPlane < 0) return Float.POSITIVE_INFINITY

        // Calculate position at intersection
        val posAtImpact = ballPosition + ballVelocity * timeToPlane
        val paddlePosAtImpact = paddle.position + paddle.velocity * timeToPlane
        val distFromCenter = (posAtImpact - paddlePosAtImpact).length()

        return if (distFromCenter <= paddle.radius + ballRadius) {
            timeToPlane
        } else {
            Float.POSITIVE_INFINITY
        }
    }

    /**
     * Calculate vibration intensity based on collision speed.
     */
    fun calculateVibrationIntensity(collisionSpeed: Float): Float {
        // Normalize to 0-1 range (assume max speed of 10 m/s)
        return (collisionSpeed / 10f).coerceIn(0f, 1f)
    }
}

/**
 * Sealed class representing collision information.
 */
sealed class CollisionInfo {
    object None : CollisionInfo()

    data class CageCollision(
        val normal: Vector3,
        val impactSpeed: Float
    ) : CollisionInfo()

    data class PaddleCollision(
        val normal: Vector3,
        val impactSpeed: Float
    ) : CollisionInfo()
}

