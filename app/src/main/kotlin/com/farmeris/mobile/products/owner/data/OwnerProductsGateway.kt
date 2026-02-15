package com.farmeris.mobile.products.owner.data

import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.ProductUploadImage
import com.farmeris.mobile.products.model.UpdateProductRequestDto
import com.farmeris.mobile.products.owner.model.OwnerManagedProduct
import com.farmeris.mobile.products.owner.model.OwnerManagedProductImage

interface OwnerProductsGateway {
    suspend fun createProduct(payload: CreateProductRequestDto): Result<OwnerManagedProduct>

    suspend fun loadProduct(productId: String): Result<OwnerManagedProduct>

    suspend fun updateProduct(
        productId: String,
        payload: UpdateProductRequestDto,
    ): Result<OwnerManagedProduct>

    suspend fun uploadGalleryImages(
        productId: String,
        images: List<ProductUploadImage>,
    ): Result<OwnerManagedProduct>

    suspend fun uploadCardImage(
        productId: String,
        image: ProductUploadImage,
    ): Result<OwnerManagedProduct>

    suspend fun uploadCardImageFromGalleryImage(
        productId: String,
        image: OwnerManagedProductImage,
    ): Result<OwnerManagedProduct>

    suspend fun deleteGalleryImage(
        productId: String,
        imageId: String,
    ): Result<OwnerManagedProduct>

    suspend fun deleteCardImage(productId: String): Result<OwnerManagedProduct>
}
