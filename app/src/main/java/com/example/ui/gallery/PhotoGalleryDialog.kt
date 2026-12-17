package com.example.ui.gallery

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.CapturedPhoto
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CameraDarkBg
import com.example.ui.theme.CameraOverlayDark
import com.example.ui.theme.RealmeGold
import com.example.ui.theme.RealmeGoldMetallic
import com.example.ui.theme.SubmarineBlue
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PhotoGalleryDialog(
    photos: List<CapturedPhoto>,
    activePhoto: CapturedPhoto?,
    onSelectPhoto: (CapturedPhoto) -> Unit,
    onDeletePhoto: (CapturedPhoto) -> Unit,
    onSharePhoto: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showInfoSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CameraDarkBg)
    ) {
        if (photos.isEmpty()) {
            // Empty State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = null,
                    tint = RealmeGold.copy(alpha = 0.6f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Photos Yet",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tap the Realme shutter button to take your first photo with OIS Master quality!",
                    color = Color(0xFFA0A6B2),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = RealmeGold, contentColor = Color.Black)
                ) {
                    Text("Open Camera", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            val current = activePhoto ?: photos.first()

            // Main Photo Display
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 80.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = current.filePath,
                    contentDescription = "View Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(CameraOverlayDark)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("gallery_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Camera",
                        tint = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val dateFormatted = remember(current.timestamp) {
                        SimpleDateFormat("MMM dd, yyyy · HH:mm", Locale.getDefault()).format(Date(current.timestamp))
                    }
                    Text(
                        text = "Realme 12 Pro Gallery",
                        color = RealmeGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dateFormatted,
                        color = Color(0xFFA0A6B2),
                        fontSize = 11.sp
                    )
                }

                Row {
                    IconButton(onClick = { showInfoSheet = !showInfoSheet }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Photo Info",
                            tint = if (showInfoSheet) RealmeGold else Color.White
                        )
                    }
                    IconButton(onClick = onSharePhoto, modifier = Modifier.testTag("gallery_share_button")) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Photo",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.testTag("gallery_delete_button")) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Photo",
                            tint = AccentRed
                        )
                    }
                }
            }

            // Info Card overlay if toggled
            AnimatedVisibility(
                visible = showInfoSheet,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 110.dp, start = 20.dp, end = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xE60A101D))
                        .border(1.dp, RealmeGoldMetallic, RoundedCornerShape(14.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("Photo Details", color = RealmeGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        val file = File(current.filePath)
                        val sizeKb = if (file.exists()) file.length() / 1024 else 0
                        Text("• Device: realme 12 Pro 5G", color = Color.White, fontSize = 12.sp)
                        Text("• Mode: ${current.mode.title} (${current.mode.badge})", color = Color.White, fontSize = 12.sp)
                        Text("• Zoom: ${current.zoom}x Periscope", color = Color.White, fontSize = 12.sp)
                        Text("• Filter: ${current.filter.title}", color = Color.White, fontSize = 12.sp)
                        Text("• File size: $sizeKb KB", color = Color.White, fontSize = 12.sp)
                        Text("• Watermark: ${if (current.watermarked) "Stamped with Rolex Fluted Bezel style" else "None"}", color = Color(0xFFA0A6B2), fontSize = 11.sp)
                    }
                }
            }

            // Bottom Thumbnail Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(CameraOverlayDark)
                    .navigationBarsPadding()
                    .padding(vertical = 12.dp)
            ) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(photos) { photo ->
                        val isSelected = photo.filePath == current.filePath
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) RealmeGold else Color(0xFF384050),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectPhoto(photo) }
                        ) {
                            AsyncImage(
                                model = photo.filePath,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // Delete Confirmation Dialog
        if (showDeleteDialog && activePhoto != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                containerColor = Color(0xFF141926),
                title = {
                    Text("Delete Photo?", color = Color.White, fontWeight = FontWeight.Bold)
                },
                text = {
                    Text("This photo will be permanently deleted from your gallery.", color = Color(0xFFA0A6B2))
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = false
                            onDeletePhoto(activePhoto)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel", color = Color.White)
                    }
                }
            )
        }
    }
}
