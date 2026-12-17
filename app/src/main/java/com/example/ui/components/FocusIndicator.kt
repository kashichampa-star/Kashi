package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RealmeGold

@Composable
fun FocusIndicator(
    focusPoint: Offset?,
    modifier: Modifier = Modifier
) {
    if (focusPoint == null) return

    var triggered by remember(focusPoint) { mutableStateOf(false) }
    LaunchedEffect(focusPoint) {
        triggered = true
    }

    val scale by animateFloatAsState(
        targetValue = if (triggered) 1.0f else 1.4f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "focusScale"
    )

    Box(modifier = modifier.fillMaxSize()) {
        val sizePx = 64.dp
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (focusPoint.x - 32.dp.toPx()).toInt(),
                        (focusPoint.y - 32.dp.toPx()).toInt()
                    )
                }
                .size(sizePx)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = (size.minDimension / 2f) * scale
                val center = Offset(size.width / 2f, size.height / 2f)

                // Outer circle
                drawCircle(
                    color = RealmeGold,
                    radius = r,
                    center = center,
                    style = Stroke(width = 2.5f)
                )

                // Center dot
                drawCircle(
                    color = RealmeGold,
                    radius = 3f,
                    center = center
                )

                // Corner bracket ticks
                val tickLen = 8f
                // Top
                drawLine(RealmeGold, Offset(center.x, center.y - r), Offset(center.x, center.y - r + tickLen), strokeWidth = 2.5f)
                // Bottom
                drawLine(RealmeGold, Offset(center.x, center.y + r), Offset(center.x, center.y + r - tickLen), strokeWidth = 2.5f)
                // Left
                drawLine(RealmeGold, Offset(center.x - r, center.y), Offset(center.x - r + tickLen, center.y), strokeWidth = 2.5f)
                // Right
                drawLine(RealmeGold, Offset(center.x + r, center.y), Offset(center.x + r - tickLen, center.y), strokeWidth = 2.5f)
            }
        }
    }
}
