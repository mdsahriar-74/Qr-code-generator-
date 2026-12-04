package com.qrcode.studio.repository

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Creates QR bitmaps on a background dispatcher so the UI stays responsive.
 */
class QrRepository {

    suspend fun generateQrBitmap(
        content: String,
        size: Int = DEFAULT_SIZE,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE,
        margin: Int = DEFAULT_MARGIN
    ): Result<Bitmap> = withContext(Dispatchers.Default) {
        runCatching {
            require(content.isNotBlank()) { "Content cannot be empty." }

            val targetSize = size.coerceIn(MIN_SIZE, MAX_SIZE)
            // The quiet zone is measured in QR modules, as required by the
            // spec. Four modules keeps codes reliable for every scanner.
            val quietZoneModules = margin.coerceIn(MIN_MODULES, MAX_MODULES)

            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to Charsets.UTF_8.name(),
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to quietZoneModules
            )

            val matrix = QRCodeWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                targetSize,
                targetSize,
                hints
            )

            val bitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(backgroundColor)

            val paint = Paint().apply {
                color = foregroundColor
                isAntiAlias = false
                style = Paint.Style.FILL
            }

            // Scale the whole module grid (including the quiet zone) so the
            // requested pixel size is filled exactly.
            val moduleScale = targetSize.toFloat() / matrix.width
            canvas.save()
            canvas.scale(moduleScale, moduleScale)
            for (y in 0 until matrix.height) {
                for (x in 0 until matrix.width) {
                    if (matrix.get(x, y)) {
                        canvas.drawRect(x.toFloat(), y.toFloat(), x + 1f, y + 1f, paint)
                    }
                }
            }
            canvas.restore()

            bitmap
        }.recoverCatching { error ->
            if (error is com.google.zxing.WriterException) {
                throw IllegalArgumentException(
                    "This content is too long for a QR code. Try a shorter value.",
                    error
                )
            }
            throw error
        }
    }

    companion object {
        const val MIN_SIZE = 200
        const val MAX_SIZE = 1024
        const val DEFAULT_SIZE = 512

        /** Quiet zone in QR modules. Four is the minimum required by the spec. */
        const val MIN_MODULES = 0
        const val MAX_MODULES = 8
        const val DEFAULT_MARGIN = 4
    }
}
