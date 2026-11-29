package com.nekos.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkinBadgeLoaderTest {
    @Test
    fun rejectsInvalidAndOversizedBadgeDimensions() {
        assertTrue(isValidSkinBadgeDimensions(128, 128))
        assertTrue(isValidSkinBadgeDimensions(1024, 1024))
        assertFalse(isValidSkinBadgeDimensions(0, 128))
        assertFalse(isValidSkinBadgeDimensions(2048, 128))
        assertFalse(isValidSkinBadgeDimensions(1024, 2048))
    }

    @Test
    fun samplesBadgeImagesToTheConfiguredDecodeDimension() {
        assertEquals(1, skinBadgeSampleSize(128, 128))
        assertEquals(4, skinBadgeSampleSize(512, 256))
        assertEquals(8, skinBadgeSampleSize(1024, 512))
        assertEquals(1, skinBadgeSampleSize(0, 128))
    }
}
