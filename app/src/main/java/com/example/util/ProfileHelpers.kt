package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.max

object ProfileImageHelper {

    /**
     * Loads a Uri safely, respects EXIF orientation, and scales down to <= 1280px max dimension
     * to keep memory usage tight on all devices.
     */
    suspend fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            val maxRaw = max(boundsOpts.outWidth, boundsOpts.outHeight)
            while (maxRaw / sampleSize > 1280) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val rotation = readExifRotation(context, uri)
            if (rotation != 0f) {
                val matrix = Matrix().apply { postRotate(rotation) }
                val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                if (rotated != decoded) decoded.recycle()
                rotated
            } else {
                decoded
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Loads the saved local avatar on a background thread with safe memory bounds for re-cropping.
     */
    suspend fun loadExistingAvatarForCrop(path: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val file = File(path)
            if (!file.isFile || file.length() <= 0L) return@withContext null
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
            var sampleSize = 1
            val maxRaw = max(boundsOpts.outWidth, boundsOpts.outHeight)
            while (maxRaw / sampleSize > 1024) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
        } catch (_: Exception) {
            null
        }
    }

    private fun readExifRotation(context: Context, uri: Uri): Float {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (_: Exception) {
            0f
        }
    }

    /**
     * Renders the exact visible square region inside the crop circle onto a crisp 512x512 JPEG
     * inside internal app storage using an atomic rename so the file is never half-written.
     */
    suspend fun saveCroppedAvatar(
        context: Context,
        source: Bitmap,
        cropBoxPx: Float,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ): String? = withContext(Dispatchers.IO) {
        val outSize = 512
        val output = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(output)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

            // Match Compose base Cover math: scale so shortest side fills cropBoxPx
            val minDim = source.width.coerceAtMost(source.height).toFloat().coerceAtLeast(1f)
            val baseScale = cropBoxPx / minDim
            val totalScale = baseScale * scale
            val outFactor = outSize.toFloat() / cropBoxPx.coerceAtLeast(1f)

            val matrix = Matrix().apply {
                postTranslate(-source.width / 2f, -source.height / 2f)
                postScale(totalScale * outFactor, totalScale * outFactor)
                postTranslate(
                    (outSize / 2f) + (offsetX * outFactor),
                    (outSize / 2f) + (offsetY * outFactor)
                )
            }
            canvas.drawBitmap(source, matrix, paint)

            val tmpFile = File(context.filesDir, "profile_avatar.jpg.tmp")
            val outFile = File(context.filesDir, "profile_avatar.jpg")
            FileOutputStream(tmpFile).use { fos ->
                output.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                fos.flush()
            }
            if (!tmpFile.renameTo(outFile)) {
                tmpFile.copyTo(outFile, overwrite = true)
                tmpFile.delete()
            }
            outFile.absolutePath
        } catch (_: Exception) {
            null
        } finally {
            output.recycle()
        }
    }
}

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchReadableLocation(context: Context): String? = withContext(Dispatchers.IO) {
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            var best: Location? = null
            for (provider in providers) {
                val loc = try {
                    lm.getLastKnownLocation(provider)
                } catch (_: SecurityException) {
                    null
                } catch (_: Exception) {
                    null
                }
                if (loc != null && (best == null || loc.time > best.time)) {
                    best = loc
                }
            }
            val location = best ?: return@withContext null

            val geoLabel = try {
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val list = if (Build.VERSION.SDK_INT >= 33) {
                        geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    } else {
                        geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    }
                    val addr = list?.firstOrNull()
                    val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
                    val country = addr?.countryName
                    when {
                        !city.isNullOrBlank() && !country.isNullOrBlank() -> "$city, $country"
                        !country.isNullOrBlank() -> country
                        else -> null
                    }
                } else null
            } catch (_: Exception) {
                null
            }

            geoLabel ?: String.format(Locale.US, "%.2f°, %.2f°", location.latitude, location.longitude)
        } catch (_: Exception) {
            null
        }
    }
}
