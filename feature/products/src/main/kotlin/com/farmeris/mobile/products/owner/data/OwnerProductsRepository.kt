package com.farmeris.mobile.products.owner.data

import com.farmeris.mobile.feature.products.BuildConfig
import com.farmeris.mobile.core.serialization.JsonCodec
import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.ProductResponseDto
import com.farmeris.mobile.products.model.ProductUploadImage
import com.farmeris.mobile.products.model.UploadedImageDto
import com.farmeris.mobile.products.model.UpdateProductRequestDto
import com.farmeris.mobile.products.owner.api.OwnerProductsApi
import com.farmeris.mobile.products.owner.model.OwnerManagedProduct
import com.farmeris.mobile.products.owner.model.OwnerManagedProductImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.net.URLConnection
import javax.inject.Inject

class OwnerProductsRepository @Inject constructor(
    private val api: OwnerProductsApi,
) : OwnerProductsGateway {
    private val json = JsonCodec.json
    private val downloadClient = OkHttpClient()

    override
    suspend fun createProduct(payload: CreateProductRequestDto): Result<OwnerManagedProduct> {
        return runCatching {
            api.createProduct(payload).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    override
    suspend fun loadProduct(productId: String): Result<OwnerManagedProduct> {
        return runCatching {
            api.getProduct(productId).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    override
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

    override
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

    override
    suspend fun uploadCardImage(
        productId: String,
        image: ProductUploadImage,
    ): Result<OwnerManagedProduct> {
        return runCatching {
            val part = createImagePart(image)
            api.addCardImage(productId, part).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    override
    suspend fun uploadCardImageFromGalleryImage(
        productId: String,
        image: OwnerManagedProductImage,
    ): Result<OwnerManagedProduct> {
        return runCatching {
            val downloaded = downloadImage(image.url, image.fileName)
            val uploadImage = ProductUploadImage(
                fileName = image.fileName,
                mimeType = downloaded.mimeType,
                bytes = downloaded.bytes,
            )
            val part = createImagePart(uploadImage)
            api.addCardImage(productId, part).toOwnerManagedProduct()
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    override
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

    override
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

    private fun createImagePart(image: ProductUploadImage): MultipartBody.Part {
        return MultipartBody.Part.createFormData(
            "image",
            image.fileName,
            image.bytes.toRequestBody(image.mimeType.toMediaTypeOrNull()),
        )
    }

    private suspend fun downloadImage(url: String, fallbackFileName: String): DownloadedImage {
        return withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            downloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Failed to download gallery image (${response.code})")
                }

                val body = response.body ?: throw IllegalStateException("Gallery image is empty")
                val bytes = body.bytes()
                if (bytes.isEmpty()) {
                    throw IllegalStateException("Gallery image is empty")
                }

                val mimeType = response.header("Content-Type")
                    ?.substringBefore(';')
                    ?.trim()
                    .takeUnless { it.isNullOrBlank() }
                    ?: URLConnection.guessContentTypeFromName(fallbackFileName)
                    ?: "application/octet-stream"

                DownloadedImage(
                    bytes = bytes,
                    mimeType = mimeType,
                )
            }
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
            val payload = json.decodeFromString<JsonObject>(trimmedBody)
            payload["message"]?.jsonPrimitive?.contentOrNull
        }.getOrNull()?.ifBlank { null } ?: trimmedBody
    }
}

private data class DownloadedImage(
    val bytes: ByteArray,
    val mimeType: String,
)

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
