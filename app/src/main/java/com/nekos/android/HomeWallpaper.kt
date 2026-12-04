package com.nekos.android

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption


internal data class BuiltInWallpaperOption(
    val key: String,
    val label: String,
    val resourceId: Int
)

internal val BuiltInWallpaperOptions = listOf(
    BuiltInWallpaperOption("nekos_main_wallpaper", "NekOS Main", R.drawable.nekos_main_wallpaper),
    BuiltInWallpaperOption("nekos_wallpaper_01", "Wallpaper 01", R.drawable.nekos_wallpaper_01),
    BuiltInWallpaperOption("nekos_wallpaper_02", "Wallpaper 02", R.drawable.nekos_wallpaper_02)
)

internal fun normalizeBuiltInWallpaperKey(key: String?): String = when (key) {
    "nekos_main_wallpaper" -> "nekos_main_wallpaper"
    "nekos_wallpaper_01" -> "nekos_wallpaper_01"
    "nekos_wallpaper_02" -> "nekos_wallpaper_02"
    "none" -> "none"
    else -> "none"
}

internal fun loadBuiltInHomeWallpaper(
    context: Context,
    resourceId: Int,
    maxDimension: Int = HOME_WALLPAPER_MAX_DIMENSION
): androidx.compose.ui.graphics.ImageBitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeResource(context.resources, resourceId, bounds)
    require(bounds.outWidth > 0 && bounds.outHeight > 0)

    var sampleSize = 1
    while (maxOf(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > maxDimension) {
        sampleSize *= 2
    }
    BitmapFactory.decodeResource(
        context.resources,
        resourceId,
        BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
        }
    )?.asImageBitmap()
}.getOrNull()

private const val HOME_WALLPAPER_FILE = "home_wallpaper"
private const val HOME_WALLPAPER_TEMP_FILE = "home_wallpaper.tmp"
private const val HOME_WALLPAPER_MAX_DIMENSION = 2048
private const val HOME_WALLPAPER_MAX_FILE_BYTES = 40L * 1024L * 1024L

internal fun isValidHomeWallpaperDimensions(width: Int, height: Int): Boolean =
    width > 0 &&
        height > 0 &&
        width.toLong() * height.toLong() <= 100_000_000L

internal fun stageHomeWallpaper(context: Context, source: Uri): String? = runCatching {
    val temporary = File(context.filesDir, HOME_WALLPAPER_TEMP_FILE)
    temporary.delete()

    context.contentResolver.openInputStream(source)?.use { input ->
        temporary.outputStream().use { output ->
            val buffer = ByteArray(16 * 1024)
            var totalBytes = 0L
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                totalBytes += count
                check(totalBytes <= HOME_WALLPAPER_MAX_FILE_BYTES) {
                    "Selected image exceeds the size limit"
                }
                output.write(buffer, 0, count)
            }
        }
    } ?: error("Unable to open selected image")

    check(temporary.length() > 0L) { "Selected image is empty" }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(temporary.absolutePath, bounds)
    check(isValidHomeWallpaperDimensions(bounds.outWidth, bounds.outHeight)) {
        "Selected file is not a supported image or its dimensions are too large"
    }

    temporary.absolutePath
}.getOrElse {
    File(context.filesDir, HOME_WALLPAPER_TEMP_FILE).delete()
    null
}

internal fun commitStagedHomeWallpaper(context: Context, stagedPath: String): String? = runCatching {
    val temporary = File(stagedPath)
    require(temporary.parentFile?.canonicalFile == context.filesDir.canonicalFile)
    require(temporary.name == HOME_WALLPAPER_TEMP_FILE && temporary.isFile && temporary.length() > 0L)

    val target = File(context.filesDir, HOME_WALLPAPER_FILE)
    try {
        Files.move(
            temporary.toPath(),
            target.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE
        )
    } catch (_: Exception) {
        Files.move(
            temporary.toPath(),
            target.toPath(),
            StandardCopyOption.REPLACE_EXISTING
        )
    }
    target.absolutePath
}.getOrElse {
    File(context.filesDir, HOME_WALLPAPER_TEMP_FILE).delete()
    null
}

internal fun discardStagedHomeWallpaper(context: Context, stagedPath: String?) {
    if (stagedPath == null) return
    runCatching {
        val staged = File(stagedPath)
        if (staged.parentFile?.canonicalFile == context.filesDir.canonicalFile &&
            staged.name == HOME_WALLPAPER_TEMP_FILE
        ) {
            staged.delete()
        }
    }
}

internal fun loadHomeWallpaper(context: Context, path: String): androidx.compose.ui.graphics.ImageBitmap? =
    runCatching {
        val file = File(path)
        require(file.parentFile?.canonicalFile == context.filesDir.canonicalFile)
        require(file.name == HOME_WALLPAPER_FILE && file.isFile)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(file)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val width = info.size.width
                val height = info.size.height
                val scale = minOf(
                    1f,
                    HOME_WALLPAPER_MAX_DIMENSION.toFloat() / maxOf(width, height)
                )
                decoder.setTargetSize(
                    (width * scale).toInt().coerceAtLeast(1),
                    (height * scale).toInt().coerceAtLeast(1)
                )
            }.asImageBitmap()
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            require(bounds.outWidth > 0 && bounds.outHeight > 0)

            var sampleSize = 1
            while (
                maxOf(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) >
                HOME_WALLPAPER_MAX_DIMENSION
            ) {
                sampleSize *= 2
            }
            BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
                }
            )?.asImageBitmap()
        }
    }.getOrNull()

internal fun clearHomeWallpaper(context: Context) {
    File(context.filesDir, HOME_WALLPAPER_FILE).delete()
    File(context.filesDir, HOME_WALLPAPER_TEMP_FILE).delete()
}
