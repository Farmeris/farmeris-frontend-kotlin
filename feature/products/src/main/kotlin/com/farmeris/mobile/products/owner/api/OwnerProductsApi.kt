package com.farmeris.mobile.products.owner.api

import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.ProductResponseDto
import com.farmeris.mobile.products.model.UpdateProductRequestDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface OwnerProductsApi {
    @POST("products")
    suspend fun createProduct(@Body payload: CreateProductRequestDto): ProductResponseDto

    @GET("products/get/{productId}")
    suspend fun getProduct(@Path("productId") productId: String): ProductResponseDto

    @PUT("products/put/{productId}")
    suspend fun updateProduct(
        @Path("productId") productId: String,
        @Body payload: UpdateProductRequestDto,
    ): ProductResponseDto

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

    @DELETE("products/delete/{productId}/image/{imageId}")
    suspend fun deleteGalleryImage(
        @Path("productId") productId: String,
        @Path("imageId") imageId: String,
    ): ProductResponseDto

    @DELETE("products/delete/{productId}/card-image")
    suspend fun deleteCardImage(
        @Path("productId") productId: String,
    ): ProductResponseDto
}
