package com.qrcode.studio.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qrcode.studio.model.QrFormData
import com.qrcode.studio.model.QrType
import com.qrcode.studio.repository.QrContentBuilder
import com.qrcode.studio.repository.QrRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState {
    data object Idle : UiState
    data object Loading : UiState
    data class Success(val bitmap: Bitmap, val content: String) : UiState
    data class Error(val message: String) : UiState
}

data class QrConfig(
    val fgColor: Int = 0xFF1A1A2E.toInt(),
    val bgColor: Int = 0xFFFFFFFF.toInt(),
    val qrSize: Int = QrRepository.DEFAULT_SIZE,
    val margin: Int = QrRepository.DEFAULT_MARGIN
)

class QrGeneratorViewModel(
    private val repository: QrRepository = QrRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _selectedType = MutableStateFlow(QrType.TEXT)
    val selectedType: StateFlow<QrType> = _selectedType.asStateFlow()

    private val _form = MutableStateFlow(QrFormData())
    val form: StateFlow<QrFormData> = _form.asStateFlow()

    private val _config = MutableStateFlow(QrConfig())
    val config: StateFlow<QrConfig> = _config.asStateFlow()

    fun setType(type: QrType) {
        _selectedType.value = type
        dismissError()
    }

    fun updateForm(transform: (QrFormData) -> QrFormData) {
        _form.update(transform)
    }

    fun updateConfig(transform: QrConfig.() -> QrConfig) {
        _config.update { it.transform() }
    }

    fun generate() {
        if (_uiState.value is UiState.Loading) return

        val content = when (
            val result = QrContentBuilder.build(_selectedType.value, _form.value)
        ) {
            is QrContentBuilder.Result.Success -> result.content
            is QrContentBuilder.Result.Failure -> {
                _uiState.value = UiState.Error(result.message)
                return
            }
        }

        _uiState.value = UiState.Loading
        val config = _config.value

        viewModelScope.launch {
            repository.generateQrBitmap(
                content = content,
                size = config.qrSize,
                foregroundColor = config.fgColor,
                backgroundColor = config.bgColor,
                margin = config.margin
            ).fold(
                onSuccess = { bitmap ->
                    _uiState.value = UiState.Success(bitmap, content)
                },
                onFailure = { error ->
                    _uiState.value = UiState.Error(
                        error.message
                            ?: "Could not generate the QR code. Please try again."
                    )
                }
            )
        }
    }

    fun dismissError() {
        if (_uiState.value is UiState.Error) {
            _uiState.value = UiState.Idle
        }
    }

    fun reset() {
        _uiState.value = UiState.Idle
    }
}
