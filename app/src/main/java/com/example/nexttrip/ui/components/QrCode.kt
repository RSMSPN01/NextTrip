package com.example.nexttrip.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import androidx.compose.foundation.layout.size
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun QrCode(content: String, modifier: Modifier = Modifier, size: Dp = 200.dp) {
    val px = with(LocalDensity.current) { size.roundToPx() }
    val bitmap = remember(content, px) {
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, px, px)
        createBitmap(px, px).also { bmp ->
            for (x in 0 until px) for (y in 0 until px) {
                bmp[x, y] = if (matrix[x, y]) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
            }
        }.asImageBitmap()
    }
    Image(bitmap, contentDescription = "Booking QR code", modifier = modifier.size(size))
}
