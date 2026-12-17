package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.camera.core.CameraSelector
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.camera.CameraManager
import com.example.camera.PhotoStorage
import com.example.model.CameraFilter
import com.example.model.CameraMode
import com.example.model.CapturedPhoto
import com.example.model.FlashMode
import com.example.model.ProSettings
import com.example.model.TimerMode
import com.example.model.WatermarkConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CameraUiState(
    val currentMode: CameraMode = CameraMode.PHOTO,
    val currentZoom: Float = 1.0f,
    val flashMode: FlashMode = FlashMode.OFF,
    val gridEnabled: Boolean = false,
    val timerMode: TimerMode = TimerMode.OFF,
    val countdown: Int? = null,
    val activeFilter: CameraFilter = CameraFilter.NONE,
    val watermarkConfig: WatermarkConfig = WatermarkConfig(),
    val proSettings: ProSettings = ProSettings(),
    val isLensFacingBack: Boolean = true,
    val isCapturing: Boolean = false,
    val showScreenFlash: Boolean = false,
    val focusPoint: Offset? = null,
    val recentPhotos: List<CapturedPhoto> = emptyList(),
    val activePhotoInViewer: CapturedPhoto? = null,
    val isGalleryOpen: Boolean = false,
    val isFilterSheetOpen: Boolean = false,
    val isProSheetOpen: Boolean = false,
    val isWatermarkSheetOpen: Boolean = false,
    val isRecordingVideo: Boolean = false,
    val videoRecordingSeconds: Int = 0
)

