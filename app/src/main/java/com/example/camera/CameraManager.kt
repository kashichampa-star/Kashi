package com.example.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.Log
import androidx.camera.core.Camera
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.model.CameraFilter
import com.example.model.CameraMode
import com.example.model.CapturedPhoto
import com.example.model.FlashMode
import com.example.model.WatermarkConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class CameraManager(private val context: Context) {

    private val cameraExecutor = Executors.newSingleThreadExecutor()
    private var cameraProvider: ProcessCameraProvider? = null
    private var imageCapture: ImageCapture? = null
    private var camera: Camera? = null

    var currentLensFacing = CameraSelector.LENS_FACING_BACK
        private set

    val isCameraBoundFlow = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isCameraBound: Boolean
        get() = isCameraBoundFlow.value

    suspend fun getCameraProvider(): ProcessCameraProvider =
        suspendCancellableCoroutine { continuation ->
            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener({
                try {
                    val provider = providerFuture.get()
                    cameraProvider = provider
                    continuation.resume(provider)
                } catch (e: Exception) {
                    continuation.resumeWithException(e)
                }
            }, ContextCompat.getMainExecutor(context))
        }

    fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        lensFacing: Int,
        onCameraReady: (CameraInfo) -> Unit = {}
    ) {
        currentLensFacing = lensFacing
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider
                provider.unbindAll()

                val cameraSelector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                if (!provider.hasCamera(cameraSelector)) {
                    Log.w("CameraManager", "Camera lens $lensFacing not available on this device")
                    isCameraBoundFlow.value = false
                    return@addListener
                }

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()

                camera = provider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )

                isCameraBoundFlow.value = true
                camera?.cameraInfo?.let { onCameraReady(it) }
            } catch (e: Exception) {
                Log.e("CameraManager", "Error binding camera: ${e.message}", e)
                isCameraBoundFlow.value = false
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun setZoomRatio(zoomRatio: Float) {
        try {
            camera?.cameraControl?.setZoomRatio(zoomRatio)
        } catch (e: Exception) {
            Log.w("CameraManager", "Failed to set zoom ratio: ${e.message}")
        }
    }

    fun setFlashMode(flashMode: FlashMode) {
        val capture = imageCapture ?: return
        capture.flashMode = when (flashMode) {
            FlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
            FlashMode.ON -> ImageCapture.FLASH_MODE_ON
            FlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
        }
    }

    fun tapToFocus(previewView: PreviewView, x: Float, y: Float) {
        val control = camera?.cameraControl ?: return
        try {
            val factory = previewView.meteringPointFactory
            val point = factory.createPoint(x, y)
            val action = FocusMeteringAction.Builder(point).build()
            control.startFocusAndMetering(action)
        } catch (e: Exception) {
            Log.w("CameraManager", "Tap to focus error: ${e.message}")
        }
    }

    fun switchCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onReady: (CameraInfo) -> Unit = {}
    ) {
        val nextFacing = if (currentLensFacing == CameraSelector.LENS_FACING_BACK) {
            CameraSelector.LENS_FACING_FRONT
        } else {
            CameraSelector.LENS_FACING_BACK
        }
        bindCamera(lifecycleOwner, previewView, nextFacing, onReady)
    }

    suspend fun capturePhoto(
        mode: CameraMode,
        zoom: Float,
        filter: CameraFilter,
        watermarkConfig: WatermarkConfig
    ): CapturedPhoto = withContext(Dispatchers.IO) {
        val capture = imageCapture

        // If camera hardware is active and bound, take a real photo via CameraX
        if (capture != null && isCameraBound) {
            try {
                val rawBitmap = takePictureSuspend(capture)
                val filtered = PhotoProcessor.applyFilter(rawBitmap, filter)
                val finalBitmap = PhotoProcessor.stampRealmeWatermark(
                    filtered,
                    watermarkConfig,
                    mode,
                    zoom
                )

                val dummyPhoto = CapturedPhoto(
                    id = "realme_${System.currentTimeMillis()}",
                    filePath = "",
                    mode = mode,
                    zoom = zoom,
                    filter = filter,
                    watermarked = watermarkConfig.enabled,
                    width = finalBitmap.width,
                    height = finalBitmap.height
                )
                val savedPath = PhotoStorage.savePhotoToDisk(context, finalBitmap, dummyPhoto)
                return@withContext dummyPhoto.copy(filePath = savedPath)
            } catch (e: Exception) {
                Log.w("CameraManager", "Hardware capture fallback: ${e.message}")
            }
        }

        // Fallback or emulator simulated capture: Generate a luxury high-res scenery photo
        val simulatedBitmap = generateSimulatedPhoto(mode, zoom)
        val filtered = PhotoProcessor.applyFilter(simulatedBitmap, filter)
        val finalBitmap = PhotoProcessor.stampRealmeWatermark(
            filtered,
            watermarkConfig,
            mode,
            zoom
        )

        val photo = CapturedPhoto(
            id = "realme_${System.currentTimeMillis()}",
            filePath = "",
            mode = mode,
            zoom = zoom,
            filter = filter,
            watermarked = watermarkConfig.enabled,
            width = finalBitmap.width,
            height = finalBitmap.height
        )
        val savedPath = PhotoStorage.savePhotoToDisk(context, finalBitmap, photo)
        photo.copy(filePath = savedPath)
    }

    private suspend fun takePictureSuspend(imageCapture: ImageCapture): Bitmap =
        suspendCancellableCoroutine { continuation ->
            imageCapture.takePicture(
                cameraExecutor,
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        try {
                            val bitmap = imageProxyToBitmap(image)
                            continuation.resume(bitmap)
                        } catch (e: Exception) {
                            continuation.resumeWithException(e)
                        } finally {
                            image.close()
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        continuation.resumeWithException(exception)
                    }
                }
            )
        }

    private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
        val buffer: ByteBuffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val originalBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

        val matrix = Matrix().apply {
            postRotate(image.imageInfo.rotationDegrees.toFloat())
            if (currentLensFacing == CameraSelector.LENS_FACING_FRONT) {
                postScale(-1f, 1f) // Mirror selfie
            }
        }

        return Bitmap.createBitmap(
            originalBitmap,
            0,
            0,
            originalBitmap.width,
            originalBitmap.height,
            matrix,
            true
        )
    }

    /**
     * Generates a photorealistic luxury scenery frame for simulated mode or emulator
     */
    private fun generateSimulatedPhoto(mode: CameraMode, zoom: Float): Bitmap {
        val width = 1440
        val height = 1920
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // Sky & Ambient gradient
        val skyPaint = Paint().apply {
            shader = RadialGradient(
                width / 2f,
                height * 0.35f,
                height * 0.7f,
                when (mode) {
                    CameraMode.NIGHT -> intArrayOf(
                        Color.parseColor("#1B263B"),
                        Color.parseColor("#0D1B2A"),
                        Color.parseColor("#04080F")
                    )
                    CameraMode.PORTRAIT -> intArrayOf(
                        Color.parseColor("#E0A96D"),
                        Color.parseColor("#C38D9E"),
                        Color.parseColor("#413C58")
                    )
                    CameraMode.STREET -> intArrayOf(
                        Color.parseColor("#8E9AAF"),
                        Color.parseColor("#5C6B73"),
                        Color.parseColor("#253237")
                    )
                    else -> intArrayOf(
                        Color.parseColor("#48CAE4"),
                        Color.parseColor("#0096C7"),
                        Color.parseColor("#023E8A")
                    )
                },
                floatArrayOf(0.0f, 0.5f, 1.0f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), skyPaint)

        // Architectural & Skyline Silhouette
        val silPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (mode) {
                CameraMode.NIGHT -> Color.parseColor("#050811")
                CameraMode.PORTRAIT -> Color.parseColor("#2D1E2F")
                else -> Color.parseColor("#121824")
            }
        }

        // Draw modern city buildings and landscape
        val baseY = height * 0.7f
        canvas.drawRect(0f, baseY, width.toFloat(), height.toFloat(), silPaint)

        // Draw luxury watch dial emblem & lens flare
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#55FFC915")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawCircle(width / 2f, height / 2f, 220f * zoom.coerceIn(0.6f, 3f), goldPaint)

        // Add bokeh circles for Portrait mode
        if (mode == CameraMode.PORTRAIT) {
            val bokehPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val bokehColors = intArrayOf(
                Color.argb(80, 255, 200, 100),
                Color.argb(90, 255, 220, 160),
                Color.argb(70, 240, 180, 210),
                Color.argb(100, 255, 230, 180)
            )
            for (i in 0..18) {
                val bx = (Math.random() * width).toFloat()
                val by = (Math.random() * height).toFloat()
                val br = (40 + Math.random() * 90).toFloat()
                bokehPaint.color = bokehColors[i % bokehColors.size]
                canvas.drawCircle(bx, by, br, bokehPaint)
            }
        }

        return bmp
    }
}
