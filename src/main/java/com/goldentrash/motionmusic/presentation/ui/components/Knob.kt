package com.goldentrash.motionmusic.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * A circular knob control component for adjusting values.
 * 
 * This composable follows the Single Responsibility Principle by focusing
 * solely on rendering and handling interactions for a rotary knob control.
 * 
 * @param value Current value (0.0 to 1.0)
 * @param onValueChange Callback when value changes
 * @param minValue Minimum value that can be set
 * @param maxValue Maximum value that can be set
 * @param size Size of the knob
 * @param modifier Modifier for the knob
 */
@Composable
fun Knob(
    value: Float,
    onValueChange: (Float) -> Unit,
    minValue: Float,
    maxValue: Float,
    knobSize: Dp = 200.dp,
    modifier: Modifier = Modifier
) {
    var angle by remember { mutableFloatStateOf(valueToAngle(value, minValue, maxValue)) }
    
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier.size(knobSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(knobSize)
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val center = Offset(this.size.width / 2f, this.size.height / 2f)
                        val touchPoint = change.position
                        
                        // Calculate angle from center to touch point
                        val deltaX = touchPoint.x - center.x
                        val deltaY = touchPoint.y - center.y
                        val newAngle = (atan2(deltaY, deltaX) * 180 / Math.PI).toFloat() + 90f
                        
                        // Normalize angle to 0-360
                        val normalizedAngle = (newAngle + 360) % 360
                        
                        // Map angle to value (270 degrees of rotation, starting from bottom)
                        val minAngle = 135f
                        val maxAngle = 405f
                        val clampedAngle = when {
                            normalizedAngle < minAngle && normalizedAngle > 90 -> minAngle
                            normalizedAngle > 45 && normalizedAngle < minAngle -> maxAngle
                            normalizedAngle <= 45 -> normalizedAngle + 360
                            else -> normalizedAngle
                        }.coerceIn(minAngle, maxAngle)
                        
                        angle = clampedAngle
                        
                        // Convert angle to value
                        val normalizedValue = (clampedAngle - minAngle) / (maxAngle - minAngle)
                        val newValue = minValue + normalizedValue * (maxValue - minValue)
                        onValueChange(newValue.coerceIn(minValue, maxValue))
                    }
                }
        ) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val radius = size.minDimension / 2 * 0.8f
            
            // Draw background circle
            drawCircle(
                color = surfaceVariant,
                radius = radius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 20f)
            )
            
            // Draw progress arc
            val sweepAngle = ((value - minValue) / (maxValue - minValue)) * 270f
            drawArc(
                color = primaryColor,
                startAngle = 135f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = 20f, cap = StrokeCap.Round),
                topLeft = Offset(centerX - radius, centerY - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
            )
            
            // Draw indicator line
            val indicatorAngle = Math.toRadians((135 + sweepAngle).toDouble())
            val indicatorLength = radius * 0.7f
            val indicatorX = centerX + cos(indicatorAngle).toFloat() * indicatorLength
            val indicatorY = centerY + sin(indicatorAngle).toFloat() * indicatorLength
            
            drawLine(
                color = onSurface,
                start = Offset(centerX, centerY),
                end = Offset(indicatorX, indicatorY),
                strokeWidth = 8f,
                cap = StrokeCap.Round
            )
            
            // Draw center circle
            drawCircle(
                color = onSurface,
                radius = 15f,
                center = Offset(centerX, centerY)
            )
        }
        
        // Display current value
        Text(
            text = String.format("%.2fs", value),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Convert a value to an angle for the knob.
 */
private fun valueToAngle(value: Float, minValue: Float, maxValue: Float): Float {
    val normalizedValue = (value - minValue) / (maxValue - minValue)
    return 135f + normalizedValue * 270f
}

