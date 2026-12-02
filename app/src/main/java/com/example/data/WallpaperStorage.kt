package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ExtractedPhotoTheme(
    val wallpaperPath: String,
    val bgHex: Long,
    val accentHex: Long,
    val textHex: Long
)

object WallpaperStorage {

    private const val WALLPAPER_FILENAME = "keyboard_wallpaper.jpg"

    suspend fun savePickedImage(
        context: Context,
        uri: Uri,
        extractTheme: Boolean
    ): ExtractedPhotoTheme? = withContext(Dispatchers.IO) {
        runCatching {
            val maxDim = 1080
            val scaled: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    if (w > maxDim || h > maxDim) {
                        val scale = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
                        decoder.setTargetSize(
                            (w * scale).toInt().coerceAtLeast(1),
                            (h * scale).toInt().coerceAtLeast(1)
                        )
                    }
                }
            } else {
                val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                } ?: return@withContext null
                val scale = if (rawBitmap.width > maxDim || rawBitmap.height > maxDim) {
                    minOf(maxDim.toFloat() / rawBitmap.width, maxDim.toFloat() / rawBitmap.height)
                } else {
                    1f
                }
                val targetW = (rawBitmap.width * scale).toInt().coerceAtLeast(1)
                val targetH = (rawBitmap.height * scale).toInt().coerceAtLeast(1)
                if (scale < 1f) {
                    Bitmap.createScaledBitmap(rawBitmap, targetW, targetH, true).also {
                        rawBitmap.recycle()
                    }
                } else {
                    rawBitmap
                }
            }

            val outFile = File(context.filesDir, WALLPAPER_FILENAME)
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
            }

            val bgAndAccent = if (extractTheme) extractColors(scaled) else Pair(0xFF0E1B2EL, 0xFF38BDF8L)
            scaled.recycle()

            ExtractedPhotoTheme(
                wallpaperPath = "${outFile.absolutePath}?t=${System.currentTimeMillis()}",
                bgHex = bgAndAccent.first,
                accentHex = bgAndAccent.second,
                textHex = 0xFFF8FAFC
            )
        }.getOrNull()
    }

    fun clearWallpaper(context: Context) {
        runCatching {
            File(context.filesDir, WALLPAPER_FILENAME).delete()
        }
    }

    suspend fun loadBitmap(pathWithQuery: String?): ImageBitmap? = withContext(Dispatchers.IO) {
        if (pathWithQuery.isNullOrBlank()) return@withContext null
        val cleanPath = pathWithQuery.substringBefore("?")
        val file = File(cleanPath)
        if (!file.exists()) return@withContext null
        runCatching {
            BitmapFactory.decodeFile(cleanPath)?.asImageBitmap()
        }.getOrNull()
    }

    private fun extractColors(bitmap: Bitmap): Pair<Long, Long> {
        val sample = Bitmap.createScaledBitmap(bitmap, 24, 24, true)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0
        var bestAccent = 0xFF38BDF8.toInt()
        var bestSat = -1f
        val hsv = FloatArray(3)

        for (y in 0 until sample.height) {
            for (x in 0 until sample.width) {
                val px = sample.getPixel(x, y)
                rSum += android.graphics.Color.red(px)
                gSum += android.graphics.Color.green(px)
                bSum += android.graphics.Color.blue(px)
                count++
                android.graphics.Color.colorToHSV(px, hsv)
                if (hsv[1] > bestSat && hsv[2] > 0.35f) {
                    bestSat = hsv[1]
                    bestAccent = px
                }
            }
        }
        sample.recycle()
        val avgR = ((rSum / count.coerceAtLeast(1)) * 0.45f).toInt().coerceIn(8, 120)
        val avgG = ((gSum / count.coerceAtLeast(1)) * 0.45f).toInt().coerceIn(8, 120)
        val avgB = ((bSum / count.coerceAtLeast(1)) * 0.45f).toInt().coerceIn(12, 135)
        val bgInt = android.graphics.Color.argb(255, avgR, avgG, avgB)
        return Pair(bgInt.toLong() and 0xFFFFFFFFL, bestAccent.toLong() and 0xFFFFFFFFL)
    }
}
