package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.CameraMode
import com.example.model.CapturedPhoto
import com.example.ui.theme.AccentRed
import com.example.ui.theme.RealmeGold
import com.example.ui.theme.RealmeGoldMetallic
import java.io.File

@Composable
fun ShutterControlBar(
    latestPhoto: CapturedPhoto?,
    currentMode: CameraMode,
    isCapturing: Boolean,
    isRecordingVideo: Boolean,
    onShutterClick: () -> Unit,
    onSwitchCameraClick: () -> Unit,
    onThumbnailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    var rotationDegrees by remember { mutableFloatStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = rotationDegrees,
        animationSpec = tween(durationMillis = 350),
        label = "switchRotation"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Gallery Thumbnail
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E222D))
                .border(2.dp, RealmeGoldMetallic.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .clickable { onThumbnailClick() }
                .testTag("gallery_thumbnail_button"),
            contentAlignment = Alignment.Center
        ) {
            if (latestPhoto != null && File(latestPhoto.filePath).exists()) {
                AsyncImage(
                    model = latestPhoto.filePath,
                    contentDescription = "Latest Photo Preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(52.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "Gallery",
                    tint = RealmeGold.copy(alpha = 0.7f),
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // 2. Iconic Shutter Button
        val isVideo = currentMode == CameraMode.VIDEO
        val innerScale by animateFloatAsState(
            targetValue = if (isPressed || isCapturing) 0.85f else 1.0f,
            animationSpec = spring(),
            label = "shutterScale"
        )
        val innerColor by animateColorAsState(
            targetValue = when {
                isVideo && isRecordingVideo -> AccentRed
                isVideo -> AccentRed
                isPressed || isCapturing -> RealmeGold
                else -> Color.White
            },
            label = "shutterColor"
        )

        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .border(4.dp, Color.White, CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) { onShutterClick() }
                .testTag("shutter_button"),
            contentAlignment = Alignment.Center
        ) {
            // Secondary luxury ring
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .border(1.dp, RealmeGold.copy(alpha = 0.4f), CircleShape)
            )

            // Inner button
            if (isVideo && isRecordingVideo) {
                // Recording square
                Box(
                    modifier = Modifier
                        .scale(innerScale)
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AccentRed)
                )
            } else {
                // Photo circle
                Box(
                    modifier = Modifier
                        .scale(innerScale)
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(innerColor)
                )
            }

            if (isCapturing) {
                CircularProgressIndicator(
                    color = RealmeGold,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(70.dp)
                )
            }
        }

        // 3. Camera Switch Button
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E222D))
                .border(1.dp, Color(0xFF384050), CircleShape)
                .clickable {
                    rotationDegrees += 180f
                    onSwitchCameraClick()
                }
                .testTag("switch_camera_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.FlipCameraAndroid,
                contentDescription = "Switch Camera Lens",
                tint = Color.White,
                modifier = Modifier
                    .size(26.dp)
                    .rotate(animatedRotation)
            )
        }
    }
}
