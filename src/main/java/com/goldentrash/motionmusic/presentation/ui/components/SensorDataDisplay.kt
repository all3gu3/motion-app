package com.goldentrash.motionmusic.presentation.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import com.goldentrash.motionmusic.R
import com.goldentrash.motionmusic.domain.model.AccelerometerData
import com.goldentrash.motionmusic.domain.model.GyroscopeData
import com.goldentrash.motionmusic.domain.model.ProximityData
import com.goldentrash.motionmusic.presentation.ui.theme.Starshine
import kotlin.math.abs

/**
 * Displays accelerometer sensor data in a formatted card.
 * 
 * @param data Accelerometer data to display, null if unavailable
 * @param isAvailable Whether the sensor is available on the device
 * @param xHistory Time series history for X axis
 * @param yHistory Time series history for Y axis
 * @param zHistory Time series history for Z axis
 * @param calibrationX Calibration offset for X axis
 * @param calibrationY Calibration offset for Y axis
 * @param calibrationZ Calibration offset for Z axis
 * @param onCalibrateClick Callback when calibration button is clicked
 */
@Composable
fun AccelerometerDisplay(
    data: AccelerometerData?,
    isAvailable: Boolean,
    xHistory: List<Float>,
    yHistory: List<Float>,
    zHistory: List<Float>,
    calibrationX: Float,
    calibrationY: Float,
    calibrationZ: Float,
    onCalibrateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SensorCard(
        title = "Accelerometer",
        isAvailable = isAvailable,
        modifier = modifier
    ) {
        if (data != null) {
            // SpaceTiler - 3D Phone Orientation Visualization
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Calibration Button
            SpaceTilerCalibrateButton(
                onClick = onCalibrateClick,
                // modifier = Modifier.end
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            SpaceTiler(
                accelX = data.x,
                accelY = data.y,
                accelZ = data.z,
                calibrationX = calibrationX,
                calibrationY = calibrationY,
                calibrationZ = calibrationZ,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Time Series - X, Y, Z over time
            Text(
                text = "Time Series",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF404258)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            // X Axis
            SensorAxisRow(label = "X", value = data.x, unit = "m/s²")
            Spacer(modifier = Modifier.height(4.dp))
            TimeTiler(
                values = xHistory,
                bottomValue = -10f,
                topValue = 10f,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Y Axis
            SensorAxisRow(label = "Y", value = data.y, unit = "m/s²")
            Spacer(modifier = Modifier.height(4.dp))
            TimeTiler(
                values = yHistory,
                bottomValue = -10f,
                topValue = 10f,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Z Axis
            SensorAxisRow(label = "Z", value = data.z, unit = "m/s²")
            Spacer(modifier = Modifier.height(4.dp))
            TimeTiler(
                values = zHistory,
                bottomValue = -10f,
                topValue = 10f,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Displays gyroscope sensor data in a formatted card.
 * 
 * @param data Gyroscope data to display, null if unavailable
 * @param isAvailable Whether the sensor is available on the device
 * @param xHistory Time series history for X axis
 * @param yHistory Time series history for Y axis
 * @param zHistory Time series history for Z axis
 */
@Composable
fun GyroscopeDisplay(
    data: GyroscopeData?,
    isAvailable: Boolean,
    xHistory: List<Float>,
    yHistory: List<Float>,
    zHistory: List<Float>,
    modifier: Modifier = Modifier
) {
    SensorCard(
        title = "Gyroscope",
        isAvailable = isAvailable,
        modifier = modifier
    ) {
        if (data != null) {
            // X Axis
            SensorAxisRow(label = "X", value = data.x, unit = "rad/s")
            Spacer(modifier = Modifier.height(4.dp))
            TimeTiler(
                values = xHistory,
                bottomValue = -10f,
                topValue = 10f,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Y Axis
            SensorAxisRow(label = "Y", value = data.y, unit = "rad/s")
            Spacer(modifier = Modifier.height(4.dp))
            TimeTiler(
                values = yHistory,
                bottomValue = -10f,
                topValue = 10f,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Z Axis
            SensorAxisRow(label = "Z", value = data.z, unit = "rad/s")
            Spacer(modifier = Modifier.height(4.dp))
            TimeTiler(
                values = zHistory,
                bottomValue = -10f,
                topValue = 10f,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Displays proximity sensor data in a formatted card with LED indicator.
 * 
 * @param data Proximity data to display, null if unavailable
 * @param isAvailable Whether the sensor is available on the device
 */
@Composable
fun ProximityDisplay(
    data: ProximityData?,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    SensorCard(
        title = "Proximity Sensor",
        isAvailable = isAvailable,
        modifier = modifier
    ) {
        if (data != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left side - Distance reading
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Distance:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF404258)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = String.format("%.2f cm", data.distance),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF474E68)  // Dark2
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Right side - LED indicator
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Status:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF404258)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LEDIndicator(
                        isActive = data.distance < 0.50f,
                        modifier = Modifier.size(80.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = if (data.distance < 0.50f) "Close" else "Far",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF6B728E)  // Dark4
                    )
                }
            }
        }
    }
}

/**
 * LED indicator that lights up green when active.
 */
@Composable
private fun LEDIndicator(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val dark1 = Color(0xFF404258)  // Dark1
    val aqua1 = Color(0xFFE8FFE8)  // Aqua1 background
    val greenOn = Color(0xFF89F8CE)  // CakeGreen
    val greenOff = Color(0xFF404258).copy(alpha = 0.3f)  // Dark grey off state
    
    // 3D inset container for glass screen effect (matches TimeTiler aesthetic)
    Box(
        modifier = modifier
    ) {
        // Outer shadow for depth (inset appearance)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .background(dark1)  // Dark1 background for depth
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF303030),  // Dark shadow (top-left - inset)
                            Color(0xFF707070)   // Light highlight (bottom-right - inset)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(2.dp)  // Space for inner shadow
        ) {
            // Inner glass screen
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(6.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF505050),  // Inner shadow (top-left)
                                Color(0xFFB0B0B0)   // Inner highlight (bottom-right)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        ),
                        shape = RoundedCornerShape(6.dp)
                    )
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val centerX = canvasWidth / 2f
                val centerY = canvasHeight / 2f
                
                // Draw background
                drawRect(
                    color = aqua1,
                    topLeft = Offset.Zero,
                    size = size
                )
                
                // Draw LED circle
                val ledRadius = (canvasWidth.coerceAtMost(canvasHeight) / 3f)
                drawCircle(
                    color = if (isActive) greenOn else greenOff,
                    radius = ledRadius,
                    center = Offset(centerX, centerY)
                )
                
                // Draw glow effect when active
                if (isActive) {
                    drawCircle(
                        color = greenOn.copy(alpha = 0.3f),
                        radius = ledRadius * 1.4f,
                        center = Offset(centerX, centerY)
                    )
                }
            }
        }
    }
}

/**
 * Card container for sensor data display with metal plaque and glass appearance.
 */
@Composable
private fun SensorCard(
    title: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
    ) {
        // Metal plaque base with thickness effect
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(20.dp),
                    spotColor = Color.Black.copy(alpha = 0.5f)
                )
                .clip(RoundedCornerShape(20.dp))
                .border(
                    width = 2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6B728E),  // Dark4 lighter edge (top)
                            Color(0xFF474E68),  // Dark2 middle
                            Color(0xFF404258)   // Dark1 darker edge (bottom)
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            // Star noise background image
            Image(
                painter = painterResource(id = R.drawable.starnoisetiny),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .matchParentSize(),
                contentScale = ContentScale.Crop,
                alpha = 1f
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Starshine.copy(alpha = 0.1F))
            ) {
                // Content on top of image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                    //.background(Starshine.copy(alpha = 0.2F))
                ) {
                    // White background behind glass
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(0.dp)
                    ) {
                        // Semi-transparent glass overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                /*.background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x99F5FAC7),  // CakeLemon glass with transparency (60%)
                                            Color(0x99F5FAC7)
                                        // Color(0x99DEC8ED)   // CakePink glass (60%)
                                        )
                                    )
                                )*/
                                .background(
                                    Starshine
                                )
                                .border(
                                    width = 2.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Gray.copy(alpha = 0.1f),  // Light edge (top)
                                            Color.Gray.copy(alpha = 0.6f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(16.dp)
                        ) {
                            Column {
                                // Glass highlight at top
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color.White.copy(alpha = 0.6f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Title with darkest gray
                                Text(
                                    text = title,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF404258),  // Dark1 for text
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                if (isAvailable) {
                                    content()
                                } else {
                                    Text(
                                        text = "Sensor unavailable",
                                        fontSize = 16.sp,
                                        color = Color(0xFFFF6B6B)  // Error red
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Calibration button for SpaceTiler.
 * Sets current phone position as neutral/zero position.
 */
@Composable
fun SpaceTilerCalibrateButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark1 = Color(0xFF404258)  // Darkest grey for text
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,  // Transparent button background
            contentColor = dark1  // Dark grey text
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(12.dp),
                spotColor = dark1.copy(alpha = 0.3f)
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF4E0),  // Starshine top (lighter)
                        Color(0xFFF5EDD6)   // Slightly darker bottom for depth
                    )
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 0.dp, vertical = 0.dp)
    ) {
        Text(
            text = "Calibrate Position",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Displays a single axis of sensor data.
 */
@Composable
private fun SensorAxisRow(
    label: String,
    value: Float,
    unit: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF404258)  // Dark1 for text
        )
        Text(
            text = String.format("%.4f %s", value, unit),
            fontSize = 18.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF404258)  // Dark1 for text
        )
    }
}

/**
 * Phone orientation display showing position relative to floor.
 * 
 * @param data Accelerometer data to determine orientation
 * @param isAvailable Whether the sensor is available
 */
@Composable
fun PhoneOrientationDisplay(
    data: AccelerometerData?,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    SensorCard(
        title = "Phone Orientation",
        isAvailable = isAvailable,
        modifier = modifier
    ) {
        if (data != null) {
            // Calculate inclination percentages (0-100%)
            val xInclination = (abs(data.x) / 10f * 100f).coerceIn(0f, 100f)
            val yInclination = (abs(data.y) / 10f * 100f).coerceIn(0f, 100f)
            val zInclination = (abs(data.z) / 10f * 100f).coerceIn(0f, 100f)
            
            // Determine dominant orientation
            val orientation = determineOrientation(data.x, data.y, data.z)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left side - Inclination percentages
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Inclination:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF404258)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    InclinationRow(label = "X", percentage = xInclination)
                    Spacer(modifier = Modifier.height(4.dp))
                    InclinationRow(label = "Y", percentage = yInclination)
                    Spacer(modifier = Modifier.height(4.dp))
                    InclinationRow(label = "Z", percentage = zInclination)
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Right side - Orientation icon
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Position:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF404258)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OrientationIcon(
                        orientation = orientation
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = when (orientation) {
                            PhoneOrientation.FLAT -> "Flat"
                            PhoneOrientation.VERTICAL -> "Vertical"
                            PhoneOrientation.HORIZONTAL -> "Horizontal"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF6B728E)  // Dark4
                    )
                }
            }
        }
    }
}

