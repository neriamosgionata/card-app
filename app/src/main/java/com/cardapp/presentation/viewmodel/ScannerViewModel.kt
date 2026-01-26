package com.cardapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardapp.domain.model.Code
import com.cardapp.domain.model.CodeType
import com.cardapp.domain.usecase.SaveCodeUseCase
import com.google.mlkit.vision.barcode.common.Barcode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScannerUiState(
    val isScanning: Boolean = true,
    val scannedCode: Code? = null,
    val savedCodeId: String? = null,
    val error: String? = null
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val saveCodeUseCase: SaveCodeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private var lastScannedValue: String? = null

    fun onBarcodeScanned(barcode: Barcode) {
        val rawValue = barcode.rawValue ?: return

        // Prevent duplicate scans of the same code
        if (rawValue == lastScannedValue) return
        lastScannedValue = rawValue

        val codeType = CodeType.fromMlKitFormat(barcode.format)
        val displayName = generateDisplayName(barcode)

        val code = Code(
            rawValue = rawValue,
            displayName = displayName,
            type = codeType
        )

        _uiState.update {
            it.copy(
                isScanning = false,
                scannedCode = code
            )
        }
    }

    fun saveScannedCode() {
        val code = _uiState.value.scannedCode ?: return

        viewModelScope.launch {
            try {
                saveCodeUseCase(code)
                _uiState.update {
                    it.copy(savedCodeId = code.id)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Failed to save code: ${e.message}")
                }
            }
        }
    }

    fun saveWithCustomName(displayName: String) {
        val scannedCode = _uiState.value.scannedCode ?: return
        val code = scannedCode.copy(
            displayName = displayName.ifBlank { scannedCode.displayName }
        )

        viewModelScope.launch {
            try {
                saveCodeUseCase(code)
                _uiState.update {
                    it.copy(savedCodeId = code.id)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Failed to save code: ${e.message}")
                }
            }
        }
    }

    fun resetScanner() {
        lastScannedValue = null
        _uiState.update {
            ScannerUiState()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun setError(message: String) {
        _uiState.update { it.copy(error = message) }
    }

    private fun generateDisplayName(barcode: Barcode): String {
        return when (barcode.valueType) {
            Barcode.TYPE_URL -> barcode.url?.title ?: barcode.rawValue?.take(30) ?: "URL"
            Barcode.TYPE_WIFI -> barcode.wifi?.ssid ?: "WiFi"
            Barcode.TYPE_CONTACT_INFO -> {
                barcode.contactInfo?.name?.formattedName
                    ?: barcode.contactInfo?.name?.first
                    ?: "Contact"
            }
            Barcode.TYPE_EMAIL -> barcode.email?.address?.take(30) ?: "Email"
            Barcode.TYPE_PHONE -> barcode.phone?.number ?: "Phone"
            Barcode.TYPE_SMS -> "SMS"
            Barcode.TYPE_GEO -> "Location"
            Barcode.TYPE_CALENDAR_EVENT -> barcode.calendarEvent?.summary ?: "Event"
            Barcode.TYPE_PRODUCT -> barcode.rawValue?.take(30) ?: "Product"
            Barcode.TYPE_ISBN -> "ISBN: ${barcode.rawValue}"
            else -> barcode.rawValue?.take(30) ?: "Scanned Code"
        }
    }
}
