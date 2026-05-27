package com.example.upc_proto

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage


// This class acts as a filter that looks at every camera frame
class BarcodeScanner (
    private val onBarcodeDetected: (String) -> Unit // Callback to send data back to the UI
) : ImageAnalysis.Analyzer {



    private val options = BarcodeScannerOptions.Builder()
        // Tell ML Kit to focus only on UPC and EAN formats for faster/better detection
        .setBarcodeFormats(
            Barcode.FORMAT_UPC_A,
            Barcode.FORMAT_UPC_E,
            Barcode.FORMAT_EAN_13
        )
        .build()

    // Initialize the scanning engine with our options
    private val scanner = BarcodeScanning.getClient(options)

    // A 'permission slip' required by CameraX to use its experimental raw image property
    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        // Extract the raw image data from the camera frame
        val mediaImage = imageProxy.image

        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            // Start the background scanning process
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    for (barcode in barcodes) {
                        barcode.rawValue?.let { value -> 
                            onBarcodeDetected(value) // Send the number to the app
                        }
                    }
                }
                .addOnFailureListener { e ->
                    // ML Kit scanning failed for this frame
                }
                .addOnCompleteListener {
                    // Close the frame so the camera can send the next one
                    imageProxy.close()
                }
        } else {
            // If the frame was empty, we still have to close it
            imageProxy.close()
        }
    }
}
