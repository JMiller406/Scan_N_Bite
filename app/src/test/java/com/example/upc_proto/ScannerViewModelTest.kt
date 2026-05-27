package com.example.upc_proto

import org.junit.Assert.assertEquals
import org.junit.Test

class ScannerViewModelTest {

    @Test
    fun onBarcodeDetected_updatesScannedBarcodeState() {
        // 1. Arrange: Create the ViewModel
        val viewModel = ScannerViewModel()
        val testBarcode = "0064144030357"

        // 2. Act: Call the function as if a barcode was scanned
        // We pass an empty callback { } because we don't need to update UI in a unit test
        viewModel.onBarcodeDetected(testBarcode) { }

        // 3. Assert: Verify the state inside the ViewModel matches our test barcode
        assertEquals(testBarcode, viewModel.scannedBarcode)
    }

    @Test
    fun initialState_isCorrect() {
        // Arrange & Act
        val viewModel = ScannerViewModel()

        // Assert
        // We updated the initial state to "" in the ViewModel
        assertEquals("", viewModel.scannedBarcode)
    }
}
