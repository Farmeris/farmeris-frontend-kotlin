package com.farmeris.mobile.products.viewer.data

import com.farmeris.mobile.BuildConfig
import com.farmeris.mobile.products.model.ProductDetail
import com.farmeris.mobile.products.model.ProductListItem
import com.farmeris.mobile.products.model.ProductResponseDto
import com.farmeris.mobile.products.model.UploadedImageDto
import com.farmeris.mobile.products.viewer.api.ViewerProductsApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException
import javax.inject.Inject

class ViewerProductsRepository @Inject constructor(
    private val api: ViewerProductsApi,
) : ViewerProductsGateway {
    override
    suspend fun listAllProducts(): Result<List<ProductListItem>> {
        return runCatching {
            val users = api.listAllUsersPublic()

            val allProducts = coroutineScope {
                users.map { user ->
                    async {
                        try {
                            api.listProductsBySeller(user.id)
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
        }
    }

    override
    suspend fun getDetail(productId: String): Result<ProductDetail> {
        return runCatching {
            api.getProduct(productId).toDetail()
        }
    }

    override
    suspend fun listBySeller(userId: String): Result<List<ProductListItem>> {
        return runCatching {
            try {
                api.listProductsBySeller(userId)
            } catch (error: HttpException) {
                if (error.code() == 404) {
                    emptyList()
                } else {
                    throw error
                }
            }
        }.mapCatching { products ->
            products
                .distinctBy { it.product.id }
                .map { it.toListItem() }
                .sortedBy { it.title.lowercase() }
        }
    }
}

private fun ProductResponseDto.toListItem(): ProductListItem {
    val subtitle = product.descriptionShort ?: product.description
    val firstPrice = tags.firstNotNullOfOrNull { it.price }
    val priceLabel = if (firstPrice != null) "$firstPrice EUR" else "Price on request"
    val tagNames = tags.mapNotNull { it.name }.filter { it.isNotBlank() }
    val cardImageUrl = cardImages.firstNotNullOfOrNull { it.toResolvedApiUrl() }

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
