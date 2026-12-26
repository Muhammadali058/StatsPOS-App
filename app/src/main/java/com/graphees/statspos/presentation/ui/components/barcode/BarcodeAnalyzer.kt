package com.graphees.statspos.presentation.ui.components.barcode

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toComposeRect
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage


class BarcodeAnalyzer(
    private val onBarcodeScanned: (String) -> Unit
) : ImageAnalysis.Analyzer, AutoCloseable {

    private var lastValue: String? = null
    private var sameCount = 0

    @Volatile
    private var isScanned = false

    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .build()
    )

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (isScanned) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image ?: run {
            imageProxy.close()
            return
        }

        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val image = InputImage.fromMediaImage(mediaImage, rotationDegrees)

        // cropRect is the part of the image that is visible on screen
        val scanBox = scanBoxIn(
            rotateToUpright(
                rect = imageProxy.cropRect.toComposeRect(),
                imageWidth = imageProxy.width,
                imageHeight = imageProxy.height,
                rotationDegrees = rotationDegrees
            )
        )

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                // Ignore late results after a scan or after close()
                if (isScanned) return@addOnSuccessListener

                val value = findInScanBox(barcodes, scanBox)?.rawValue
                    ?: return@addOnSuccessListener

                if (value == lastValue) {
                    sameCount++
                } else {
                    lastValue = value
                    sameCount = 1
                }

                // Require same barcode in 3 consecutive frames
                if (sameCount >= 3) {
                    isScanned = true
                    onBarcodeScanned(value)
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    // The barcode whose center is inside the box; if there are several, the most central one
    private fun findInScanBox(barcodes: List<Barcode>, scanBox: Rect): Barcode? =
        barcodes
            .mapNotNull { barcode ->
                barcode.boundingBox?.let { barcode to it.toComposeRect().center }
            }
            .filter { (_, center) -> scanBox.contains(center) }
            .minByOrNull { (_, center) -> (center - scanBox.center).getDistanceSquared() }
            ?.first

    override fun close() {
        isScanned = true
        scanner.close()
    }
}
