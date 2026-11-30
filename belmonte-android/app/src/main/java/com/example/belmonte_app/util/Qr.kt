package com.example.belmonte_app.util

import android.content.Context
import android.graphics.Bitmap
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

object QrGenerator {
    /** Genera el QR (bitmap) con el token único del viaje. */
    fun generar(texto: String, tamano: Int = 768, colorQr: Int = 0xFF0B2E52.toInt(), colorFondo: Int = 0xFFFFFFFF.toInt()): Bitmap {
        val matriz = QRCodeWriter().encode(
            texto, BarcodeFormat.QR_CODE, tamano, tamano, mapOf(EncodeHintType.MARGIN to 1)
        )
        val pixeles = IntArray(tamano * tamano) { i ->
            if (matriz.get(i % tamano, i / tamano)) colorQr else colorFondo
        }
        return Bitmap.createBitmap(pixeles, tamano, tamano, Bitmap.Config.ARGB_8888)
    }
}

object QrScanner {
    /** Abre el escáner de Google Play Services y entrega el valor leído del QR. */
    fun escanear(context: Context, onResultado: (String) -> Unit, onError: (String) -> Unit) {
        val opciones = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        GmsBarcodeScanning.getClient(context, opciones).startScan()
            .addOnSuccessListener { barcode ->
                val valor = barcode.rawValue
                if (valor.isNullOrBlank()) onError("El código QR está vacío") else onResultado(valor)
            }
            .addOnCanceledListener { /* el usuario cerró el escáner */ }
            .addOnFailureListener { e -> onError("No se pudo escanear el QR: ${e.localizedMessage ?: "error desconocido"}") }
    }
}