class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    val cameraManager = CameraManager(application)
    private var countdownJob: Job? = null
    private var videoRecordingJob: Job? = null

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            val photos = PhotoStorage.loadSavedPhotos(getApplication())
            _uiState.update { it.copy(recentPhotos = photos) }
        }
    }

    fun setMode(mode: CameraMode) {
        _uiState.update { it.copy(currentMode = mode) }
        triggerHaptic()
    }

    fun setZoom(zoom: Float) {
        _uiState.update { it.copy(currentZoom = zoom) }
        cameraManager.setZoomRatio(zoom)
        triggerHaptic()
    }

    fun toggleFlash() {
        val nextFlash = when (_uiState.value.flashMode) {
            FlashMode.OFF -> FlashMode.ON
            FlashMode.ON -> FlashMode.AUTO
            FlashMode.AUTO -> FlashMode.OFF
        }
        _uiState.update { it.copy(flashMode = nextFlash) }
        cameraManager.setFlashMode(nextFlash)
        triggerHaptic()
    }

    fun toggleGrid() {
        _uiState.update { it.copy(gridEnabled = !it.gridEnabled) }
        triggerHaptic()
    }

    fun cycleTimer() {
        val nextTimer = when (_uiState.value.timerMode) {
            TimerMode.OFF -> TimerMode.SEC_3
            TimerMode.SEC_3 -> TimerMode.SEC_10
            TimerMode.SEC_10 -> TimerMode.OFF
        }
        _uiState.update { it.copy(timerMode = nextTimer) }
        triggerHaptic()
    }

    fun setFilter(filter: CameraFilter) {
        _uiState.update { it.copy(activeFilter = filter) }
        triggerHaptic()
    }

    fun toggleWatermark(enabled: Boolean? = null) {
        _uiState.update { current ->
            val newEnabled = enabled ?: !current.watermarkConfig.enabled
            current.copy(watermarkConfig = current.watermarkConfig.copy(enabled = newEnabled))
        }
        triggerHaptic()
    }

    fun updateWatermarkConfig(config: WatermarkConfig) {
        _uiState.update { it.copy(watermarkConfig = config) }
    }

    fun updateProSettings(settings: ProSettings) {
        _uiState.update { it.copy(proSettings = settings) }
    }

    fun toggleFilterSheet(open: Boolean? = null) {
        _uiState.update { it.copy(isFilterSheetOpen = open ?: !it.isFilterSheetOpen) }
    }

    fun toggleProSheet(open: Boolean? = null) {
        _uiState.update { it.copy(isProSheetOpen = open ?: !it.isProSheetOpen) }
    }

    fun toggleWatermarkSheet(open: Boolean? = null) {
        _uiState.update { it.copy(isWatermarkSheetOpen = open ?: !it.isWatermarkSheetOpen) }
    }

    fun openGallery(photo: CapturedPhoto? = null) {
        val target = photo ?: _uiState.value.recentPhotos.firstOrNull()
        _uiState.update {
            it.copy(
                isGalleryOpen = true,
                activePhotoInViewer = target
            )
        }
    }

    fun closeGallery() {
        _uiState.update {
            it.copy(
                isGalleryOpen = false,
                activePhotoInViewer = null
            )
        }
    }

    fun selectPhotoInViewer(photo: CapturedPhoto) {
        _uiState.update { it.copy(activePhotoInViewer = photo) }
    }

    fun deletePhoto(photo: CapturedPhoto) {
        viewModelScope.launch {
            PhotoStorage.deletePhoto(photo.filePath)
            val updated = _uiState.value.recentPhotos.filterNot { it.filePath == photo.filePath }
            _uiState.update {
                it.copy(
                    recentPhotos = updated,
                    activePhotoInViewer = updated.firstOrNull()
                )
            }
        }
    }

    fun shareCurrentPhoto() {
        val photo = _uiState.value.activePhotoInViewer ?: return
        PhotoStorage.sharePhoto(getApplication(), photo.filePath)
    }

    fun setFocusPoint(offset: Offset) {
        _uiState.update { it.copy(focusPoint = offset) }
        triggerHaptic()
        viewModelScope.launch {
            delay(1500)
            if (_uiState.value.focusPoint == offset) {
                _uiState.update { it.copy(focusPoint = null) }
            }
        }
    }

    fun switchCameraLens() {
        val isBack = !_uiState.value.isLensFacingBack
        _uiState.update { it.copy(isLensFacingBack = isBack) }
        triggerHaptic()
    }

    fun onShutterPressed() {
        if (_uiState.value.currentMode == CameraMode.VIDEO) {
            toggleVideoRecording()
            return
        }

        if (_uiState.value.isCapturing) return

        val timerSeconds = _uiState.value.timerMode.seconds
        if (timerSeconds > 0) {
            startCountdownAndCapture(timerSeconds)
        } else {
            executePhotoCapture()
        }
    }

    private fun startCountdownAndCapture(seconds: Int) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (i in seconds downTo 1) {
                _uiState.update { it.copy(countdown = i) }
                triggerHaptic()
                delay(1000)
            }
            _uiState.update { it.copy(countdown = null) }
            executePhotoCapture()
        }
    }

    private fun executePhotoCapture() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCapturing = true) }
            triggerShutterHaptic()

            // Trigger flash overlay if flash is ON or front camera in low light
            val useFlash = _uiState.value.flashMode == FlashMode.ON ||
                    (!_uiState.value.isLensFacingBack && _uiState.value.flashMode != FlashMode.OFF)

            if (useFlash) {
                _uiState.update { it.copy(showScreenFlash = true) }
                delay(120)
                _uiState.update { it.copy(showScreenFlash = false) }
            }

            try {
                val state = _uiState.value
                val photo = cameraManager.capturePhoto(
                    mode = state.currentMode,
                    zoom = state.currentZoom,
                    filter = state.activeFilter,
                    watermarkConfig = state.watermarkConfig
                )

                _uiState.update { current ->
                    current.copy(
                        isCapturing = false,
                        recentPhotos = listOf(photo) + current.recentPhotos.filterNot { it.filePath == photo.filePath }
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isCapturing = false) }
            }
        }
    }

    private fun toggleVideoRecording() {
        if (_uiState.value.isRecordingVideo) {
            videoRecordingJob?.cancel()
            _uiState.update { it.copy(isRecordingVideo = false, videoRecordingSeconds = 0) }
            triggerHaptic()
        } else {
            _uiState.update { it.copy(isRecordingVideo = true, videoRecordingSeconds = 0) }
            triggerHaptic()
            videoRecordingJob = viewModelScope.launch {
                while (true) {
                    delay(1000)
                    _uiState.update { it.copy(videoRecordingSeconds = it.videoRecordingSeconds + 1) }
                }
            }
        }
    }

    private fun triggerHaptic() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getApplication<Application>().getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(25)
            }
        } catch (_: Exception) {}
    }

    private fun triggerShutterHaptic() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getApplication<Application>().getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(65, 200))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(65)
            }
        } catch (_: Exception) {}
    }
}
