package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WatermarkConfig
import com.example.ui.theme.CameraSurfaceDark
import com.example.ui.theme.RealmeGold
import com.example.ui.theme.RealmeGoldDark
import com.example.ui.theme.RealmeGoldMetallic
import com.example.ui.theme.SubmarineBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatermarkSettingsSheet(
    config: WatermarkConfig,
    onConfigChanged: (WatermarkConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var signature by remember { mutableStateOf(config.signatureText) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = CameraSurfaceDark,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 36.dp, start = 20.dp, end = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Realme Iconic Watermark",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Customize the luxury bottom banner stamp",
                        color = Color(0xFFA0A6B2),
                        fontSize = 12.sp
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Live Preview of Watermark
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0C0F17))
                    .border(1.dp, RealmeGoldMetallic, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Gold Emblem
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, RealmeGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(RealmeGoldMetallic)
                            )
                        }

                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            Row {
                                Text("SHOT ON ", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(config.deviceName, color = RealmeGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                signature,
                                color = Color(0xFFA8B0C0),
                                fontSize = 9.sp
                            )
                        }
                    }

                    if (config.showCameraParams || config.showDateTime) {
                        Column(horizontalAlignment = Alignment.End) {
                            if (config.showCameraParams) {
                                Text(
                                    "24mm f/1.8 ISO 100",
                                    color = Color(0xFFE5E9F0),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (config.showDateTime) {
                                Text(
                                    "2026.12.17 14:24",
                                    color = Color(0xFF8E99AD),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Master Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Add Watermark to Photos", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text("Stamp photos automatically upon capture", color = Color(0xFF8E99AD), fontSize = 11.sp)
                }
                Switch(
                    checked = config.enabled,
                    onCheckedChange = { onConfigChanged(config.copy(enabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = RealmeGold
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Signature line input
            OutlinedTextField(
                value = signature,
                onValueChange = {
                    signature = it
                    onConfigChanged(config.copy(signatureText = it))
                },
                label = { Text("Signature Tagline") },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF0F1522),
                    unfocusedContainerColor = Color(0xFF0F1522),
                    focusedIndicatorColor = RealmeGold,
                    unfocusedIndicatorColor = Color(0xFF333D50),
                    focusedLabelColor = RealmeGold,
                    unfocusedLabelColor = Color(0xFFA0A6B2)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Camera Params Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Show Camera Telemetry (Focal/Aperture/ISO)", color = Color.White, fontSize = 14.sp)
                Switch(
                    checked = config.showCameraParams,
                    onCheckedChange = { onConfigChanged(config.copy(showCameraParams = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = RealmeGold
                    )
                )
            }

            // Date Time Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Show Date & Time", color = Color.White, fontSize = 14.sp)
                Switch(
                    checked = config.showDateTime,
                    onCheckedChange = { onConfigChanged(config.copy(showDateTime = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = RealmeGold
                    )
                )
            }
        }
    }
}
