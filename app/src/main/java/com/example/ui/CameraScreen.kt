package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CameraMode
import com.example.ui.components.CompositionGrid
import com.example.ui.components.FilterSelectorSheet
import com.example.ui.components.FocusIndicator
import com.example.ui.components.ModeSelector
import com.example.ui.components.ProControlsBar
import com.example.ui.components.ShutterControlBar
import com.example.ui.components.SimulatedViewfinder
import com.example.ui.components.TopCameraBar
import com.example.ui.components.WatermarkSettingsSheet
import com.example.ui.components.ZoomControls
import com.example.ui.gallery.PhotoGalleryDialog
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CameraDarkBg
import com.example.ui.theme.RealmeGold
import com.example.viewmodel.CameraViewModel

@Composable
fun CameraScreen(
    viewModel: CameraViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val isCameraBound by viewModel.cameraManager.isCameraBoundFlow.collectAsState()
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    // Bind CameraX when permission is granted or lens changes
    LaunchedEffect(hasCameraPermission, uiState.isLensFacingBack, previewViewRef) {
        val pv = previewViewRef
        if (hasCameraPermission && pv != null) {
            val facing = if (uiState.isLensFacingBack) {
                CameraSelector.LENS_FACING_BACK
            } else {
                CameraSelector.LENS_FACING_FRONT
            }
            viewModel.cameraManager.bindCamera(
                lifecycleOwner = lifecycleOwner,
                previewView = pv,
                lensFacing = facing
            )
        }
    }

    LaunchedEffect(uiState.currentZoom) {
        viewModel.cameraManager.setZoomRatio(uiState.currentZoom)
    }

    LaunchedEffect(uiState.flashMode) {
        viewModel.cameraManager.setFlashMode(uiState.flashMode)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CameraDarkBg)
    ) {
        // 1. Viewfinder Layer (CameraX TextureView or Simulated Fallback)
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            // COMPATIBLE mode uses TextureView, preventing SurfaceSyncGroup surface timeouts in Compose
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            previewViewRef = this
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                previewViewRef?.let { pv ->
                                    viewModel.cameraManager.tapToFocus(pv, offset.x, offset.y)
                                    viewModel.setFocusPoint(offset)
                                }
                            }
                        }
                )
            }

            // Fallback to simulated viewfinder if permission is not granted or camera hardware is unavailable
            if (!hasCameraPermission || !isCameraBound) {
                SimulatedViewfinder(
                    currentMode = uiState.currentMode,
                    currentZoom = uiState.currentZoom,
                    activeFilter = uiState.activeFilter,
                    onTap = { offset ->
                        previewViewRef?.let { pv ->
                            viewModel.cameraManager.tapToFocus(pv, offset.x, offset.y)
                        }
                        viewModel.setFocusPoint(offset)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Composition Grid Overlay
            if (uiState.gridEnabled) {
                CompositionGrid()
            }

            // Tap to Focus Indicator
            FocusIndicator(focusPoint = uiState.focusPoint)
        }

        // 2. Screen Flash Effect (for selfies / low light)
        if (uiState.showScreenFlash) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            )
        }

        // 3. Countdown Overlay
        AnimatedVisibility(
            visible = uiState.countdown != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            uiState.countdown?.let { count ->
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$count",
                        color = RealmeGold,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // 4. Video Recording Live Indicator
        if (uiState.isRecordingVideo) {
            val minutes = uiState.videoRecordingSeconds / 60
            val seconds = uiState.videoRecordingSeconds % 60
            val timeFormatted = String.format("%02d:%02d", minutes, seconds)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(AccentRed)
                )
                Text(
                    text = "  REC $timeFormatted",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 5. Permission Banner (if not granted)
        if (!hasCameraPermission) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 58.dp, start = 16.dp, end = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xE60A101D))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Simulated Viewfinder Active",
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = RealmeGold, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Enable Lens", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 6. Camera Controls HUD
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Control Bar
            TopCameraBar(
                flashMode = uiState.flashMode,
                gridEnabled = uiState.gridEnabled,
                timerMode = uiState.timerMode,
                watermarkEnabled = uiState.watermarkConfig.enabled,
                activeFilterTitle = uiState.activeFilter.title,
                onFlashClick = { viewModel.toggleFlash() },
                onGridClick = { viewModel.toggleGrid() },
                onTimerClick = { viewModel.cycleTimer() },
                onFilterClick = { viewModel.toggleFilterSheet(true) },
                onWatermarkClick = { viewModel.toggleWatermarkSheet(true) },
                modifier = Modifier.statusBarsPadding()
            )

            // Bottom Control Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pro Controls Bar (when in PRO mode)
                if (uiState.currentMode == CameraMode.PRO) {
                    ProControlsBar(
                        settings = uiState.proSettings,
                        onSettingsChanged = { viewModel.updateProSettings(it) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // Zoom Stepping Controls (0.6x, 1x, 2x, 3x, 6x)
                ZoomControls(
                    currentZoom = uiState.currentZoom,
                    onZoomSelected = { viewModel.setZoom(it) },
                    modifier = Modifier.padding(vertical = 6.dp)
                )

                // Mode Selector Bar (NIGHT, STREET, PHOTO, PORTRAIT, HI-RES, PRO, VIDEO)
                ModeSelector(
                    selectedMode = uiState.currentMode,
                    onModeSelected = { viewModel.setMode(it) },
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                // Shutter, Gallery Thumbnail, and Camera Switcher
                ShutterControlBar(
                    latestPhoto = uiState.recentPhotos.firstOrNull(),
                    currentMode = uiState.currentMode,
                    isCapturing = uiState.isCapturing,
                    isRecordingVideo = uiState.isRecordingVideo,
                    onShutterClick = { viewModel.onShutterPressed() },
                    onSwitchCameraClick = { viewModel.switchCameraLens() },
                    onThumbnailClick = { viewModel.openGallery() }
                )
            }
        }

        // 7. Filter Selector Bottom Sheet
        if (uiState.isFilterSheetOpen) {
            FilterSelectorSheet(
                activeFilter = uiState.activeFilter,
                onFilterSelected = { viewModel.setFilter(it) },
                onDismiss = { viewModel.toggleFilterSheet(false) }
            )
        }

        // 8. Watermark Customizer Bottom Sheet
        if (uiState.isWatermarkSheetOpen) {
            WatermarkSettingsSheet(
                config = uiState.watermarkConfig,
                onConfigChanged = { viewModel.updateWatermarkConfig(it) },
                onDismiss = { viewModel.toggleWatermarkSheet(false) }
            )
        }

        // 9. Fullscreen Photo Gallery & Editor Dialog
        if (uiState.isGalleryOpen) {
            PhotoGalleryDialog(
                photos = uiState.recentPhotos,
                activePhoto = uiState.activePhotoInViewer,
                onSelectPhoto = { viewModel.selectPhotoInViewer(it) },
                onDeletePhoto = { viewModel.deletePhoto(it) },
                onSharePhoto = { viewModel.shareCurrentPhoto() },
                onClose = { viewModel.closeGallery() }
            )
        }
    }
}
