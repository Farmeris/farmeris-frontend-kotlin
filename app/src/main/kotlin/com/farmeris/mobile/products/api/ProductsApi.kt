package com.farmeris.mobile.products.api

import com.farmeris.mobile.products.model.ProductResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

interface ProductsApi {
    @GET("products/get/user/{userId}")
    suspend fun listProductsBySeller(@Path("userId") userId: String): List<ProductResponseDto>

    @GET("products/get/{productId}")
    suspend fun getProduct(@Path("productId") productId: String): ProductResponseDto
}
