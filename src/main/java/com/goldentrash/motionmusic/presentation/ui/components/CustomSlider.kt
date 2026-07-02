package com.goldentrash.motionmusic.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Custom slider component with label and value display.
 * Features a 3D grey scale design matching the text colors.
 * 
 * @param value Current value
 * @param minValue Minimum value
 * @param maxValue Maximum value
 * @param step Value step increment
 * @param onValueChange Callback when value changes
 * @param label Label to display above slider
 * @param unit Unit string (e.g., "m", "kg")
 * @param modifier Modifier for styling
 */
@Composable
fun CustomSlider(
    value: Float,
    minValue: Float,
    maxValue: Float,
    step: Float,
    onValueChange: (Float) -> Unit,
    label: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    // Grey scale colors matching text
    val dark1 = Color(0xFF404258)  // Darkest grey - for thumb
    val dark2 = Color(0xFF474E68)  // Dark grey
    val dark3 = Color(0xFF50577A)  // Medium-dark grey
    val dark4 = Color(0xFF6B728E)  // Medium grey - for inactive track
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Label
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = dark1,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Value display
        Text(
            text = String.format("%.2f %s", value, unit),
            style = MaterialTheme.typography.bodySmall,
            color = dark2,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 3D slider container
        Box(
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
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            // Slider with 3D grey scale styling
            Slider(
                value = value,
                onValueChange = { newValue ->
                    // Round to nearest step
                    val steppedValue = (newValue / step).roundToInt() * step
                    onValueChange(steppedValue.coerceIn(minValue, maxValue))
                },
                valueRange = minValue..maxValue,
                steps = ((maxValue - minValue) / step).toInt() - 1,
                colors = SliderDefaults.colors(
                    thumbColor = dark1,  // Darkest grey thumb
                    activeTrackColor = dark2,  // Dark grey active track
                    inactiveTrackColor = dark4.copy(alpha = 0.4f),  // Medium grey inactive track
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent,
                    disabledThumbColor = dark3,
                    disabledActiveTrackColor = dark3,
                    disabledInactiveTrackColor = dark4.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}



