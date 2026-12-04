package com.qrcode.studio.repository

import com.qrcode.studio.model.QrFormData
import com.qrcode.studio.model.QrType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrContentBuilderTest {

    @Test
    fun `text is trimmed and accepted`() {
        val result = QrContentBuilder.build(
            QrType.TEXT,
            QrFormData(text = "  https://example.com  ")
        )
        assertEquals(
            "https://example.com",
            (result as QrContentBuilder.Result.Success).content
        )
    }

    @Test
    fun `blank text is rejected`() {
        val result = QrContentBuilder.build(QrType.TEXT, QrFormData(text = "   "))
        assertTrue(result is QrContentBuilder.Result.Failure)
    }

    @Test
    fun `wifi escapes special characters`() {
        val result = QrContentBuilder.build(
            QrType.WIFI,
            QrFormData(
                wifiSsid = "Cafe;Guest",
                wifiPassword = "p@ss;word:1",
                wifiEncryption = "WPA"
            )
        )
        assertEquals(
            "WIFI:T:WPA;S:Cafe\\;Guest;P:p@ss\\;word\\:1;;",
            (result as QrContentBuilder.Result.Success).content
        )
    }

    @Test
    fun `open wifi omits the password`() {
        val result = QrContentBuilder.build(
            QrType.WIFI,
            QrFormData(
                wifiSsid = "Open Network",
                wifiPassword = "ignored",
                wifiEncryption = "NOPASS"
            )
        )
        assertEquals(
            "WIFI:T:nopass;S:Open Network;P:;;",
            (result as QrContentBuilder.Result.Success).content
        )
    }

    @Test
    fun `email encodes subject and body`() {
        val result = QrContentBuilder.build(
            QrType.EMAIL,
            QrFormData(
                emailAddress = "hello@example.com",
                emailSubject = "Hello World",
                emailBody = "Line 1 & more"
            )
        )
        assertEquals(
            "mailto:hello@example.com?subject=Hello%20World&body=Line%201%20%26%20more",
            (result as QrContentBuilder.Result.Success).content
        )
    }

    @Test
    fun `invalid email is rejected`() {
        val result = QrContentBuilder.build(
            QrType.EMAIL,
            QrFormData(emailAddress = "not-an-email")
        )
        assertTrue(result is QrContentBuilder.Result.Failure)
    }

    @Test
    fun `phone number is normalised`() {
        val result = QrContentBuilder.build(
            QrType.PHONE,
            QrFormData(phoneNumber = "+880 (123) 456-7890")
        )
        assertEquals(
            "tel:+8801234567890",
            (result as QrContentBuilder.Result.Success).content
        )
    }

    @Test
    fun `vcard contains escaped fields`() {
        val result = QrContentBuilder.build(
            QrType.VCARD,
            QrFormData(
                vcardFirstName = "John",
                vcardLastName = "Doe",
                vcardOrganization = "Acme, Inc.",
                vcardPhone = "+123456",
                vcardEmail = "john@example.com",
                vcardWebsite = "https://example.com"
            )
        )
        val content = (result as QrContentBuilder.Result.Success).content
        assertTrue(content.startsWith("BEGIN:VCARD\r\nVERSION:3.0\r\n"))
        assertTrue(content.contains("N:Doe;John;;;\r\n"))
        assertTrue(content.contains("FN:John Doe\r\n"))
        assertTrue(content.contains("ORG:Acme\\, Inc.\r\n"))
        assertTrue(content.contains("TEL;TYPE=CELL:+123456\r\n"))
        assertTrue(content.contains("EMAIL:john@example.com\r\n"))
        assertTrue(content.contains("URL:https://example.com\r\n"))
        assertTrue(content.endsWith("END:VCARD"))
    }

    @Test
    fun `vcard without a name is rejected`() {
        val result = QrContentBuilder.build(
            QrType.VCARD,
            QrFormData(vcardFirstName = "  ", vcardLastName = "  ")
        )
        assertTrue(result is QrContentBuilder.Result.Failure)
    }
}
