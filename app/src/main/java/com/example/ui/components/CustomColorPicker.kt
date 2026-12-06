package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple
import kotlin.math.roundToInt

@Composable
fun CustomHsvColorPicker(
    selectedHex: String,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialHsv = remember(selectedHex) {
        val hsv = FloatArray(3)
        val parsed = runCatching { AndroidColor.parseColor(selectedHex) }.getOrElse { AndroidColor.parseColor("#A88BFF") }
        AndroidColor.colorToHSV(parsed, hsv)
        hsv
    }

    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }

    LaunchedEffect(selectedHex) {
        val hsv = FloatArray(3)
        val parsed = runCatching { AndroidColor.parseColor(selectedHex) }.getOrNull()
        if (parsed != null) {
            AndroidColor.colorToHSV(parsed, hsv)
            hue = hsv[0]
            sat = hsv[1]
            value = hsv[2]
        }
    }

    fun emitColor(h: Float, s: Float, v: Float) {
        val cInt = AndroidColor.HSVToColor(floatArrayOf(h, s, v))
        val hex = String.format("#%06X", 0xFFFFFF and cInt)
        onColorSelected(hex)
    }

    val currentColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
    val currentHex = String.format("#%06X", 0xFFFFFF and AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Preview Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(currentColor)
                        .border(1.5.dp, PureWhite.copy(alpha = 0.7f), CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Custom Color Picker", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    Text(currentHex, style = MaterialTheme.typography.labelMedium, color = LavenderGlow)
                }
            }
        }

        // Saturation & Value 2D Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, GlassBorderBright, RoundedCornerShape(16.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(hue) {
                        detectTapGestures { pos ->
                            val s = (pos.x / size.width).coerceIn(0f, 1f)
                            val v = (1f - pos.y / size.height).coerceIn(0.05f, 1f)
                            sat = s
                            value = v
                            emitColor(hue, s, v)
                        }
                    }
                    .pointerInput(hue) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val s = (change.position.x / size.width).coerceIn(0f, 1f)
                            val v = (1f - change.position.y / size.height).coerceIn(0.05f, 1f)
                            sat = s
                            value = v
                            emitColor(hue, s, v)
                        }
                    }
            ) {
                val hueColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                drawRect(brush = Brush.horizontalGradient(listOf(Color.White, hueColor)))
                drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))

                val cx = sat * size.width
                val cy = (1f - value) * size.height
                drawCircle(
                    color = Color.White,
                    radius = 9.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }

        // Hue Spectrum Bar
        Column {
            Text("Hue (${hue.roundToInt()}°)", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .border(1.dp, GlassBorderBright, RoundedCornerShape(13.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(sat, value) {
                            detectTapGestures { pos ->
                                val h = ((pos.x / size.width) * 360f).coerceIn(0f, 360f)
                                hue = h
                                emitColor(h, sat, value)
                            }
                        }
                        .pointerInput(sat, value) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val h = ((change.position.x / size.width) * 360f).coerceIn(0f, 360f)
                                hue = h
                                emitColor(h, sat, value)
                            }
                        }
                ) {
                    val rainbow = listOf(
                        Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                    )
                    drawRect(brush = Brush.horizontalGradient(rainbow))
                    val hx = (hue / 360f) * size.width
                    drawCircle(
                        color = Color.White,
                        radius = 8.dp.toPx(),
                        center = Offset(hx, size.height / 2f),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            }
        }

        // Brightness Slider
        Column {
            Text("Brightness (${(value * 100).roundToInt()}%)", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
            Slider(
                value = value,
                onValueChange = { v ->
                    value = v
                    emitColor(hue, sat, v)
                },
                valueRange = 0.08f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = SoftPurple,
                    activeTrackColor = SoftPurple,
                    inactiveTrackColor = PureWhite.copy(alpha = 0.16f)
                )
            )
        }
    }
}

@Composable
fun ColorSwatchRow(
    colors: List<String>,
    selectedHex: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        colors.forEach { hex ->
            val isSelected = hex.equals(selectedHex, ignoreCase = true)
            val color = runCatching { Color(AndroidColor.parseColor(hex)) }.getOrElse { SoftPurple }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) PureWhite else GlassBorderBright,
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            )
        }
    }
}
