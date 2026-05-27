package com.example.upc_proto

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class FoodFactsTesting {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://world.openfoodfacts.org/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val service = retrofit.create(FoodApiService::class.java)

    @Test
    fun testNutellaScore_ShouldBe_E() = runBlocking {
        // Nutella is famously an 'e' (Red Octagon)
        val barcode = "009800802203"
        val response = service.getProduct(barcode)
        
        if (response.isSuccessful) {
            val score = response.body()?.product?.nutriScore
            println("Nutella Score: $score")
            assertEquals("e", score?.lowercase())
        }
    }

    @Test
    fun testWaterScore_ShouldBe_A() = runBlocking {
        // Water is always an 'a' (Green Circle)
        val barcode = "3068320115065" // Evian
        val response = service.getProduct(barcode)
        
        if (response.isSuccessful) {
            val score = response.body()?.product?.nutriScore
            println("Water Score: $score")
            assertEquals("a", score?.lowercase())
        }
    }

    @Test
    fun testCrackerScore_ShouldBe_C() = runBlocking {
        // Plain crackers are often a 'c' (Yellow Triangle)
        val barcode = "3011360010041"
        val response = service.getProduct(barcode)
        
        if (response.isSuccessful) {
            val score = response.body()?.product?.nutriScore
            println("Cracker Score: $score")
            assertEquals("c", score?.lowercase())
        }
    }
}
