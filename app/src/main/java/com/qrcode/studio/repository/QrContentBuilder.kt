package com.qrcode.studio.repository

import com.qrcode.studio.model.QrFormData
import com.qrcode.studio.model.QrType
import java.net.URLEncoder

/**
 * Builds the payload that is encoded inside a QR code.
 *
 * This class is pure Kotlin so every format can be verified with fast JVM unit
 * tests. Escaping follows the de-facto ZXing / Wi-Fi / vCard conventions so the
 * generated codes work with common scanner apps.
 */
object QrContentBuilder {

    sealed interface Result {
        data class Success(val content: String) : Result
        data class Failure(val message: String) : Result
    }

    fun build(type: QrType, form: QrFormData): Result = when (type) {
        QrType.TEXT -> buildText(form.text)
        QrType.WIFI -> buildWifi(form)
        QrType.EMAIL -> buildEmail(form)
        QrType.PHONE -> buildPhone(form)
        QrType.VCARD -> buildVcard(form)
    }

    private fun buildText(text: String): Result {
        val value = text.trim()
        return if (value.isEmpty()) {
            Result.Failure("Enter some text or a URL first.")
        } else {
            Result.Success(value)
        }
    }

    private fun buildWifi(form: QrFormData): Result {
        val ssid = form.wifiSsid.trim()
        if (ssid.isEmpty()) {
            return Result.Failure("Enter the Wi-Fi network name (SSID).")
        }

        val security = when (form.wifiEncryption.uppercase()) {
            "WEP" -> "WEP"
            "NOPASS", "NONE", "OPEN" -> "nopass"
            else -> "WPA"
        }
        val password = if (security == "nopass") "" else escapeWifi(form.wifiPassword)

        return Result.Success(
            "WIFI:T:$security;S:${escapeWifi(ssid)};P:$password;;"
        )
    }

    private fun buildEmail(form: QrFormData): Result {
        val address = form.emailAddress.trim()
        if (!isValidEmail(address)) {
            return Result.Failure("Enter a valid email address.")
        }

        val query = buildList {
            if (form.emailSubject.isNotBlank()) {
                add("subject=${urlEncode(form.emailSubject.trim())}")
            }
            if (form.emailBody.isNotBlank()) {
                add("body=${urlEncode(form.emailBody.trim())}")
            }
        }

        val content = if (query.isEmpty()) {
            "mailto:$address"
        } else {
            "mailto:$address?${query.joinToString("&")}"
        }
        return Result.Success(content)
    }

    private fun buildPhone(form: QrFormData): Result {
        val raw = form.phoneNumber.trim()
        val normalized = raw.replace(Regex("[\\s()\\-.]"), "")
        if (normalized.count { it.isDigit() } < 3) {
            return Result.Failure("Enter a valid phone number.")
        }
        return Result.Success("tel:$normalized")
    }

    private fun buildVcard(form: QrFormData): Result {
        val first = form.vcardFirstName.trim()
        val last = form.vcardLastName.trim()
        if (first.isEmpty() && last.isEmpty()) {
            return Result.Failure("Enter at least a first or last name.")
        }

        val displayName = listOf(first, last)
            .filter { it.isNotEmpty() }
            .joinToString(" ")

        val card = buildString {
            append("BEGIN:VCARD\r\n")
            append("VERSION:3.0\r\n")
            append("N:${escapeVcard(last)};${escapeVcard(first)};;;\r\n")
            append("FN:${escapeVcard(displayName)}\r\n")
            if (form.vcardOrganization.isNotBlank()) {
                append("ORG:${escapeVcard(form.vcardOrganization.trim())}\r\n")
            }
            if (form.vcardPhone.isNotBlank()) {
                append("TEL;TYPE=CELL:${escapeVcard(form.vcardPhone.trim())}\r\n")
            }
            if (form.vcardEmail.isNotBlank()) {
                append("EMAIL:${escapeVcard(form.vcardEmail.trim())}\r\n")
            }
            if (form.vcardWebsite.isNotBlank()) {
                append("URL:${escapeVcard(form.vcardWebsite.trim())}\r\n")
            }
            append("END:VCARD")
        }
        return Result.Success(card)
    }

    private fun escapeWifi(value: String): String = buildString {
        value.forEach { character ->
            when (character) {
                '\\', ';', ',', ':', '"' -> append('\\').append(character)
                else -> append(character)
            }
        }
    }

    private fun escapeVcard(value: String): String = buildString {
        value.forEach { character ->
            when (character) {
                '\\' -> append("\\\\")
                ';' -> append("\\;")
                ',' -> append("\\,")
                '\n' -> append("\\n")
                '\r' -> Unit
                else -> append(character)
            }
        }
    }

    private fun urlEncode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name()).replace("+", "%20")

    private fun isValidEmail(value: String): Boolean =
        value.isNotEmpty() && EMAIL_REGEX.matches(value)

    private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
}
