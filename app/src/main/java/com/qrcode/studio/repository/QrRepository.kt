package com.qrcode.studio.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.HashMap

class QrRepository(private val context: Context) {

    /**
     * Generate QR code bitmap from text content
     */
    suspend fun generateQrBitmap(
        text: String,
        size: Int = 512,
        fgColor: Int = Color.BLACK,
        bgColor: Int = Color.WHITE
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        try {
            val hints = HashMap<EncodeHintType, Any>()
            hints[EncodeHintType.MARGIN] = 2
            hints[EncodeHintType.CHARACTER_SET] = "UTF-8"

            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size, hints)

            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
            for (x in 0 until size) {
                for (y in 0 until size) {
                    bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) fgColor else bgColor)
                }
            }

            Result.success(bitmap)
        } catch (e: WriterException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Build WiFi QR string
     */
    fun buildWifiQrData(ssid: String, password: String, encryption: String): String {
        return "WIFI:T:${encryption};S:$ssid;P:$password;;"
    }

    /**
     * Build email QR string
     */
    fun buildEmailQrData(email: String, subject: String, body: String): String {
        val encodedSubject = UriUtil.urlEncode(subject)
        val encodedBody = UriUtil.urlEncode(body)
        return "mailto:$email?subject=$encodedSubject&body=$encodedBody"
    }

    /**
     * Build vCard QR data
     */
    fun buildVcardQrData(
        firstName: String, lastName: String, organization: String,
        phone: String, email: String, website: String
    ): String {
        val vcard = StringBuilder()
        vcard.append("BEGIN:VCARD\nVERSION:3.0\n")
        vcard.append("N:$lastName;$firstName\n")
        vcard.append("FN:$firstName $lastName\n")
        if (organization.isNotBlank()) vcard.append("ORG:$organization\n")
        if (phone.isNotBlank()) vcard.append("TEL:$phone\n")
        if (email.isNotBlank()) vcard.append("EMAIL:$email\n")
        if (website.isNotBlank()) vcard.append("URL:$website\n")
        vcard.append("END:VCARD")
        return vcard.toString()
    }

    /**
     * Check if input is valid URL
     */
    fun isValidUrl(text: String): Boolean {
        return text.startsWith("http://", true) || text.startsWith("https://", true)
    }

    companion object {
        const val MIN_QR_SIZE = 200
        const val MAX_QR_SIZE = 1024
        const val DEFAULT_QR_SIZE = 400
    }
}

object UriUtil {
    fun urlEncode(input: String): String =
        java.net.URLEncoder.encode(input, "UTF-8").replace("+", "%20")
}
