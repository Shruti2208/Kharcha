package com.example.kharcha.data.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.inject.Inject
import kotlin.math.roundToInt

internal const val MAX_EXPENSE_PHOTO_BYTES = 320 * 1024
private const val MAX_PHOTO_EDGE = 1_280

class ExpensePhotoReader @Inject constructor(@ApplicationContext context: Context) {
    private val resolver = context.contentResolver

    internal suspend fun read(uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                val (width, height) = fittedSize(info.size.width, info.size.height)
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.setTargetSize(width, height)
            }
        } else {
            readLegacyBitmap(uri)
        }
        try {
            encodeJpeg(bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    private fun readLegacyBitmap(uri: Uri): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0)
        var sample = 1
        val longestEdge = maxOf(bounds.outWidth, bounds.outHeight)
        while (longestEdge / sample > MAX_PHOTO_EDGE * 2) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Cannot decode expense photo")
        val (width, height) = fittedSize(decoded.width, decoded.height)
        val sized = Bitmap.createScaledBitmap(decoded, width, height, true)
        if (sized !== decoded) decoded.recycle()

        val orientation = try {
            resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            }
        } catch (_: IOException) {
            null
        }
        val transform = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    setRotate(90f)
                    postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    setRotate(-90f)
                    postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(-90f)
            }
        }
        val oriented = Bitmap.createBitmap(sized, 0, 0, sized.width, sized.height, transform, true)
        if (oriented !== sized) sized.recycle()
        return oriented
    }

    private fun encodeJpeg(bitmap: Bitmap): ByteArray {
        val opaque = if (bitmap.hasAlpha()) {
            Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888).also {
                Canvas(it).apply {
                    drawColor(Color.WHITE)
                    drawBitmap(bitmap, 0f, 0f, null)
                }
            }
        } else {
            bitmap
        }
        val output = ByteArrayOutputStream()
        try {
            for (quality in listOf(88, 75, 60, 45, 30, 20)) {
                output.reset()
                if (opaque.compress(Bitmap.CompressFormat.JPEG, quality, output) &&
                    output.size() in 1..MAX_EXPENSE_PHOTO_BYTES
                ) {
                    return output.toByteArray()
                }
            }
        } finally {
            if (opaque !== bitmap) opaque.recycle()
        }
        throw IOException("Cannot compress expense photo")
    }
}

private fun fittedSize(width: Int, height: Int): Pair<Int, Int> {
    val scale = (MAX_PHOTO_EDGE.toDouble() / maxOf(width, height)).coerceAtMost(1.0)
    return (width * scale).roundToInt().coerceAtLeast(1) to (height * scale).roundToInt().coerceAtLeast(1)
}

internal fun isValidExpensePhoto(jpeg: ByteArray): Boolean {
    if (jpeg.size !in 4..MAX_EXPENSE_PHOTO_BYTES) return false
    if (jpeg[jpeg.lastIndex - 1] != 0xff.toByte() || jpeg.last() != 0xd9.toByte()) return false
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, bounds)
    return bounds.outMimeType == "image/jpeg" &&
        bounds.outWidth in 1..MAX_PHOTO_EDGE && bounds.outHeight in 1..MAX_PHOTO_EDGE
}
