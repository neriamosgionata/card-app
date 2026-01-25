package com.cardapp.presentation.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.cardapp.domain.model.CodeType
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix

@Composable
fun BarcodeImage(
    value: String,
    codeType: CodeType,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White,
    foregroundColor: Color = Color.Black
) {
    val bitmap = remember(value, codeType) {
        generateBarcodeBitmap(
            content = value,
            codeType = codeType,
            width = 800,
            height = if (codeType == CodeType.QR_CODE) 800 else 400,
            backgroundColor = android.graphics.Color.WHITE,
            foregroundColor = android.graphics.Color.BLACK
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        bitmap?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Barcode for $value",
                modifier = Modifier
                    .fillMaxSize()
                    .aspectRatio(
                        if (codeType == CodeType.QR_CODE) 1f else 2f
                    ),
                contentScale = ContentScale.Fit
            )
        }
    }
}

fun generateBarcodeBitmap(
    content: String,
    codeType: CodeType,
    width: Int,
    height: Int,
    backgroundColor: Int = android.graphics.Color.WHITE,
    foregroundColor: Int = android.graphics.Color.BLACK
): Bitmap? {
    return try {
        val format = CodeType.toZxingFormat(codeType) ?: BarcodeFormat.QR_CODE
        val bitMatrix: BitMatrix = MultiFormatWriter().encode(
            content,
            format,
            width,
            height
        )

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(
                    x, y,
                    if (bitMatrix[x, y]) foregroundColor else backgroundColor
                )
            }
        }
        bitmap
    } catch (e: Exception) {
        null
    }
}
