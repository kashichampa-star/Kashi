package com.example.model

enum class CameraMode(val title: String, val badge: String, val focalLengthInfo: String) {
    NIGHT("NIGHT", "Nightscape 2.0", "24mm f/1.8 OIS"),
    STREET("STREET", "Street Photography", "16mm | 24mm | 72mm"),
    PHOTO("PHOTO", "OIS Master", "24mm Sony IMX882"),
    PORTRAIT("PORTRAIT", "Portrait Master", "71mm Periscope f/2.6"),
    HI_RES("HI-RES", "64MP Ultra Clarity", "64MP Omnivision OV64B"),
    PRO("PRO", "Expert Pro Mode", "Manual Exposure & WB"),
    VIDEO("VIDEO", "4K 30fps Cinema", "Gyro-EIS Video")
}

enum class FlashMode(val label: String) {
    OFF("OFF"),
    ON("ON"),
    AUTO("AUTO")
}

enum class TimerMode(val seconds: Int, val label: String) {
    OFF(0, "OFF"),
    SEC_3(3, "3s"),
    SEC_10(10, "10s")
}

enum class CameraFilter(
    val title: String,
    val description: String,
    val brightnessMultiplier: Float = 1.0f,
    val contrastMultiplier: Float = 1.0f,
    val saturationMultiplier: Float = 1.0f,
    val tintR: Float = 1.0f,
    val tintG: Float = 1.0f,
    val tintB: Float = 1.0f,
    val isMonochrome: Boolean = false
) {
    NONE(
        title = "Original",
        description = "Natural true-to-life colors",
        brightnessMultiplier = 1.0f,
        contrastMultiplier = 1.0f,
        saturationMultiplier = 1.0f
    ),
    STREET(
        title = "Street DIS",
        description = "Urban street high contrast with punchy blacks",
        brightnessMultiplier = 0.98f,
        contrastMultiplier = 1.25f,
        saturationMultiplier = 1.15f,
        tintR = 1.05f,
        tintG = 0.98f,
        tintB = 0.92f
    ),
    CINEMATIC(
        title = "Cinematic",
        description = "Claudio Miranda style teal & orange grading",
        brightnessMultiplier = 1.02f,
        contrastMultiplier = 1.18f,
        saturationMultiplier = 1.2f,
        tintR = 1.08f,
        tintG = 1.02f,
        tintB = 0.88f
    ),
    VINTAGE_GOLD(
        title = "Vintage Gold",
        description = "Warm golden hour watch dial warmth",
        brightnessMultiplier = 1.05f,
        contrastMultiplier = 1.12f,
        saturationMultiplier = 1.1f,
        tintR = 1.18f,
        tintG = 1.08f,
        tintB = 0.82f
    ),
    FILM_BW(
        title = "Film B&W",
        description = "High dynamic range monochrome film grain",
        brightnessMultiplier = 1.0f,
        contrastMultiplier = 1.3f,
        saturationMultiplier = 0.0f,
        isMonochrome = true
    ),
    NIGHT_CITY(
        title = "Night City",
        description = "Cyan shadows and vivid neon highlights",
        brightnessMultiplier = 1.12f,
        contrastMultiplier = 1.22f,
        saturationMultiplier = 1.25f,
        tintR = 0.88f,
        tintG = 1.05f,
        tintB = 1.15f
    )
}

data class ProSettings(
    val iso: Int = 100, // 100, 200, 400, 800, 1600, 3200
    val ev: Float = 0.0f, // -2.0 to +2.0
    val whiteBalance: String = "AUTO", // AUTO, DAYLIGHT, CLOUDY, TUNGSTEN
    val shutterSpeed: String = "AUTO", // AUTO, 1/2000s, 1/1000s, 1/500s, 1/250s, 1/60s, 1s
    val focusMode: String = "AF" // AF, MF
)

data class WatermarkConfig(
    val enabled: Boolean = false,
    val deviceName: String = "realme 12 Pro 5G",
    val signatureText: String = "OIS Portrait Master",
    val showDateTime: Boolean = true,
    val showCameraParams: Boolean = true
)

data class CapturedPhoto(
    val id: String,
    val filePath: String,
    val timestamp: Long = System.currentTimeMillis(),
    val mode: CameraMode = CameraMode.PHOTO,
    val zoom: Float = 1.0f,
    val filter: CameraFilter = CameraFilter.NONE,
    val watermarked: Boolean = true,
    val width: Int = 0,
    val height: Int = 0
)
