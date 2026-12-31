package com.defaultuesr.defaulttool.data


import com.defaultuesr.defaulttool.i18n.Loc
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.toArgb
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.util.EnumMap
import kotlin.math.roundToInt

object ImageTools {

    fun loadBitmap(context: Context, uri: Uri, maxDimension: Int = 2048): Bitmap? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            val decoded = ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
            scaleBitmap(decoded, maxDimension)
        } else {
            @Suppress("DEPRECATION")
            val stream = context.contentResolver.openInputStream(uri) ?: return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            stream.use { BitmapFactory.decodeStream(it, null, bounds) }
            val ratio = maxOf(bounds.outWidth, bounds.outHeight).toFloat() / maxDimension
            val sample = if (ratio > 1f) ratio.toInt().coerceAtLeast(1) else 1
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, opts) }
            bmp?.let { scaleBitmap(it, maxDimension) }
        }
    }.getOrNull()

    private fun scaleBitmap(src: Bitmap, maxDimension: Int): Bitmap {
        val max = maxOf(src.width, src.height)
        if (max <= maxDimension) return src
        val scale = maxDimension.toFloat() / max
        return Bitmap.createScaledBitmap(
            src,
            (src.width * scale).roundToInt().coerceAtLeast(1),
            (src.height * scale).roundToInt().coerceAtLeast(1),
            true
        )
    }

    fun compress(src: Bitmap, quality: Int, maxDimension: Int): Bitmap {
        val scaled = scaleBitmap(src, maxDimension)
        val out = java.io.ByteArrayOutputStream()
        val fmt = if (scaled.hasAlpha()) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
        scaled.compress(fmt, quality.coerceIn(5, 100), out)
        return BitmapFactory.decodeByteArray(out.toByteArray(), 0, out.size()) ?: scaled
    }

    fun splitGrid(src: Bitmap, grid: Int = 3): List<Bitmap> {
        val w = src.width / grid
        val h = src.height / grid
        val result = mutableListOf<Bitmap>()
        for (row in 0 until grid) {
            for (col in 0 until grid) {
                val x = col * w
                val y = row * h
                val cw = if (col == grid - 1) src.width - x else w
                val ch = if (row == grid - 1) src.height - y else h
                result += Bitmap.createBitmap(src, x, y, cw, ch)
            }
        }
        return result
    }

    fun solidColor(width: Int, height: Int, argb: Int): Bitmap =
        Bitmap.createBitmap(width.coerceIn(16, 4096), height.coerceIn(16, 4096), Bitmap.Config.ARGB_8888)
            .apply { eraseColor(argb) }

    /** 提取主要颜色（量化桶统计） */
    fun dominantColors(src: Bitmap, limit: Int = 6): List<Int> {
        val small = scaleBitmap(src, 120)
        val buckets = HashMap<Int, Int>()
        for (y in 0 until small.height step 2) {
            for (x in 0 until small.width step 2) {
                val c = small.getPixel(x, y)
                if ((c ushr 24) < 200) continue
                val r = (Color.red(c) / 32) * 32
                val g = (Color.green(c) / 32) * 32
                val b = (Color.blue(c) / 32) * 32
                val key = Color.rgb(r, g, b)
                buckets[key] = (buckets[key] ?: 0) + 1
            }
        }
        return buckets.entries.sortedByDescending { it.value }.take(limit).map { it.key }
    }

    fun qrBitmap(content: String, size: Int = 512, fg: Int = Color.BLACK, bg: Int = Color.WHITE): Bitmap? = runCatching {
        if (content.isBlank()) return null
        val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java)
        hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
        hints[EncodeHintType.MARGIN] = 2
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        val bmp = Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                bmp.setPixel(x, y, if (matrix.get(x, y)) fg else bg)
            }
        }
        bmp
    }.getOrNull()

    fun hexToArgb(hex: String): Int? = runCatching {
        val clean = hex.trim().trimStart('#')
        require(clean.length == 6 || clean.length == 8) { Loc.t("需要 6 或 8 位十六进制") }
        val full = if (clean.length == 6) "FF$clean" else clean
        full.toLong(16).toInt()
    }.getOrNull()

    fun argbToHex(argb: Int, withAlpha: Boolean = false): String =
        if (withAlpha) "#%08X".format(argb) else "#%06X".format(argb and 0xFFFFFF)

    fun argbToRgb(argb: Int): String =
        "RGB(${Color.red(argb)}, ${Color.green(argb)}, ${Color.blue(argb)})"

    fun argbToHsl(argb: Int): String {
        val r = Color.red(argb) / 255f
        val g = Color.green(argb) / 255f
        val b = Color.blue(argb) / 255f
        val max = maxOf(r, g, b); val min = minOf(r, g, b)
        val l = (max + min) / 2f
        val d = max - min
        val h = when {
            d == 0f -> 0f
            max == r -> ((g - b) / d) % 6f
            max == g -> (b - r) / d + 2f
            else -> (r - g) / d + 4f
        } * 60f
        val s = if (d == 0f) 0f else d / (1f - kotlin.math.abs(2f * l - 1f))
        return "HSL(${h.roundToInt()}°, ${(s * 100).roundToInt()}%, ${(l * 100).roundToInt()}%)"
    }

    fun composeColorToArgb(color: androidx.compose.ui.graphics.Color): Int = color.toArgb()
}
