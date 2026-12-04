package com.qrcode.studio.model

/**
 * The kinds of QR codes the app can create.
 *
 * [label] is used in accessibility descriptions, [shortLabel] on the compact
 * type selector in the UI.
 */
enum class QrType(
    val label: String,
    val shortLabel: String
) {
    TEXT("Text / URL", "Text"),
    WIFI("WiFi", "WiFi"),
    EMAIL("Email", "Email"),
    PHONE("Phone", "Phone"),
    VCARD("vCard", "vCard")
}
