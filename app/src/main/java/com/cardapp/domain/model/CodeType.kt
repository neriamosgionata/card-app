package com.cardapp.domain.model

enum class CodeType(val displayName: String) {
    QR_CODE("QR Code"),
    AZTEC("Aztec"),
    CODABAR("Codabar"),
    CODE_39("Code 39"),
    CODE_93("Code 93"),
    CODE_128("Code 128"),
    DATA_MATRIX("Data Matrix"),
    EAN_8("EAN-8"),
    EAN_13("EAN-13"),
    ITF("ITF"),
    PDF_417("PDF 417"),
    UPC_A("UPC-A"),
    UPC_E("UPC-E"),
    UNKNOWN("Unknown");

    companion object {
        fun fromMlKitFormat(format: Int): CodeType {
            return when (format) {
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_QR_CODE -> QR_CODE
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_AZTEC -> AZTEC
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODABAR -> CODABAR
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_39 -> CODE_39
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_93 -> CODE_93
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_128 -> CODE_128
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_DATA_MATRIX -> DATA_MATRIX
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_8 -> EAN_8
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_13 -> EAN_13
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_ITF -> ITF
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_PDF417 -> PDF_417
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_A -> UPC_A
                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_E -> UPC_E
                else -> UNKNOWN
            }
        }

        fun toZxingFormat(codeType: CodeType): com.google.zxing.BarcodeFormat? {
            return when (codeType) {
                QR_CODE -> com.google.zxing.BarcodeFormat.QR_CODE
                AZTEC -> com.google.zxing.BarcodeFormat.AZTEC
                CODABAR -> com.google.zxing.BarcodeFormat.CODABAR
                CODE_39 -> com.google.zxing.BarcodeFormat.CODE_39
                CODE_93 -> com.google.zxing.BarcodeFormat.CODE_93
                CODE_128 -> com.google.zxing.BarcodeFormat.CODE_128
                DATA_MATRIX -> com.google.zxing.BarcodeFormat.DATA_MATRIX
                EAN_8 -> com.google.zxing.BarcodeFormat.EAN_8
                EAN_13 -> com.google.zxing.BarcodeFormat.EAN_13
                ITF -> com.google.zxing.BarcodeFormat.ITF
                PDF_417 -> com.google.zxing.BarcodeFormat.PDF_417
                UPC_A -> com.google.zxing.BarcodeFormat.UPC_A
                UPC_E -> com.google.zxing.BarcodeFormat.UPC_E
                UNKNOWN -> null
            }
        }

        val generatableTypes = listOf(
            QR_CODE,
            CODE_128,
            CODE_39,
            EAN_13,
            EAN_8,
            UPC_A,
            AZTEC,
            PDF_417,
            DATA_MATRIX
        )
    }
}
