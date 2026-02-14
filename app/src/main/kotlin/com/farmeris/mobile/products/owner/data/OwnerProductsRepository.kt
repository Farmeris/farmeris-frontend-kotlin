package com.farmeris.mobile.products.owner.data

import com.farmeris.mobile.BuildConfig
import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.ProductResponseDto
import com.farmeris.mobile.products.model.ProductUploadImage
import com.farmeris.mobile.products.model.UploadedImageDto
import com.farmeris.mobile.products.model.UpdateProductRequestDto
import com.farmeris.mobile.products.owner.api.OwnerProductsApi
import com.farmeris.mobile.products.owner.model.OwnerManagedProduct
import com.farmeris.mobile.products.owner.model.OwnerManagedProductImage
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException

class OwnerProductsRepository(
    private val api: OwnerProductsApi,
) {
    suspend fun createProduct(payload: CreateProductRequestDto): Result<OwnerManagedProduct> {
        return runCatching {
            api.createProduct(payload).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun loadProduct(productId: String): Result<OwnerManagedProduct> {
        return runCatching {
            api.getProduct(productId).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun updateProduct(
        productId: String,
        payload: UpdateProductRequestDto,
    ): Result<OwnerManagedProduct> {
        return runCatching {
            api.updateProduct(productId, payload).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun uploadGalleryImages(
        productId: String,
        images: List<ProductUploadImage>,
    ): Result<OwnerManagedProduct> {
        return runCatching {
            val parts = images.map { image ->
                MultipartBody.Part.createFormData(
                    "image",
                    image.fileName,
                    image.bytes.toRequestBody(image.mimeType.toMediaTypeOrNull()),
                )
            }
            api.addGalleryImages(productId, parts).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun uploadCardImage(
        productId: String,
        image: ProductUploadImage,
    ): Result<OwnerManagedProduct> {
        return runCatching {
            val part = MultipartBody.Part.createFormData(
                "image",
                image.fileName,
                image.bytes.toRequestBody(image.mimeType.toMediaTypeOrNull()),
            )
            api.addCardImage(productId, part).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun deleteGalleryImage(
        productId: String,
        imageId: String,
    ): Result<OwnerManagedProduct> {
        return runCatching {
            api.deleteGalleryImage(productId, imageId).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun deleteCardImage(productId: String): Result<OwnerManagedProduct> {
        return runCatching {
            api.deleteCardImage(productId).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    private fun mapError(error: Throwable): Throwable {
        return when (error) {
            is HttpException -> IllegalStateException(extractHttpErrorMessage(error), error)
            else -> error
        }
    }

    private fun extractHttpErrorMessage(error: HttpException): String {
        val code = error.code()
        val request = error.response()?.raw()?.request
        val requestInfo = request?.let { "${it.method} ${it.url.encodedPath}" }
        val fallback = if (requestInfo == null) {
            "Request failed ($code)"
        } else {
            "Request failed ($code): $requestInfo"
        }

        val errorBody = error.response()?.errorBody()?.string()
        if (errorBody.isNullOrBlank()) {
            return fallback
        }

        val trimmedBody = errorBody.trim()
        if (trimmedBody.isBlank()) {
            return fallback
        }

        return runCatching {
            Gson().fromJson(trimmedBody, Map::class.java)["message"]?.toString()
        }.getOrNull()?.ifBlank { null } ?: trimmedBody
    }
}

private fun ProductResponseDto.toOwnerManagedProduct(): OwnerManagedProduct {
    return OwnerManagedProduct(
        id = product.id,
        title = product.title,
        description = product.description,
        descriptionShort = product.descriptionShort,
        galleryImages = galleryImages.mapNotNull { image ->
            val resolvedUrl = image.toResolvedApiUrl() ?: return@mapNotNull null
            OwnerManagedProductImage(
                id = image.imageId,
                fileName = image.fileName,
                url = resolvedUrl,
            )
        },
        cardImages = cardImages.mapNotNull { image ->
            val resolvedUrl = image.toResolvedApiUrl() ?: return@mapNotNull null
            OwnerManagedProductImage(
                id = image.imageId,
                fileName = image.fileName,
                url = resolvedUrl,
            )
        },
    )
}

private fun UploadedImageDto.toResolvedApiUrl(): String? {
    val raw = when {
        !url.isNullOrBlank() -> url
        filePath.isNullOrBlank() -> null
        filePath.startsWith("/static/") -> filePath
        else -> "/static/$filePath"
    }

    return raw.toAbsoluteApiUrlOrNull()
}

private fun String?.toAbsoluteApiUrlOrNull(): String? {
    if (this.isNullOrBlank()) {
        return null
    }

    val source = trim()
    if (source.startsWith("http://") || source.startsWith("https://")) {
        return source
    }

    val base = BuildConfig.API_BASE_URL.trimEnd('/')
    val path = if (source.startsWith("/")) source else "/$source"
    return base + path
}
