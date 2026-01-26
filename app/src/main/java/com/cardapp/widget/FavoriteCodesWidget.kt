package com.cardapp.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.room.Room
import com.cardapp.presentation.MainActivity
import com.cardapp.data.local.database.CardAppDatabase
import com.cardapp.data.local.entity.CodeEntity
import com.cardapp.domain.model.Code
import com.cardapp.domain.model.CodeType
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class FavoriteCodesWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val favoriteCodes = loadFavoriteCodes(context)

        provideContent {
            GlanceTheme {
                WidgetContent(
                    context = context,
                    codes = favoriteCodes
                )
            }
        }
    }

    private suspend fun loadFavoriteCodes(context: Context): List<Code> {
        return withContext(Dispatchers.IO) {
            try {
                val database = Room.databaseBuilder(
                    context.applicationContext,
                    CardAppDatabase::class.java,
                    CardAppDatabase.DATABASE_NAME
                ).build()
                val entities: List<CodeEntity> = database.codeDao().getFavoriteCodes().first()
                database.close()
                entities.take(5).map { entity: CodeEntity -> entity.toDomain() }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        codes: List<Code>
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .padding(12.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Favorite Codes",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (codes.isEmpty()) {
                Box(
                    modifier = GlanceModifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No favorites yet.\nStar codes to see them here!",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    )
                }
            } else {
                LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                    items(codes) { code ->
                        CodeItem(context = context, code = code)
                    }
                }
            }
        }
    }

    @Composable
    private fun CodeItem(context: Context, code: Code) {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = "OPEN_CODE"
            putExtra("codeId", code.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .cornerRadius(8.dp)
                .background(GlanceTheme.colors.surfaceVariant)
                .clickable(actionStartActivity(intent))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Generate small barcode thumbnail
            val bitmap = generateSmallBarcode(code.rawValue, code.type)
            if (bitmap != null) {
                Image(
                    provider = ImageProvider(bitmap),
                    contentDescription = code.displayName,
                    modifier = GlanceModifier
                        .size(40.dp)
                        .cornerRadius(4.dp)
                )
            } else {
                Box(
                    modifier = GlanceModifier
                        .size(40.dp)
                        .background(GlanceTheme.colors.primary)
                        .cornerRadius(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = code.displayName.take(1).uppercase(),
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.width(12.dp))

            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = code.displayName,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    ),
                    maxLines = 1
                )
                Text(
                    text = code.type.displayName,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 12.sp
                    )
                )
            }
        }
    }

    private fun generateSmallBarcode(content: String, codeType: CodeType): Bitmap? {
        return try {
            val format = when (codeType) {
                CodeType.QR_CODE -> BarcodeFormat.QR_CODE
                CodeType.AZTEC -> BarcodeFormat.AZTEC
                CodeType.CODABAR -> BarcodeFormat.CODABAR
                CodeType.CODE_39 -> BarcodeFormat.CODE_39
                CodeType.CODE_93 -> BarcodeFormat.CODE_93
                CodeType.CODE_128 -> BarcodeFormat.CODE_128
                CodeType.DATA_MATRIX -> BarcodeFormat.DATA_MATRIX
                CodeType.EAN_8 -> BarcodeFormat.EAN_8
                CodeType.EAN_13 -> BarcodeFormat.EAN_13
                CodeType.ITF -> BarcodeFormat.ITF
                CodeType.PDF_417 -> BarcodeFormat.PDF_417
                CodeType.UPC_A -> BarcodeFormat.UPC_A
                CodeType.UPC_E -> BarcodeFormat.UPC_E
                CodeType.UNKNOWN -> BarcodeFormat.QR_CODE
            }

            val size = 80
            val bitMatrix = MultiFormatWriter().encode(content, format, size, size)

            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)

            for (y in 0 until height) {
                for (x in 0 until width) {
                    pixels[y * width + x] = if (bitMatrix[x, y]) {
                        android.graphics.Color.BLACK
                    } else {
                        android.graphics.Color.WHITE
                    }
                }
            }

            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        } catch (e: Exception) {
            null
        }
    }
}

class FavoriteCodesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FavoriteCodesWidget()
}
