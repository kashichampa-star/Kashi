package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CameraFilter
import com.example.model.CameraMode
import com.example.ui.theme.RealmeGold
import com.example.ui.theme.RealmeGoldMetallic

@Composable
fun SimulatedViewfinder(
    currentMode: CameraMode,
    currentZoom: Float,
    activeFilter: CameraFilter,
    onTap: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "simulatedViewfinder")
    val ambientPulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientPulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onTap(offset)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Dynamic background gradient based on mode
            val skyColors = when (currentMode) {
                CameraMode.NIGHT -> listOf(
                    Color(0xFF0D1B2A),
                    Color(0xFF1B263B),
                    Color(0xFF04080F)
                )
                CameraMode.PORTRAIT -> listOf(
                    Color(0xFFE0A96D),
                    Color(0xFFC38D9E),
                    Color(0xFF413C58)
                )
                CameraMode.STREET -> listOf(
                    Color(0xFF6B7280),
                    Color(0xFF374151),
                    Color(0xFF111827)
                )
                CameraMode.HI_RES -> listOf(
                    Color(0xFF0077B6),
                    Color(0xFF023E8A),
                    Color(0xFF03045E)
                )
                else -> listOf(
                    Color(0xFF1D3557),
                    Color(0xFF457B9D),
                    Color(0xFF1D2D44)
                )
            }

            drawRect(
                brush = Brush.verticalGradient(skyColors)
            )

            // 2. Simulated architectural skyline / depth layers
            val horizon = h * 0.65f
            drawRect(
                color = when (currentMode) {
                    CameraMode.NIGHT -> Color(0xFF050811)
                    CameraMode.PORTRAIT -> Color(0xFF281C2B)
                    else -> Color(0xFF0E131F)
                },
                topLeft = Offset(0f, horizon),
                size = androidx.compose.ui.geometry.Size(w, h - horizon)
            )

            // Draw modern architecture blocks
            val bldgColor = Color(0x30FFFFFF)
            val numBuildings = 8
            val bldgWidth = w / numBuildings
            for (i in 0 until numBuildings) {
                val bldgH = (120f + (i * 37) % 180) * currentZoom.coerceIn(0.6f, 2.5f)
                drawRect(
                    color = bldgColor,
                    topLeft = Offset(i * bldgWidth + 6f, horizon - bldgH),
                    size = androidx.compose.ui.geometry.Size(bldgWidth - 12f, bldgH)
                )
            }

            // 3. Central luxury watch dial / camera optical center
            val opticalCenter = Offset(w / 2f, h * 0.45f)
            val dialRadius = 140f * currentZoom.coerceIn(0.6f, 3.5f) * ambientPulse

            // Fluted bezel ring simulation
            drawCircle(
                color = RealmeGoldMetallic.copy(alpha = 0.45f),
                radius = dialRadius,
                center = opticalCenter,
                style = Stroke(width = 3.5f)
            )
            drawCircle(
                color = RealmeGold.copy(alpha = 0.25f),
                radius = dialRadius * 0.85f,
                center = opticalCenter,
                style = Stroke(width = 1.5f)
            )

            // Optical center crosshair
            val crosshairLen = 14f
            drawLine(RealmeGold.copy(alpha = 0.7f), Offset(opticalCenter.x - crosshairLen, opticalCenter.y), Offset(opticalCenter.x + crosshairLen, opticalCenter.y), strokeWidth = 2f)
            drawLine(RealmeGold.copy(alpha = 0.7f), Offset(opticalCenter.x, opticalCenter.y - crosshairLen), Offset(opticalCenter.x, opticalCenter.y + crosshairLen), strokeWidth = 2f)

            // Filter tint overlay
            if (activeFilter != CameraFilter.NONE) {
                val filterColor = when (activeFilter) {
                    CameraFilter.STREET -> Color(0x22FFA500)
                    CameraFilter.CINEMATIC -> Color(0x2200FFFF)
                    CameraFilter.VINTAGE_GOLD -> Color(0x33FFC915)
                    CameraFilter.FILM_BW -> Color(0x33000000)
                    CameraFilter.NIGHT_CITY -> Color(0x2600E5FF)
                    else -> Color.Transparent
                }
                drawRect(color = filterColor)
            }
        }

        // Live telemetry HUD in the corner
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${currentMode.badge} · ${currentMode.focalLengthInfo}",
                color = RealmeGold,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        // OIS Indicator in top-right
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "OIS READY",
                color = Color(0xFF4ADE80),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
