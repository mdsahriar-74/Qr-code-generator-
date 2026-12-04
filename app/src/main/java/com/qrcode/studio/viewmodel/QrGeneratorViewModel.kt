package com.qrcode.studio.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qrcode.studio.model.QrType
import com.qrcode.studio.repository.QrRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val bitmap: Bitmap) : UiState()
    data class Error(val message: String) : UiState()
}

data class QrConfig(
    val fgColor: Int = -0x1000000, // #1a1a2e
    val bgColor: Int = -1,         // #ffffff
    val dotStyle: String = "square",
    val cornerStyle: String = "square",
    val borderStyle: String = "none",
    val qrSize: Int = 400,
    val margin: Int = 20
)

class QrGeneratorViewModel(private val repository: QrRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _selectedType = MutableStateFlow(QrType.TEXT)
    val selectedType: StateFlow<QrType> = _selectedType.asStateFlow()

    private val _config = MutableStateFlow(QrConfig())
    val config: StateFlow<QrConfig> = _config.asStateFlow()

    // Text/URL inputs
    var textInput by mutableStateOf("")
    var wifiSsid by mutableStateOf("")
    var wifiPassword by mutableStateOf("")
    var wifiEncryption by mutableStateOf("WPA")
    var emailAddr by mutableStateOf("")
    var emailSubject by mutableStateOf("")
    var emailBody by mutableStateOf("")
    var phoneNumber by mutableStateOf("")
    var vcardFirst by mutableStateOf("")
    var vcardLast by mutableStateOf("")
    var vcardOrg by mutableStateOf("")
    var vcardPhone by mutableStateOf("")
    var vcardEmail by mutableStateOf("")
    var vcardWebsite by mutableStateOf("")

    fun setType(type: QrType) {
        _selectedType.value = type
    }

    fun updateConfig(update: QrConfig.() -> QrConfig) {
        _config.value = _config.value.update()
    }

    /**
     * Build QR code content based on selected type
     */
    private fun buildQrContent(): String? {
        return when (_selectedType.value) {
            QrType.TEXT -> {
                val t = textInput.trim()
                if (t.isEmpty()) null else t
            }
            QrType.WIFI -> {
                val ssid = wifiSsid.trim()
                if (ssid.isEmpty()) null
                else repository.buildWifiQrData(ssid, wifiPassword, wifiEncryption)
            }
            QrType.EMAIL -> {
                val email = emailAddr.trim()
                if (email.isEmpty()) null
                else repository.buildEmailQrData(email, emailSubject, emailBody)
            }
            QrType.PHONE -> {
                val phone = phoneNumber.trim()
                if (phone.isEmpty()) null
                else "tel:$phone"
            }
            QrType.VCARD -> {
                val first = vcardFirst.trim()
                val last = vcardLast.trim()
                if (first.isEmpty() && last.isEmpty()) null
                else repository.buildVcardQrData(
                    first, last, vcardOrg, vcardPhone, vcardEmail, vcardWebsite
                )
            }
        }
    }

    /**
     * Generate the QR code
     */
    fun generate() {
        val content = buildQrContent()
        if (content.isNullOrEmpty()) {
            _uiState.value = UiState.Error("Please enter some content first!")
            return
        }

        _uiState.value = UiState.Loading

        val cfg = _config.value
        viewModelScope.launch {
            repository.generateQrBitmap(content, cfg.qrSize, cfg.fgColor, cfg.bgColor)
                .fold(
                    onSuccess = { bitmap -> _uiState.value = UiState.Success(bitmap) },
                    onFailure = { error ->
                        _uiState.value = UiState.Error(error.message ?: "Failed to generate QR")
                    }
                )
        }
    }

    /**
     * Clear the generated QR
     */
    fun clear() {
        _uiState.value = UiState.Idle
    }
}
