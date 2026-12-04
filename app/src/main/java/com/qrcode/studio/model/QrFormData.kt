package com.qrcode.studio.model

/**
 * All user input needed to build any supported QR payload.
 *
 * Keeping the form data in one immutable class makes the ViewModel predictable
 * and the payload builder easy to unit test.
 */
data class QrFormData(
    val text: String = "",
    val wifiSsid: String = "",
    val wifiPassword: String = "",
    val wifiEncryption: String = "WPA",
    val emailAddress: String = "",
    val emailSubject: String = "",
    val emailBody: String = "",
    val phoneNumber: String = "",
    val vcardFirstName: String = "",
    val vcardLastName: String = "",
    val vcardOrganization: String = "",
    val vcardPhone: String = "",
    val vcardEmail: String = "",
    val vcardWebsite: String = ""
)
