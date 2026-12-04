// QrType enum with icon resources  
package com.qrcode.studio.model

enum class QrType(val label: String, val iconResId: Int) {
    TEXT("Text / URL", 0),
    WIFI("WiFi", 1),
    EMAIL("Email", 2),
    PHONE("Phone", 3),
    VCARD("vCard", 4);

    companion object {
        fun getIconDrawableId(index: Int): Int = when (index) {
            0 -> com.qrcode.studio.R.drawable.ic_text
            1 -> com.qrcode.studio.R.drawable.ic_wifi
            2 -> com.qrcode.studio.R.drawable.ic_email
            3 -> com.qrcode.studio.R.drawable.ic_phone
            4 -> com.qrcode.studio.R.drawable.ic_vcard
            else -> com.qrcode.studio.R.drawable.ic_text
        }
    }
}
