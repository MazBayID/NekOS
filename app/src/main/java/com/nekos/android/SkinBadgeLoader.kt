package com.nekos.android

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

private const val MAX_SKIN_BADGE_SOURCE_DIMENSION = 1024
private const val MAX_SKIN_BADGE_SOURCE_PIXELS = 1_048_576L
internal const val MAX_SKIN_BADGE_DECODE_DIMENSION = 128

internal fun isValidSkinBadgeDimensions(width: Int, height: Int): Boolean =
    width in 1..MAX_SKIN_BADGE_SOURCE_DIMENSION &&
        height in 1..MAX_SKIN_BADGE_SOURCE_DIMENSION &&
        width.toLong() * height.toLong() <= MAX_SKIN_BADGE_SOURCE_PIXELS

internal fun skinBadgeSampleSize(
    width: Int,
    height: Int,
    maxDimension: Int = MAX_SKIN_BADGE_DECODE_DIMENSION
): Int {
    if (width <= 0 || height <= 0 || maxDimension <= 0) return 1
    var sampleSize = 1
    while (maxOf(width / sampleSize, height / sampleSize) > maxDimension) {
        sampleSize *= 2
    }
    return sampleSize
}

/** Loads one validated skin badge; callers should run this function on Dispatchers.IO. */
internal fun loadSkinBadgeIcon(
    context: Context,
    skin: InstalledSkin,
    repository: SkinRepository
): ImageBitmap? {
    val bitmap = if (skin.isBuiltIn) {
        decodeBadgeAsset(context, "skins/default/components/tag_badge/badge_cat.webp")
    } else {
        val directory = repository.installedSkinDirectory(skin.id) ?: return null
        val root = File(context.applicationContext.filesDir, "skins").canonicalFile
        if (directory.parentFile != root) return null

        val badgeFile = File(directory, "components/tag_badge/badge_cat.webp").canonicalFile
        if (!badgeFile.path.startsWith(directory.path + File.separator) || !badgeFile.isFile) {
            return null
        }
        decodeBadgeFile(badgeFile)
    }
    return bitmap?.asImageBitmap()
}

private fun decodeBadgeAsset(context: Context, path: String): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
    if (!isValidSkinBadgeDimensions(bounds.outWidth, bounds.outHeight)) return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = skinBadgeSampleSize(bounds.outWidth, bounds.outHeight)
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    return context.assets.open(path).use { BitmapFactory.decodeStream(it, null, options) }
}

private fun decodeBadgeFile(file: File): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (!isValidSkinBadgeDimensions(bounds.outWidth, bounds.outHeight)) return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = skinBadgeSampleSize(bounds.outWidth, bounds.outHeight)
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    return BitmapFactory.decodeFile(file.absolutePath, options)
}
