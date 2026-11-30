package com.example

import com.example.performance.DeviceCapabilityDetector
import com.example.performance.DeviceHardwareProfile
import com.example.performance.GraphicsQuality
import com.example.performance.PerformanceConfigHolder
import com.example.performance.PerformanceSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameZonePerformanceTest {

    @Test
    fun adaptivePerformanceBudgetsScaleAcrossAllDeviceTiers() {
        val low = PerformanceSettings(graphicsQuality = GraphicsQuality.LOW)
        val med = PerformanceSettings(graphicsQuality = GraphicsQuality.MEDIUM)
        val high = PerformanceSettings(graphicsQuality = GraphicsQuality.HIGH)

        assertTrue("High should target 60 FPS (16ms)", high.targetFrameDelayMs == 16L)
        assertTrue("Medium should adapt delay > 16ms", med.targetFrameDelayMs > high.targetFrameDelayMs)
        assertTrue("Low should adapt delay >= 28ms", low.targetFrameDelayMs >= 28L)

        assertTrue("High particle cap > Medium > Low", high.maxParticles > med.maxParticles && med.maxParticles > low.maxParticles)
        assertFalse("Low graphics disables heavy neon glow", low.enableNeonGlow)
        assertTrue("High graphics enables neon glow & tilt parallax", high.enableNeonGlow && high.enableTiltParallax)
        assertFalse("Medium graphics disables tilt sensor parallax", med.enableTiltParallax)
    }

    @Test
    fun batterySaverAndReduceAnimationsOverrideHeavyEffects() {
        val saver = PerformanceSettings(graphicsQuality = GraphicsQuality.HIGH, batterySaverMode = true)
        assertEquals(GraphicsQuality.LOW, saver.effectiveQuality)
        assertFalse(saver.enableNeonGlow)
        assertFalse(saver.enableTiltParallax)
        assertFalse(saver.enableScreenShake)
        assertFalse(saver.enableAmbientBackgroundAnim)
        assertTrue(saver.targetFrameDelayMs >= 28L)

        val reduced = PerformanceSettings(graphicsQuality = GraphicsQuality.HIGH, reduceAnimations = true)
        assertEquals(0, reduced.maxParticles)
        assertFalse(reduced.enableScreenShake)
        assertFalse(reduced.enableAmbientBackgroundAnim)
    }

    @Test
    fun recommendedDefaultsMatchBudgetAndFlagshipProfiles() {
        val lowRam2Gb = DeviceHardwareProfile(totalRamGb = 2.0f, cpuCores = 4, isLowRamDevice = true, recommendedQuality = GraphicsQuality.LOW)
        val recLow = DeviceCapabilityDetector.recommendedSettings(lowRam2Gb)
        assertEquals(GraphicsQuality.LOW, recLow.graphicsQuality)
        assertTrue(recLow.batterySaverMode)
        assertTrue(recLow.reduceAnimations)

        val flagship8Gb = DeviceHardwareProfile(totalRamGb = 8.0f, cpuCores = 8, isLowRamDevice = false, recommendedQuality = GraphicsQuality.HIGH)
        val recHigh = DeviceCapabilityDetector.recommendedSettings(flagship8Gb)
        assertEquals(GraphicsQuality.HIGH, recHigh.graphicsQuality)
        assertFalse(recHigh.batterySaverMode)

        PerformanceConfigHolder.update(recHigh.copy(soundEnabled = false))
        assertFalse(PerformanceConfigHolder.current.soundEnabled)
        PerformanceConfigHolder.update(recHigh.copy(soundEnabled = true))
        assertTrue(PerformanceConfigHolder.current.soundEnabled)
    }
}
