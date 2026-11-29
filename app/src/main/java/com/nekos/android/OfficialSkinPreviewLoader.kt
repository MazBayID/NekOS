package com.nekos.android

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

internal const val MAX_OFFICIAL_SKIN_PREVIEW_BYTES = 2 * 1024 * 1024
internal const val MAX_OFFICIAL_SKIN_PREVIEW_DIMENSION = 256
private const val MAX_SOURCE_PREVIEW_DIMENSION = 8192
private const val MAX_SOURCE_PREVIEW_PIXELS = 32_000_000L
private const val PREVIEW_CONNECT_TIMEOUT_MS = 8_000
private const val PREVIEW_READ_TIMEOUT_MS = 8_000

private val officialSkinPreviewSemaphore = Semaphore(2)

internal fun isValidOfficialSkinPreviewDimensions(width: Int, height: Int): Boolean =
    width in 1..MAX_SOURCE_PREVIEW_DIMENSION &&
        height in 1..MAX_SOURCE_PREVIEW_DIMENSION &&
        width.toLong() * height.toLong() <= MAX_SOURCE_PREVIEW_PIXELS

internal fun officialSkinPreviewSampleSize(
    width: Int,
    height: Int,
    maxDimension: Int = MAX_OFFICIAL_SKIN_PREVIEW_DIMENSION
): Int {
    if (width <= 0 || height <= 0 || maxDimension <= 0) return 1
    var sampleSize = 1
    while (maxOf(width / sampleSize, height / sampleSize) > maxDimension) {
        sampleSize *= 2
    }
    return sampleSize
}

/**
 * Downloads a small, trusted Store preview and decodes it near its display size.
 * At most two requests may download/decode at once; all network and bitmap work
 * stays off the main thread.
 */
internal suspend fun loadOfficialSkinPreview(url: String): ImageBitmap? {
    if (!isTrustedSkinPreviewUrl(url)) return null

    return officialSkinPreviewSemaphore.withPermit {
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                currentCoroutineContext().ensureActive()
                connection = (URL(url).openConnection() as? HttpURLConnection)
                    ?: return@withContext null
                connection.apply {
                    connectTimeout = PREVIEW_CONNECT_TIMEOUT_MS
                    readTimeout = PREVIEW_READ_TIMEOUT_MS
                    instanceFollowRedirects = false
                    setRequestProperty("Accept", "image/avif,image/webp,image/png,image/jpeg")
                }

                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext null
                }
                val contentType = connection.contentType
                    ?.substringBefore(';')
                    ?.trim()
                    ?.lowercase()
                if (contentType != null &&
                    !contentType.startsWith("image/") &&
                    contentType != "application/octet-stream"
                ) {
                    return@withContext null
                }

                val contentLength = connection.contentLengthLong
                if (contentLength > MAX_OFFICIAL_SKIN_PREVIEW_BYTES) {
                    return@withContext null
                }

                val initialCapacity = contentLength
                    .takeIf { it in 1..MAX_OFFICIAL_SKIN_PREVIEW_BYTES.toLong() }
                    ?.toInt() ?: 16 * 1024
                val bytes = ByteArrayOutputStream(initialCapacity)
                connection.inputStream.use { input ->
                    val buffer = ByteArray(8 * 1024)
                    var totalBytes = 0
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        totalBytes += count
                        if (totalBytes > MAX_OFFICIAL_SKIN_PREVIEW_BYTES) {
                            return@withContext null
                        }
                        bytes.write(buffer, 0, count)
                    }
                }

                currentCoroutineContext().ensureActive()
                val encoded = bytes.toByteArray()
                if (encoded.isEmpty()) return@withContext null

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(encoded, 0, encoded.size, bounds)
                if (!isValidOfficialSkinPreviewDimensions(bounds.outWidth, bounds.outHeight)) {
                    return@withContext null
                }

                val options = BitmapFactory.Options().apply {
                    inSampleSize = officialSkinPreviewSampleSize(bounds.outWidth, bounds.outHeight)
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeByteArray(encoded, 0, encoded.size, options)?.asImageBitmap()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }
    }
}
