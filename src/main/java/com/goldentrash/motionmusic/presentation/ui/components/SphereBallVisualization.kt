package com.goldentrash.motionmusic.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.goldentrash.motionmusic.domain.model.SphereBallState
import com.goldentrash.motionmusic.domain.model.Vector3
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visualization of the sphere ball and cage from a 2D perspective.
 * Shows XY plane (front view) with glass-like appearance.
 * 
 * @param ballState Current ball state
 * @param cageRadius Radius of the cage in meters
 * @param ballRadius Radius of the ball in meters
 * @param paddlePosition Position of the paddle
 * @param paddleRadius Radius of the paddle
 * @param modifier Modifier for styling
 */
@Composable
fun SphereBallVisualization(
    ballState: SphereBallState,
    cageRadius: Float,
    ballRadius: Float,
    paddlePosition: Vector3,
    paddleRadius: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)  // Made smaller
            .padding(horizontal = 16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                /*.shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(24.dp),
                    spotColor = Color.Black.copy(alpha = 0.4f)
                ) */
                .clip(RoundedCornerShape(24.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x99E8FFE8),  // Aqua1 glass with transparency (60%)
                            Color(0x99A6FFF2)   // Aqua2 glass (60%)
                        )
                    )
                )
        ) {
            val cornerRadius = 24.dp.toPx()
            
            // Draw glass effect - thick borders with gradient
            // Top edge highlight (light catching)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.6f),
                        Color.White.copy(alpha = 0.1f)
                    ),
                    startY = 0f,
                    endY = size.height * 0.15f
                ),
                topLeft = Offset(0f, 0f),
                size = Size(size.width, size.height * 0.15f)
            )
            
            // Bottom edge shadow
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x40000000)  // Subtle shadow
                    ),
                    startY = size.height * 0.85f,
                    endY = size.height
                ),
                topLeft = Offset(0f, size.height * 0.85f),
                size = Size(size.width, size.height * 0.15f)
            )
            
            // Left edge glass thickness
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x60FFFFFF),
                        Color(0x20FFFFFF),
                        Color.Transparent
                    ),
                    startX = 0f,
                    endX = 20.dp.toPx()
                ),
                topLeft = Offset(0f, 0f),
                size = Size(20.dp.toPx(), size.height)
            )
            
            // Right edge glass thickness
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x20FFFFFF),
                        Color(0x60FFFFFF)
                    ),
                    startX = size.width - 20.dp.toPx(),
                    endX = size.width
                ),
                topLeft = Offset(size.width - 20.dp.toPx(), 0f),
                size = Size(20.dp.toPx(), size.height)
            )
            
            // Glass border outline
            drawRoundRect(
                color = Color.White.copy(alpha = 0.4f),
                topLeft = Offset(0f, 0f),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(cornerRadius),
                style = Stroke(width = 3.dp.toPx())
            )
            
            // Inner darker border for depth
            drawRoundRect(
                color = Color(0x40000000),
                topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
                cornerRadius = CornerRadius(cornerRadius - 2.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
            
            // Physics visualization content
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val scale = (size.minDimension / 2f) / cageRadius * 0.75f  // Slightly smaller scale

            // Draw cage boundary (circle in 2D)
            drawCircle(
                color = Color(0xFF2FE1D6).copy(alpha = 0.7f),  // Surface3 for cage
                radius = cageRadius * scale,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2.5.dp.toPx())
            )

            // Draw cage grid lines
            for (i in 1..3) {
                val radius = cageRadius * scale * (i / 4f)
                drawCircle(
                    color = Color(0xFF38C6BD).copy(alpha = 0.3f),  // Surface4
                    radius = radius,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Draw axes
            drawLine(
                color = Color(0xFF38C6BD).copy(alpha = 0.4f),  // Surface4
                start = Offset(centerX - cageRadius * scale, centerY),
                end = Offset(centerX + cageRadius * scale, centerY),
                strokeWidth = 1.5.dp.toPx()
            )
            drawLine(
                color = Color(0xFF38C6BD).copy(alpha = 0.4f),  // Surface4
                start = Offset(centerX, centerY - cageRadius * scale),
                end = Offset(centerX, centerY + cageRadius * scale),
                strokeWidth = 1.5.dp.toPx()
            )

            // Draw paddle (only if not too far in Z)
            if (abs(paddlePosition.z) < cageRadius) {
                val paddleX = centerX + paddlePosition.x * scale
                val paddleY = centerY - paddlePosition.y * scale  // Y is inverted in screen coords
                
                drawCircle(
                    color = Color(0xFF74F9FF).copy(alpha = 0.6f),  // Aqua3 for paddle
                    radius = paddleRadius * scale,
                    center = Offset(paddleX, paddleY),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // Draw ball (if active)
            if (ballState.isActive) {
                val ballX = centerX + ballState.position.x * scale
                val ballY = centerY - ballState.position.y * scale  // Y is inverted

                // Draw ball shadow/depth indicator based on Z position
                val depthAlpha = (1f - abs(ballState.position.z) / cageRadius).coerceIn(0.4f, 1f)
                val ballColor = Color(0xFFCC99F9).copy(alpha = depthAlpha * 0.9f)  // CakePurple ball

                // Draw ball with gradient for 3D effect
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ballColor.copy(alpha = depthAlpha),
                            ballColor.copy(alpha = depthAlpha * 0.7f)
                        ),
                        center = Offset(ballX - ballRadius * scale * 0.3f, ballY - ballRadius * scale * 0.3f)
                    ),
                    radius = ballRadius * scale,
                    center = Offset(ballX, ballY)
                )

                // Draw ball outline
                drawCircle(
                    color = Color(0xFF474E68).copy(alpha = depthAlpha),  // Dark2 outline
                    radius = ballRadius * scale,
                    center = Offset(ballX, ballY),
                    style = Stroke(width = 2.5.dp.toPx())
                )

                // Draw velocity indicator
                val velocityScale = 0.5f
                val velocityEndX = ballX + ballState.velocity.x * scale * velocityScale
                val velocityEndY = ballY - ballState.velocity.y * scale * velocityScale

                drawLine(
                    color = Color(0xFFFFFB97).copy(alpha = depthAlpha * 0.9f),  // Surface1 (yellow) arrow
                    start = Offset(ballX, ballY),
                    end = Offset(velocityEndX, velocityEndY),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * 3D-like visualization of the sphere ball and cage.
 * Shows a perspective view with depth.
 * 
 * @param ballState Current ball state
 * @param cageRadius Radius of the cage in meters
 * @param ballRadius Radius of the ball in meters
 * @param modifier Modifier for styling
 */
@Composable
fun SphereCage3DVisualization(
    ballState: SphereBallState,
    cageRadius: Float,
    ballRadius: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val scale = (size.minDimension / 2f) / cageRadius * 0.85f

        // Draw cage wireframe (circles at different angles)
        for (angle in 0..180 step 30) {
            val angleRad = angle * Math.PI / 180.0
            val ellipseWidth = cageRadius * scale * 2f
            val ellipseHeight = cageRadius * scale * 2f * cos(angleRad).toFloat()

            if (ellipseHeight.toInt() != 0) {
                drawOval(
                    color = Color.Gray.copy(alpha = 0.3f),
                    topLeft = Offset(
                        centerX - ellipseWidth / 2f,
                        centerY - abs(ellipseHeight) / 2f
                    ),
                    size = androidx.compose.ui.geometry.Size(ellipseWidth, abs(ellipseHeight)),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        // Draw main cage circle
        drawCircle(
            color = Color.Gray,
            radius = cageRadius * scale,
            center = Offset(centerX, centerY),
            style = Stroke(width = 2.dp.toPx())
        )

        // Draw ball (if active)
        if (ballState.isActive) {
            // Calculate 2D position with perspective
            val perspective = 1f - (ballState.position.z / (cageRadius * 2f))
            val projectedScale = scale * perspective.coerceIn(0.5f, 1.5f)

            val ballX = centerX + ballState.position.x * projectedScale
            val ballY = centerY - ballState.position.y * projectedScale

            // Size based on depth
            val ballSize = ballRadius * projectedScale

            // Draw ball with depth shading
            drawCircle(
                color = Color.Red,
                radius = ballSize,
                center = Offset(ballX, ballY)
            )

            drawCircle(
                color = Color.Black,
                radius = ballSize,
                center = Offset(ballX, ballY),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

