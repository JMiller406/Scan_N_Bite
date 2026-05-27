package com.example.upc_proto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Data class to hold all scanning related information in one place
data class ScannerUiState(
    val scannedBarcode: String = "",
    val productName: String = "",
    val nutriScore: String = "",
    val storedAllergens: String = "",
    val isAllergenFound: Boolean = false,
    val matchedAllergen: String = "" // Tracks which specific word triggered the warning
)

class ScannerViewModel : ViewModel() {

    private val repository = FoodRepository()
    private val preferencesRepository = PreferencesRepository.get()

    // Private state that we can update inside the ViewModel
    private val _uiState = MutableStateFlow(ScannerUiState())
    
    // Public state that the UI can observe
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    // Backward compatibility getters for the Fragment (keeps things running)
    val scannedBarcode: String get() = uiState.value.scannedBarcode
    val productName: String get() = uiState.value.productName
    val nutriScore: String get() = uiState.value.nutriScore

    init {
        // Collect stored allergens from DataStore whenever they change
        viewModelScope.launch {
            preferencesRepository.storedAllergens.collectLatest { allergens ->
                _uiState.update { it.copy(storedAllergens = allergens) }
            }
        }
    }

    // Function for the UI to update the allergen list in DataStore
    fun setAllergens(allergens: String) {
        viewModelScope.launch {
            preferencesRepository.setStoredAllergens(allergens)
        }
    }

    // Logic for when a barcode is detected by the scanner
    fun onBarcodeDetected(barcode: String, onResult: () -> Unit) {
        if (barcode != uiState.value.scannedBarcode) {
            _uiState.update { it.copy(scannedBarcode = barcode) }
            fetchProductData(barcode, onResult)
        } else {
            // Even if it's the same barcode, we trigger the callback 
            // so the UI knows it can hide the "Fetching" message.
            onResult()
        }
    }

    private fun fetchProductData(barcode: String, onResult: () -> Unit) {
        viewModelScope.launch {
            val response = repository.getProductInfo(barcode)
            
            if (response?.status == 1) {
                val info = response.product
                
                // --- Allergen Matching Logic (Allergens + Full Ingredients) ---
                val apiAllergenTags = info?.allergens ?: emptyList()
                val ingredientsText = info?.ingredientsText?.lowercase() ?: ""
                
                val userAvoidList = uiState.value.storedAllergens
                    .split(",")
                    .map { it.trim().lowercase() }
                    .filter { it.isNotEmpty() }

                var firstMatchedWord = ""
                
                // Check if any user-avoided word is found in the tags OR the full ingredients text
                val matchFound = userAvoidList.any { word ->
                    val tagMatch = apiAllergenTags.any { tag -> tag.contains(word, ignoreCase = true) }
                    val ingredientMatch = ingredientsText.contains(word)
                    
                    if (tagMatch || ingredientMatch) {
                        firstMatchedWord = word
                    }
                    
                    tagMatch || ingredientMatch
                }

                _uiState.update {
                    it.copy(
                        productName = "${info?.brands ?: ""} - ${info?.productDescription ?: ""}",
                        nutriScore = info?.nutriScore ?: "",
                        isAllergenFound = matchFound,
                        matchedAllergen = firstMatchedWord
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        productName = "Product Not Found",
                        nutriScore = "",
                        isAllergenFound = false,
                        matchedAllergen = ""
                    )
                }
            }
            
            // Trigger the callback to let the UI hide the "Fetching" message
            onResult()
        }
    }

    // Resets the state for a brand new scan
    fun reset() {
        _uiState.update {
            it.copy(
                scannedBarcode = "",
                productName = "",
                nutriScore = "",
                isAllergenFound = false,
                matchedAllergen = ""
            )
        }
    }
}
