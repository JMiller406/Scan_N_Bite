package com.example.upc_proto

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

interface FoodApiService {
    // We use @Query to only fetch the specific data points we need for speed
    @Headers("User-Agent: UPC_Proto - Android - Version 1.0 - jason.miller@msubillings.edu")
    @GET("api/v2/product/{barcode}.json")
    suspend fun getProduct(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String
    ): Response<ProductResponse>
}
