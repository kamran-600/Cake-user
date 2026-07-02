package com.cakecom.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import com.user.chor.utils.ProgressDialogUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

class ImageCompressor(private val context: Context) {

    suspend fun compressImage(
        contentUri: Uri,
        compressionThreshold: Long
    ): ByteArray? {

        return withContext(Dispatchers.IO) {

                val mimeType = context.contentResolver.getType(contentUri)
                val inputBytes =
                    context.contentResolver.openInputStream(contentUri)?.use { inputStream ->
                        inputStream.readBytes()
                    } ?: return@withContext null

                ensureActive() // to handle job cancellation


                with(Dispatchers.Default) {

                    val bitmap = BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size)

                    ensureActive() // to handle job cancellation

                    // Retrieve EXIF metadata to check image orientation
                    val exifInterface = context.contentResolver.openInputStream(contentUri)?.use {
                        ExifInterface(it)
                    }

                    val orientation = exifInterface?.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    ) ?: ExifInterface.ORIENTATION_NORMAL

                    // Rotate the bitmap based on the EXIF orientation metadata
                    val rotatedBitmap = when (orientation) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> bitmap.rotateBitmap(90f)
                        ExifInterface.ORIENTATION_ROTATE_180 -> bitmap.rotateBitmap(180f)
                        ExifInterface.ORIENTATION_ROTATE_270 -> bitmap.rotateBitmap(270f)
                        else -> bitmap
                    }


                    val compressFormat = when (mimeType) {
                        "image/png" -> Bitmap.CompressFormat.PNG
                        "image/jpeg", "image/jpg" -> Bitmap.CompressFormat.JPEG
                        "image/webp" -> if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                            Bitmap.CompressFormat.WEBP_LOSSLESS
                        } else Bitmap.CompressFormat.WEBP

                        else -> Bitmap.CompressFormat.JPEG
                    }

                    var outputBytes: ByteArray
                    var quality = 90

                    do {
                        ByteArrayOutputStream().use { outputStream ->
                            rotatedBitmap.compress(compressFormat, quality, outputStream)
                            outputBytes = outputStream.toByteArray()
                            quality -= (quality * 0.1).roundToInt()
                        }
                    } while (isActive &&
                        outputBytes.size > compressionThreshold &&
                        quality > 5
                    )

                    outputBytes

                }

        }


    }

    private suspend fun Bitmap.rotateBitmap(angle: Float): Bitmap {
        return withContext(Dispatchers.Default) {
            // Create a matrix transformation for rotation
            val matrix = Matrix().apply { postRotate(angle) }

            // Create  and return a new rotated bitmap
            Bitmap.createBitmap(
                this@rotateBitmap,
                0,
                0,
                this@rotateBitmap.width,
                this@rotateBitmap.height,
                matrix,
                true
            )

        }
    }
}