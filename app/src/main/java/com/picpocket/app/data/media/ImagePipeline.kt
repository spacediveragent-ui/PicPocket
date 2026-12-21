package com.picpocket.app.data.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import android.media.ExifInterface
import com.picpocket.app.domain.ExportCropPreset
import com.picpocket.app.domain.VerticalColorTune
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Local-first image processing, sharpness scoring, vertical-tuned color polish,
 * aspect-ratio cropping, private storage persistence, MediaStore export, and sharing.
 */
object ImagePipeline {

    fun decodeSampledBitmapFromUri(context: Context, uri: Uri, maxDimension: Int = 1600): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDimension)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null

            val rotation = readExifRotation(context, uri)
            val rotated = if (rotation != 0) rotateBitmap(decoded, rotation.toFloat()) else decoded
            downscaleIfNeeded(rotated, maxDimension)
        } catch (_: Exception) {
            null
        }
    }

    fun decodeSampledBitmapFromPath(path: String, maxDimension: Int = 1600): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, boundsOpts)
            val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDimension)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeFile(path, decodeOpts) ?: return null
            val exif = ExifInterface(path)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            val deg = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            val rotated = if (deg != 0f) rotateBitmap(decoded, deg) else decoded
            downscaleIfNeeded(rotated, maxDimension)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Scales a bitmap cleanly under Firebase AI Logic inline payload limits (<20MB).
     */
    fun prepareForAiVision(bitmap: Bitmap, maxDimension: Int = 1024): Bitmap {
        return downscaleIfNeeded(bitmap, maxDimension)
    }

    fun savePrivateCapture(context: Context, bitmap: Bitmap, verticalId: String): File {
        val dir = File(context.filesDir, "captures").apply { mkdirs() }
        val file = File(dir, "picpocket_${verticalId}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        return file
    }

    fun estimateSharpness(bitmap: Bitmap): Float {
        val small = downscaleIfNeeded(bitmap, 240)
        val w = small.width
        val h = small.height
        val pixels = IntArray(w * h)
        small.getPixels(pixels, 0, w, 0, 0, w, h)

        var sum = 0.0
        var count = 0
        for (y in 2 until h - 2 step 3) {
            for (x in 2 until w - 2 step 3) {
                val c = luma(pixels[y * w + x])
                val r = luma(pixels[y * w + (x + 2)])
                val d = luma(pixels[(y + 2) * w + x])
                sum += kotlin.math.abs(c - r) + kotlin.math.abs(c - d)
                count++
            }
        }
        return if (count > 0) (sum / count).toFloat() else 0f
    }

    /**
     * Applies subtle, restrained pro-grade vertical tuning (warmth, micro-contrast,
     * neutral saturation, gentle lift) without cartoonish filter clipping.
     */
    fun applyVerticalPolish(source: Bitmap, tune: VerticalColorTune): Bitmap {
        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val satMatrix = ColorMatrix().apply { setSaturation(tune.saturationMultiplier) }

        val c = tune.contrastMultiplier
        val t = (-0.5f * c + 0.5f) * 255f + tune.brightnessOffset
        val rWarm = 1f + tune.warmthOffset
        val bCool = 1f - tune.warmthOffset * 0.6f

        val toneMatrix = ColorMatrix(
            floatArrayOf(
                c * rWarm, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c * bCool, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
        )

        val combined = ColorMatrix().apply {
            postConcat(satMatrix)
            postConcat(toneMatrix)
        }
        paint.colorFilter = ColorMatrixColorFilter(combined)
        canvas.drawBitmap(source, 0f, 0f, paint)
        return output
    }

    fun cropToPreset(source: Bitmap, preset: ExportCropPreset): Bitmap {
        val targetRatio = preset.aspectWidth / preset.aspectHeight
        val srcWidth = source.width.toFloat()
        val srcHeight = source.height.toFloat()
        val srcRatio = srcWidth / srcHeight

        val (cropW, cropH) = if (srcRatio > targetRatio) {
            (srcHeight * targetRatio).roundToInt() to srcHeight.roundToInt()
        } else {
            srcWidth.roundToInt() to (srcWidth / targetRatio).roundToInt()
        }

        val left = ((srcWidth - cropW) / 2f).roundToInt().coerceAtLeast(0)
        val top = ((srcHeight - cropH) / 2f).roundToInt().coerceAtLeast(0)
        return Bitmap.createBitmap(
            source,
            left,
            top,
            cropW.coerceAtMost(source.width - left),
            cropH.coerceAtMost(source.height - top)
        )
    }

    fun exportToGallery(
        context: Context,
        bitmap: Bitmap,
        verticalId: String,
        presetLabel: String
    ): Uri? {
        val safePreset = presetLabel.lowercase().replace(Regex("[^a-z0-9]+"), "_")
        val fileName = "PicPocket_${verticalId}_${safePreset}_${System.currentTimeMillis()}.jpg"
        val resolver = context.contentResolver

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PicPocket")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        } catch (_: Exception) {
            resolver.delete(uri, null, null)
            null
        }
    }

    fun createShareUri(
        context: Context,
        bitmap: Bitmap,
        verticalId: String,
        presetLabel: String
    ): Uri? {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safePreset = presetLabel.lowercase().replace(Regex("[^a-z0-9]+"), "_")
            val file = File(exportDir, "picpocket_${verticalId}_${safePreset}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (_: Exception) {
            null
        }
    }

    private fun readExifRotation(context: Context, uri: Uri): Int {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270
                    else -> 0
                }
            } ?: 0
        } catch (_: Exception) {
            0
        }
    }

    private fun rotateBitmap(source: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    private fun downscaleIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / maxSide
        val targetW = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var inSampleSize = 1
        while ((width / inSampleSize) > maxDimension * 1.6f || (height / inSampleSize) > maxDimension * 1.6f) {
            inSampleSize *= 2
        }
        return min(inSampleSize, 16)
    }

    private fun luma(pixel: Int): Int {
        val r = (pixel shr 16) and 0xFF
        val g = (pixel shr 8) and 0xFF
        val b = pixel and 0xFF
        return (0.299f * r + 0.587f * g + 0.114f * b).roundToInt()
    }
}
