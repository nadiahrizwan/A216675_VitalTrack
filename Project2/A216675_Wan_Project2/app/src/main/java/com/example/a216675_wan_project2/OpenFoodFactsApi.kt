package com.example.a216675_wan_project2.data

import retrofit2.http.GET
import retrofit2.http.Path

data class OpenFoodProduct(
    val status: Int = 0,
    val product: ProductDetail? = null
)

data class ProductDetail(
    val product_name: String? = null,
    val brands: String? = null,
    val nutriments: Nutriments? = null,
    val image_url: String? = null
)

data class Nutriments(
    val energy_kcal_100g: Float? = null,
    val energy_100g: Float? = null,          // kJ fallback
    val energyKcal100g: Float? = null,
    val proteins_100g: Float? = null,
    val carbohydrates_100g: Float? = null,
    val fat_100g: Float? = null
)

interface OpenFoodFactsApi {
    @GET("api/v0/product/{barcode}.json")
    suspend fun getProduct(@Path("barcode") barcode: String): OpenFoodProduct
}