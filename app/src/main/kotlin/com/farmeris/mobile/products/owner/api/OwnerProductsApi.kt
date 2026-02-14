package com.farmeris.mobile.products.owner.api

import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.ProductResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface OwnerProductsApi {
    @POST("products")
    suspend fun createProduct(@Body payload: CreateProductRequestDto): ProductResponseDto

    @Multipart
    @POST("products/{productId}/images")
    suspend fun addGalleryImages(
        @Path("productId") productId: String,
        @Part images: List<MultipartBody.Part>,
    ): ProductResponseDto

    @Multipart
    @POST("products/{productId}/card-image")
    suspend fun addCardImage(
        @Path("productId") productId: String,
        @Part image: MultipartBody.Part,
    ): ProductResponseDto
}