/**
 * Phone orientation states.
 */
private enum class PhoneOrientation {
    FLAT,       // Laying flat on table
    VERTICAL,   // Standing up vertically (portrait)
    HORIZONTAL  // Standing up horizontally (landscape)
}

/**
 * Determines the dominant phone orientation based on accelerometer data.
 */
private fun determineOrientation(x: Float, y: Float, z: Float): PhoneOrientation {
    val absX = abs(x)
    val absY = abs(y)
    val absZ = abs(z)
    
    // Find the axis with the strongest acceleration (closest to gravity ~9.8 m/s²)
    return when {
        absZ >= absX && absZ >= absY -> PhoneOrientation.FLAT
        absY >= absX && absY >= absZ -> PhoneOrientation.VERTICAL
        else -> PhoneOrientation.HORIZONTAL
    }
}

/**
 * Displays a single inclination percentage row.
 */
@Composable
private fun InclinationRow(
    label: String,
    percentage: Float
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF474E68)  // Dark2
        )
        Text(
            text = String.format("%.0f%%", percentage),
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF474E68)  // Dark2
        )
    }
}

/**
 * Draws the phone orientation icon with 3D inset glass container aesthetic.
 * Shows a thin dark grey rectangle representing the phone in different orientations.
 */
@Composable
private fun OrientationIcon(
    orientation: PhoneOrientation,
    modifier: Modifier = Modifier
) {
    val dark1 = Color(0xFF404258)  // Dark1 for phone rectangle
    val aqua1 = Color(0xFFE8FFE8)  // Aqua1 background
    
    // 3D inset container for glass screen effect (matches TimeTiler aesthetic)
    Box(
        modifier = modifier
    ) {
        // Outer shadow for depth (inset appearance)
        Box(
            modifier = Modifier
                .size(80.dp)  // Smaller container
                .clip(RoundedCornerShape(8.dp))
                .background(dark1)  // Dark1 background for depth
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF303030),  // Dark shadow (top-left - inset)
                            Color(0xFF707070)   // Light highlight (bottom-right - inset)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(2.dp)  // Space for inner shadow
        ) {
            // Inner glass screen
            Canvas(
                modifier = Modifier
                    .size(76.dp)  // Smaller canvas
                    .clip(RoundedCornerShape(6.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF505050),  // Inner shadow (top-left)
                                Color(0xFFB0B0B0)   // Inner highlight (bottom-right)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        ),
                        shape = RoundedCornerShape(6.dp)
                    )
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val centerX = canvasWidth / 2f
                val centerY = canvasHeight / 2f
                
                // Draw background
                drawRect(
                    color = aqua1,
                    topLeft = Offset.Zero,
                    size = size
                )
                
                when (orientation) {
                    PhoneOrientation.FLAT -> {
                        // Horizontal thin rectangle in the middle (view from above)
                        val rectWidth = canvasWidth * 0.5f
                        val rectHeight = canvasHeight * 0.08f  // Thinner
                        val left = centerX - rectWidth / 2f
                        val top = centerY - rectHeight / 2f
                        
                        // Dark grey fill (no border)
                        drawRect(
                            color = dark1,
                            topLeft = Offset(left, top),
                            size = Size(rectWidth, rectHeight)
                        )
                    }
                    
                    PhoneOrientation.VERTICAL -> {
                        // Vertical thin rectangle (portrait orientation)
                        val rectWidth = canvasWidth * 0.15f  // Thinner width
                        val rectHeight = canvasHeight * 0.6f
                        val left = centerX - rectWidth / 2f
                        val top = centerY - rectHeight / 2f
                        
                        // Dark grey fill (no border)
                        drawRect(
                            color = dark1,
                            topLeft = Offset(left, top),
                            size = Size(rectWidth, rectHeight)
                        )
                    }
                    
                    PhoneOrientation.HORIZONTAL -> {
                        // Horizontal thin rectangle (landscape orientation)
                        val rectWidth = canvasWidth * 0.6f
                        val rectHeight = canvasHeight * 0.15f  // Thinner height
                        val left = centerX - rectWidth / 2f
                        val top = centerY - rectHeight / 2f
                        
                        // Dark grey fill (no border)
                        drawRect(
                            color = dark1,
                            topLeft = Offset(left, top),
                            size = Size(rectWidth, rectHeight)
                        )
                    }
                }
            }
        }
    }
}

