package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ProSettings
import com.example.ui.theme.RealmeGold
import com.example.ui.theme.SubmarineBlue

@Composable
fun ProControlsBar(
    settings: ProSettings,
    onSettingsChanged: (ProSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.7f))
            .border(1.dp, Color(0xFF2E3444), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ISO
            ProItem(
                label = "ISO",
                value = settings.iso.toString(),
                onClick = {
                    val isos = listOf(100, 200, 400, 800, 1600, 3200)
                    val next = isos[(isos.indexOf(settings.iso) + 1) % isos.size]
                    onSettingsChanged(settings.copy(iso = next))
                }
            )

            // EV
            ProItem(
                label = "EV",
                value = if (settings.ev >= 0) "+${settings.ev}" else "${settings.ev}",
                onClick = {
                    val evs = listOf(-2.0f, -1.0f, 0.0f, 1.0f, 2.0f)
                    val next = evs[(evs.indexOf(settings.ev) + 1) % evs.size]
                    onSettingsChanged(settings.copy(ev = next))
                }
            )

            // S (Shutter)
            ProItem(
                label = "S",
                value = settings.shutterSpeed,
                onClick = {
                    val shutters = listOf("AUTO", "1/2000s", "1/1000s", "1/500s", "1/125s", "1/30s", "1s")
                    val next = shutters[(shutters.indexOf(settings.shutterSpeed) + 1) % shutters.size]
                    onSettingsChanged(settings.copy(shutterSpeed = next))
                }
            )

            // WB
            ProItem(
                label = "WB",
                value = settings.whiteBalance,
                onClick = {
                    val wbs = listOf("AUTO", "DAY", "CLOUD", "TUNG")
                    val next = wbs[(wbs.indexOf(settings.whiteBalance) + 1) % wbs.size]
                    onSettingsChanged(settings.copy(whiteBalance = next))
                }
            )

            // AF/MF
            ProItem(
                label = "FOCUS",
                value = settings.focusMode,
                onClick = {
                    val next = if (settings.focusMode == "AF") "MF" else "AF"
                    onSettingsChanged(settings.copy(focusMode = next))
                }
            )
        }
    }
}

@Composable
private fun ProItem(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = Color(0xFFA0A6B2),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = RealmeGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
