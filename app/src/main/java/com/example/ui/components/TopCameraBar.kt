package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FlashMode
import com.example.model.TimerMode
import com.example.ui.theme.CameraOverlayDark
import com.example.ui.theme.RealmeGold
import com.example.ui.theme.RealmeGoldDark
import com.example.ui.theme.RealmeGoldMetallic
import com.example.ui.theme.SubmarineBlue

@Composable
fun TopCameraBar(
    flashMode: FlashMode,
    gridEnabled: Boolean,
    timerMode: TimerMode,
    watermarkEnabled: Boolean,
    activeFilterTitle: String,
    onFlashClick: () -> Unit,
    onGridClick: () -> Unit,
    onTimerClick: () -> Unit,
    onFilterClick: () -> Unit,
    onWatermarkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(CameraOverlayDark)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Flash Toggle
            IconButton(
                onClick = onFlashClick,
                modifier = Modifier
                    .testTag("flash_toggle_button")
            ) {
                val icon = when (flashMode) {
                    FlashMode.OFF -> Icons.Default.FlashOff
                    FlashMode.ON -> Icons.Default.FlashOn
                    FlashMode.AUTO -> Icons.Default.FlashAuto
                }
                val iconTint = if (flashMode != FlashMode.OFF) RealmeGold else Color.White
                Icon(
                    imageVector = icon,
                    contentDescription = "Flash ${flashMode.label}",
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Grid Toggle
            IconButton(
                onClick = onGridClick,
                modifier = Modifier.testTag("grid_toggle_button")
            ) {
                Icon(
                    imageVector = Icons.Default.GridOn,
                    contentDescription = "Toggle Grid",
                    tint = if (gridEnabled) RealmeGold else Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(22.dp)
                )
            }

            // Luxury Realme 12 Pro Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(RealmeGold)
                    .border(1.dp, RealmeGoldDark, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "REALME 12 PRO CAM",
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp
                )
            }

            // Timer Toggle
            IconButton(
                onClick = onTimerClick,
                modifier = Modifier.testTag("timer_toggle_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Timer ${timerMode.label}",
                        tint = if (timerMode != TimerMode.OFF) RealmeGold else Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                    if (timerMode != TimerMode.OFF) {
                        Text(
                            text = timerMode.label,
                            color = RealmeGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    }
                }
            }

            // Filter Drawer Button
            IconButton(
                onClick = onFilterClick,
                modifier = Modifier.testTag("filter_drawer_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoFixHigh,
                    contentDescription = "Filters: $activeFilterTitle",
                    tint = if (activeFilterTitle != "Original") RealmeGold else Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Watermark Toggle Quick Button
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (watermarkEnabled) SubmarineBlue else Color.Transparent)
                    .border(
                        1.dp,
                        if (watermarkEnabled) RealmeGold else Color.White.copy(alpha = 0.4f),
                        CircleShape
                    )
                    .clickable { onWatermarkClick() }
                    .padding(horizontal = 7.dp, vertical = 4.dp)
                    .testTag("watermark_toggle_button")
            ) {
                Text(
                    text = "WM",
                    color = if (watermarkEnabled) RealmeGold else Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
