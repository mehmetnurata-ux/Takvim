package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Composable
fun SnapSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    snapPoint: Float? = null,
    snapThresholdFraction: Float = 0.035f,
    thumbColor: Color,
    activeTrackColor: Color,
    inactiveTrackColor: Color = activeTrackColor.copy(alpha = 0.18f),
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val start = valueRange.start
    val end = valueRange.endInclusive
    val span = (end - start).coerceAtLeast(0.0001f)
    var wasSnapped by remember { mutableFloatStateOf(Float.NaN) }

    fun mapOffsetToValue(xPx: Float, widthPx: Float, thumbRadiusPx: Float): Float {
        val usableWidth = (widthPx - thumbRadiusPx * 2f).coerceAtLeast(1f)
        val fraction = ((xPx - thumbRadiusPx) / usableWidth).coerceIn(0f, 1f)
        var raw = start + fraction * span
        if (snapPoint != null && snapPoint in start..end) {
            val snapFraction = (snapPoint - start) / span
            if (abs(fraction - snapFraction) <= snapThresholdFraction) {
                raw = snapPoint
                if (wasSnapped != snapPoint) {
                    wasSnapped = snapPoint
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            } else {
                wasSnapped = Float.NaN
            }
        }
        return raw.coerceIn(start, end)
    }

    val density = LocalDensity.current
    val thumbRadiusPx = with(density) { 9.dp.toPx() }
    val trackHeightPx = with(density) { 4.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp),
        contentAlignment = Alignment.Center
    ) {
        val fraction = ((value - start) / span).coerceIn(0f, 1f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .pointerInput(start, end, snapPoint) {
                    detectTapGestures { offset ->
                        currentOnValueChange(mapOffsetToValue(offset.x, size.width.toFloat(), thumbRadiusPx))
                    }
                }
                .pointerInput(start, end, snapPoint) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            currentOnValueChange(mapOffsetToValue(offset.x, size.width.toFloat(), thumbRadiusPx))
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            currentOnValueChange(mapOffsetToValue(change.position.x, size.width.toFloat(), thumbRadiusPx))
                        }
                    )
                }
        ) {
            val usableW = (size.width - thumbRadiusPx * 2f).coerceAtLeast(1f)
            val centerY = size.height / 2f
            val thumbX = thumbRadiusPx + usableW * fraction

            drawRoundRect(
                color = inactiveTrackColor,
                topLeft = Offset(thumbRadiusPx, centerY - trackHeightPx / 2f),
                size = Size(usableW, trackHeightPx),
                cornerRadius = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)
            )
            drawRoundRect(
                color = activeTrackColor,
                topLeft = Offset(thumbRadiusPx, centerY - trackHeightPx / 2f),
                size = Size((thumbX - thumbRadiusPx).coerceAtLeast(0f), trackHeightPx),
                cornerRadius = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)
            )

            if (snapPoint != null && snapPoint in start..end) {
                val snapF = ((snapPoint - start) / span).coerceIn(0f, 1f)
                val snapX = thumbRadiusPx + usableW * snapF
                drawCircle(
                    color = thumbColor.copy(alpha = 0.55f),
                    radius = trackHeightPx * 0.72f,
                    center = Offset(snapX, centerY)
                )
            }

            drawCircle(
                color = Color.White,
                radius = thumbRadiusPx + 1.5f,
                center = Offset(thumbX, centerY)
            )
            drawCircle(
                color = thumbColor,
                radius = thumbRadiusPx,
                center = Offset(thumbX, centerY)
            )
        }
    }
}
