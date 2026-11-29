package com.nekos.android

import android.content.ComponentCallbacks2
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Android 13 and lower may still report this legacy level (15).
 * Android 14+ no longer sends it; keep the numeric value to preserve
 * low-memory handling on older supported devices without using the
 * API 35-deprecated framework constant.
 */
internal const val LEGACY_TRIM_MEMORY_RUNNING_CRITICAL = 15

/**
 * Keep decoded launcher artwork through ordinary visibility changes.
 * Release it when Android places the process in the background under memory pressure.
 */
internal fun shouldTrimLauncherCaches(level: Int): Boolean =
    level == LEGACY_TRIM_MEMORY_RUNNING_CRITICAL ||
        level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND

/**
 * Coordinates cache state transitions with in-flight bitmap loads.
 * A trim or resume invalidates earlier load epochs, preventing stale decodes
 * from repopulating RAM after the cache has been released.
 */
internal class CacheMemoryState {
    private val lock = Any()
    private var enabled = true
    private var epoch = 0L

    fun isEnabled(): Boolean = synchronized(lock) { enabled }

    fun beginLoad(): Long? = synchronized(lock) {
        if (enabled) epoch else null
    }

    fun <T> ifEnabled(action: () -> T): T? = synchronized(lock) {
        if (enabled) action() else null
    }

    fun <T> storeIfCurrent(loadEpoch: Long, action: () -> T): T? =
        synchronized(lock) {
            if (enabled && epoch == loadEpoch) action() else null
        }

    /** Invalidates in-flight loads and cached data without disabling future loads. */
    fun invalidate(action: () -> Unit) {
        synchronized(lock) {
            epoch++
            action()
        }
    }

    fun trim(action: () -> Unit) {
        synchronized(lock) {
            enabled = false
            epoch++
            action()
        }
    }

    fun resume(action: () -> Unit) {
        synchronized(lock) {
            if (!enabled) {
                enabled = true
                epoch++
                action()
            }
        }
    }
}


/**
 * Invalidates bitmap references retained by Compose when Android asks the
 * launcher to release artwork memory. Loading stays disabled until resume so
 * recomposition while the app is backgrounded cannot immediately refill caches.
 */
internal object LauncherArtworkMemoryState {
    var generation by mutableIntStateOf(0)
        private set

    var isEnabled by mutableStateOf(true)
        private set

    fun trim() {
        if (!isEnabled) return
        isEnabled = false
        generation++
    }

    fun resume() {
        if (isEnabled) return
        isEnabled = true
        generation++
    }
}
