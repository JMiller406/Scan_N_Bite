package com.example.upc_proto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// @JsonClass generates a small "helper" file so the app doesn't have to use reflection (Better performance!)
@JsonClass(generateAdapter = true)
data class ProductResponse(
    val status: Int,
    val product: ProductInfo?
)

@JsonClass(generateAdapter = true)
data class ProductInfo(
    // Moshi's equivalent to @SerializedName
    @Json(name = "product_name")
    val productDescription: String?,

    val brands: String?,
    
    @Json(name = "nutriscore_grade")
    val nutriScore: String?,

    @Json(name = "allergens_tags")
    val allergens: List<String>?,

    @Json(name = "ingredients_text")
    val ingredientsText: String?
)
