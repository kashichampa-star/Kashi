package com.example.camera

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import com.example.model.CameraFilter
import com.example.model.CameraMode
import com.example.model.WatermarkConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PhotoProcessor {

    /**
     * Applies color grading filter based on selected CameraFilter
     */
    fun applyFilter(src: Bitmap, filter: CameraFilter): Bitmap {
        if (filter == CameraFilter.NONE) return src

        val output = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val cm = ColorMatrix()

        if (filter.isMonochrome) {
            cm.setSaturation(0f)
            // Increase contrast
            val contrast = filter.contrastMultiplier
            val scale = contrast
            val translate = (-0.5f * scale + 0.5f) * 255f
            val contrastMatrix = ColorMatrix(
                floatArrayOf(
                    scale, 0f, 0f, 0f, translate,
                    0f, scale, 0f, 0f, translate,
                    0f, 0f, scale, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(contrastMatrix)
        } else {
            // Tint and contrast adjustments
            val r = filter.tintR * filter.brightnessMultiplier
            val g = filter.tintG * filter.brightnessMultiplier
            val b = filter.tintB * filter.brightnessMultiplier
            val colorScaleMatrix = ColorMatrix(
                floatArrayOf(
                    r, 0f, 0f, 0f, 0f,
                    0f, g, 0f, 0f, 0f,
                    0f, 0f, b, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cm.postConcat(colorScaleMatrix)

            val satMatrix = ColorMatrix()
            satMatrix.setSaturation(filter.saturationMultiplier)
            cm.postConcat(satMatrix)
        }

        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(src, 0f, 0f, paint)
        return output
    }

    /**
     * Stamps the signature Realme 12 Pro luxury watermark banner onto the bottom of the photo
     */
    fun stampRealmeWatermark(
        src: Bitmap,
        config: WatermarkConfig,
        mode: CameraMode,
        zoom: Float
    ): Bitmap {
        if (!config.enabled) return src

        val width = src.width
        val height = src.height

        // Calculate proportional sizes based on photo dimensions
        val bannerHeight = (height * 0.085f).coerceAtLeast(80f).coerceAtMost(220f)
        val newHeight = (height + bannerHeight).toInt()

        val result = Bitmap.createBitmap(width, newHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        // Draw original photo
        canvas.drawBitmap(src, 0f, 0f, null)

        // Draw elegant dark luxury banner background
        val bgPaint = Paint().apply {
            color = Color.parseColor("#0C0F17") // Deep luxury charcoal/navy
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, height.toFloat(), width.toFloat(), newHeight.toFloat(), bgPaint)

        // Draw subtle gold accent dividing line
        val linePaint = Paint().apply {
            color = Color.parseColor("#DFB76C") // Realme Rolex gold accent
            strokeWidth = (height * 0.0025f).coerceAtLeast(2f).coerceAtMost(6f)
        }
        canvas.drawLine(
            0f,
            height.toFloat(),
            width.toFloat(),
            height.toFloat(),
            linePaint
        )

        val paddingLeft = width * 0.04f
        val paddingRight = width * 0.04f
        val bannerCenterY = height + bannerHeight / 2f

        // 1. Left side: SHOT ON realme 12 Pro & OIS Portrait Master
        val titleTextSize = bannerHeight * 0.28f
        val subtitleTextSize = bannerHeight * 0.20f

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = titleTextSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val realmeGoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFC915") // Realme Yellow/Gold
            textSize = titleTextSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A8B0C0")
            textSize = subtitleTextSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        // Draw gold badge icon
        val iconRadius = bannerHeight * 0.22f
        val iconCenterX = paddingLeft + iconRadius
        val iconCenterY = bannerCenterY

        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFC915")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(iconCenterX, iconCenterY, iconRadius, circlePaint)

        val innerCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DFB76C")
            style = Paint.Style.FILL
        }
        canvas.drawCircle(iconCenterX, iconCenterY, iconRadius * 0.45f, innerCirclePaint)

        // Draw "SHOT ON" and "realme 12 Pro"
        val textStartX = iconCenterX + iconRadius + (width * 0.02f)
        val line1Y = bannerCenterY - (bannerHeight * 0.08f)
        val line2Y = bannerCenterY + (bannerHeight * 0.25f)

        val shotOnText = "SHOT ON "
        val shotOnWidth = brandPaint.measureText(shotOnText)
        canvas.drawText(shotOnText, textStartX, line1Y, brandPaint)
        canvas.drawText(config.deviceName, textStartX + shotOnWidth, line1Y, realmeGoldPaint)

        val subtitle = when (mode) {
            CameraMode.PORTRAIT -> "71mm OIS | Portrait Master"
            CameraMode.NIGHT -> "Nightscape 2.0 | Ultra Night"
            CameraMode.STREET -> "Street Photography | DIS Snapshot"
            CameraMode.HI_RES -> "64MP Periscope | Ultra Clarity"
            else -> config.signatureText
        }
        canvas.drawText(subtitle, textStartX, line2Y, subPaint)

        // 2. Right side: Camera Telemetry & Timestamp
        if (config.showCameraParams || config.showDateTime) {
            val rightPaintBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E5E9F0")
                textSize = titleTextSize * 0.95f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }

            val rightPaintSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#8E99AD")
                textSize = subtitleTextSize
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.RIGHT
            }

            val focalLength = when {
                zoom <= 0.8f -> "16mm eq.  f/2.2"
                zoom in 0.9f..1.5f -> "24mm eq.  f/1.8"
                zoom in 1.6f..2.5f -> "48mm eq.  f/2.0"
                else -> "${(24 * zoom).toInt()}mm eq.  f/2.6"
            }
            val telemetry = "$focalLength  ISO 100  1/500s"

            val dateFormat = SimpleDateFormat("yyyy.MM.dd  HH:mm", Locale.getDefault())
            val dateStr = dateFormat.format(Date())

            val rightX = width - paddingRight
            if (config.showCameraParams) {
                canvas.drawText(telemetry, rightX, line1Y, rightPaintBold)
            }
            if (config.showDateTime) {
                canvas.drawText(dateStr, rightX, line2Y, rightPaintSub)
            }
        }

        return result
    }
}
