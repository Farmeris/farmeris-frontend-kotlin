package com.farmeris.mobile.products.viewer.api

import com.farmeris.mobile.products.model.ProductResponseDto
import com.farmeris.mobile.products.model.PublicUserInfoDto
import retrofit2.http.GET
import retrofit2.http.Path

interface ViewerProductsApi {
    @GET("products/get/user/{userId}")
    suspend fun listProductsBySeller(@Path("userId") userId: String): List<ProductResponseDto>

    @GET("products/get/{productId}")
    suspend fun getProduct(@Path("productId") productId: String): ProductResponseDto

    @GET("users/list_all_users_public")
    suspend fun listAllUsersPublic(): List<PublicUserInfoDto>
}
