package com.example.upc_proto

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

// This is the "Librarian" (Repository)
// It handles all the networking logic so the ViewModel stays clean.
class FoodRepository {

    // Initialize Moshi with the Kotlin adapter factory for better data class support.
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // Initialize the Retrofit engine (The "Phone")
    // We use the .net staging URL as requested for development safety.
    // Switched from GSON to Moshi
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://world.openfoodfacts.net/")
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    // Create the service based on our FoodApiService Interface
    private val apiService = retrofit.create(FoodApiService::class.java)

    // This is the function the ViewModel will call to get food data
    suspend fun getProductInfo(barcode: String): ProductResponse? {
        return try {
            // We only ask for the specific fields we need to keep the app fast.
            // Added ingredients_text for more robust allergen matching.
            val fields = "product_name,brands,nutriscore_grade,allergens_tags,ingredients_text"
            val response = apiService.getProduct(barcode, fields)
            
            if (response.isSuccessful) {
                response.body() // Return the actual Nutella data!
            } else {
                null // API returned an error (like 404)
            }
        } catch (e: Exception) {
            null // Network failed (no internet)
        }
    }
}
