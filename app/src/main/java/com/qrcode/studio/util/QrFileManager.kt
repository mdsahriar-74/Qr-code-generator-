package com.qrcode.studio.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ImageFormat(
    val extension: String,
    val mimeType: String,
    val compressFormat: Bitmap.CompressFormat
) {
    PNG("png", "image/png", Bitmap.CompressFormat.PNG),
    JPG("jpg", "image/jpeg", Bitmap.CompressFormat.JPEG)
}

/**
 * Handles saving and sharing generated QR images.
 *
 * On Android 10+ files are written through MediaStore into
 * `Downloads/QR Studio` without any storage permission. On older versions the
 * caller requests WRITE_EXTERNAL_STORAGE before calling [saveToDownloads].
 */
object QrFileManager {

    fun saveToDownloads(
        context: Context,
        bitmap: Bitmap,
        format: ImageFormat
    ): Result<Uri> = runCatching {
        val fileName = "QR_Studio_${timestamp()}.${format.extension}"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveWithMediaStore(context, bitmap, format, fileName)
        } else {
            saveToLegacyDownloads(bitmap, format, fileName)
        }
    }

    fun createShareUri(
        context: Context,
        bitmap: Bitmap,
        format: ImageFormat = ImageFormat.PNG
    ): Result<Uri> = runCatching {
        val directory = File(context.cacheDir, "shared_qr").apply { mkdirs() }
        val file = File(directory, "QR_Studio_${timestamp()}.${format.extension}")
        FileOutputStream(file).use { output ->
            check(bitmap.compress(format.compressFormat, 100, output)) {
                "Could not write the image."
            }
        }
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun saveWithMediaStore(
        context: Context,
        bitmap: Bitmap,
        format: ImageFormat,
        fileName: String
    ): Uri {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_DOWNLOADS}/QR Studio"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create a file in Downloads.")

        try {
            resolver.openOutputStream(uri)?.use { output ->
                check(bitmap.compress(format.compressFormat, 100, output)) {
                    "Could not write the image."
                }
            } ?: error("Could not open the destination file.")

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return uri
        } catch (error: Throwable) {
            resolver.delete(uri, null, null)
            throw error
        }
    }

    @Suppress("DEPRECATION")
    private fun saveToLegacyDownloads(
        bitmap: Bitmap,
        format: ImageFormat,
        fileName: String
    ): Uri {
        val downloads = Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_DOWNLOADS
        )
        val directory = File(downloads, "QR Studio").apply { mkdirs() }
        val file = File(directory, fileName)
        FileOutputStream(file).use { output ->
            check(bitmap.compress(format.compressFormat, 95, output)) {
                "Could not write the image."
            }
        }
        return Uri.fromFile(file)
    }

    private fun timestamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
}
