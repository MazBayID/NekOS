package com.nekos.android

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppIconCacheValidationTest {
    @Test
    fun acceptsExpectedLauncherIconDimensions() {
        assertTrue(isValidCachedIconDimensions(96, 96))
        assertTrue(isValidCachedIconDimensions(48, 72))
        assertTrue(isValidCachedIconDimensions(1, 1))
    }

    @Test
    fun rejectsEmptyOrInvalidDimensions() {
        assertFalse(isValidCachedIconDimensions(0, 96))
        assertFalse(isValidCachedIconDimensions(96, 0))
        assertFalse(isValidCachedIconDimensions(-1, 96))
    }

    @Test
    fun rejectsOversizedDiskCacheImages() {
        assertFalse(isValidCachedIconDimensions(97, 96))
        assertFalse(isValidCachedIconDimensions(96, 512))
        assertFalse(isValidCachedIconDimensions(512, 512))
    }

    @Test
    fun rejectsInvalidMaximumDimension() {
        assertFalse(isValidCachedIconDimensions(1, 1, 0))
    }

    @Test
    fun appIconColorIsDarkenedWithoutChangingAlpha() {
        val sourceColor = android.graphics.Color.argb(200, 100, 150, 200)
        val result = darkenAppIconColor(sourceColor)

        assertTrue(android.graphics.Color.alpha(result) == 200)
        assertTrue(android.graphics.Color.red(result) < 100)
        assertTrue(android.graphics.Color.green(result) < 150)
        assertTrue(android.graphics.Color.blue(result) < 200)
    }
}
