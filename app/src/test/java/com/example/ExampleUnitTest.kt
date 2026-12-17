package com.example

import com.example.model.CameraFilter
import com.example.model.CameraMode
import com.example.model.FlashMode
import com.example.model.ProSettings
import com.example.model.TimerMode
import com.example.model.WatermarkConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun cameraModes_areValid() {
        assertEquals("NIGHT", CameraMode.NIGHT.title)
        assertEquals("PHOTO", CameraMode.PHOTO.title)
        assertEquals("PORTRAIT", CameraMode.PORTRAIT.title)
        assertEquals("STREET", CameraMode.STREET.title)
        assertEquals("PRO", CameraMode.PRO.title)
        assertEquals("VIDEO", CameraMode.VIDEO.title)
        assertEquals(7, CameraMode.values().size)
    }

    @Test
    fun cameraFilters_containMasterPresets() {
        assertNotNull(CameraFilter.NONE)
        assertNotNull(CameraFilter.STREET)
        assertNotNull(CameraFilter.CINEMATIC)
        assertNotNull(CameraFilter.VINTAGE_GOLD)
        assertNotNull(CameraFilter.FILM_BW)
        assertTrue(CameraFilter.FILM_BW.isMonochrome)
    }

    @Test
    fun watermarkConfig_defaultsMatchRealmeSpecs() {
        val config = WatermarkConfig()
        org.junit.Assert.assertFalse(config.enabled)
        assertEquals("realme 12 Pro 5G", config.deviceName)
        assertTrue(config.showCameraParams)
        assertTrue(config.showDateTime)
    }

    @Test
    fun proSettings_defaultsAreAccurate() {
        val pro = ProSettings()
        assertEquals(100, pro.iso)
        assertEquals(0.0f, pro.ev)
        assertEquals("AUTO", pro.whiteBalance)
        assertEquals("AUTO", pro.shutterSpeed)
    }
}
