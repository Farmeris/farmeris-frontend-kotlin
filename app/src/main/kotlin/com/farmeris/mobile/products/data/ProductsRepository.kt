package com.farmeris.mobile.products.data

import com.farmeris.mobile.BuildConfig
import com.farmeris.mobile.products.api.ProductsApi
import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.ProductDetail
import com.farmeris.mobile.products.model.ProductResponseDto
import com.farmeris.mobile.products.model.ProductListItem
import com.farmeris.mobile.products.model.ProductUploadImage
import com.google.gson.Gson
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException

class ProductsRepository(
    private val productsApi: ProductsApi,
) {
    suspend fun createProduct(payload: CreateProductRequestDto): Result<ProductListItem> {
        return runCatching {
            productsApi.createProduct(payload).toListItem()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun listAllProducts(): Result<List<ProductListItem>> {
        return runCatching {
            val users = productsApi.listAllUsersPublic()

            val allProducts = coroutineScope {
                users.map { user ->
                    async {
                        try {
                            productsApi.listProductsBySeller(user.id)
                        } catch (error: HttpException) {
                            if (error.code() == 404) {
                                emptyList()
                            } else {
                                throw error
                            }
                        }
                    }
                }.awaitAll().flatten()
            }

            allProducts
                .distinctBy { it.product.id }
                .map { it.toListItem() }
                .sortedBy { it.title.lowercase() }
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun listBySeller(userId: String): Result<List<ProductListItem>> = runCatching {
        productsApi.listProductsBySeller(userId).map { it.toListItem() }
    }.recoverCatching { error ->
        throw mapError(error)
    }

    suspend fun getDetail(productId: String): Result<ProductDetail> = runCatching {
        productsApi.getProduct(productId).toDetail()
    }.recoverCatching { error ->
        throw mapError(error)
    }

    suspend fun uploadGalleryImages(
        productId: String,
        images: List<ProductUploadImage>,
    ): Result<ProductListItem> {
        return runCatching {
            val parts = images.map { image ->
                MultipartBody.Part.createFormData(
                    "image",
                    image.fileName,
                    image.bytes.toRequestBody(image.mimeType.toMediaTypeOrNull()),
                )
            }
            productsApi.addGalleryImages(productId, parts).toListItem()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun uploadCardImage(
        productId: String,
        image: ProductUploadImage,
    ): Result<ProductListItem> {
        return runCatching {
            val part = MultipartBody.Part.createFormData(
                "image",
                image.fileName,
                image.bytes.toRequestBody(image.mimeType.toMediaTypeOrNull()),
            )
            productsApi.addCardImage(productId, part).toListItem()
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

private fun ProductResponseDto.toListItem(): ProductListItem {
    val subtitle = product.descriptionShort ?: product.description
    val firstPrice = tags.firstNotNullOfOrNull { it.price }
    val priceLabel = if (firstPrice != null) "$firstPrice EUR" else "Price on request"
    val tagNames = tags.mapNotNull { it.name }.filter { it.isNotBlank() }
    val cardImageUrl = cardImages.firstOrNull()?.url?.toAbsoluteApiUrl()

    return ProductListItem(
        id = product.id,
        title = product.title,
        subtitle = subtitle,
        priceLabel = priceLabel,
        sellerId = product.sellerId,
        tagsLabel = if (tagNames.isEmpty()) "No tags" else tagNames.joinToString(", "),
        cardImageUrl = cardImageUrl,
    )
}

private fun ProductResponseDto.toDetail(): ProductDetail {
    val tagNames = tags.mapNotNull { it.name }.filter { it.isNotBlank() }
    val galleryCount = galleryImages.size
    val cardCount = cardImages.size

    val body = buildString {
        appendLine(product.description)
        appendLine()
        appendLine("Seller: ${product.sellerId}")
        appendLine("Tags: ${if (tagNames.isEmpty()) "none" else tagNames.joinToString(", ")}")
        appendLine("Gallery images: $galleryCount")
        appendLine("Card images: $cardCount")
    }

    return ProductDetail(
        title = product.title,
        body = body,
    )
}

private fun String.toAbsoluteApiUrl(): String {
    if (startsWith("http://") || startsWith("https://")) {
        return this
    }

    val base = BuildConfig.API_BASE_URL.trimEnd('/')
    val path = if (startsWith("/")) this else "/$this"
    return base + path
}
