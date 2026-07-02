package com.goldentrash.motionmusic.domain.model

import kotlin.math.sqrt

/**
 * 3D Vector class for physics calculations.
 */
data class Vector3(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
) {
    /**
     * Calculate the length (magnitude) of the vector.
     */
    fun length(): Float = sqrt(x * x + y * y + z * z)

    /**
     * Get normalized (unit) vector.
     */
    fun normalized(): Vector3 {
        val len = length()
        return if (len > 0f) Vector3(x / len, y / len, z / len) else this
    }

    /**
     * Dot product with another vector.
     */
    fun dot(other: Vector3): Float = x * other.x + y * other.y + z * other.z

    /**
     * Cross product with another vector.
     */
    fun cross(other: Vector3): Vector3 = Vector3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )

    /**
     * Reflect vector around a normal with coefficient of restitution.
     */
    fun reflect(normal: Vector3, restitution: Float): Vector3 {
        val normalComponent = this.dot(normal)
        return this - normal * ((1 + restitution) * normalComponent)
    }

    // Operator overloads
    operator fun plus(other: Vector3) = Vector3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vector3) = Vector3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vector3(x * scalar, y * scalar, z * scalar)
    operator fun div(scalar: Float) = Vector3(x / scalar, y / scalar, z / scalar)
    operator fun unaryMinus() = Vector3(-x, -y, -z)

    companion object {
        val ZERO = Vector3(0f, 0f, 0f)
        val UP = Vector3(0f, 1f, 0f)
        val RIGHT = Vector3(1f, 0f, 0f)
        val FORWARD = Vector3(0f, 0f, 1f)
    }
}

