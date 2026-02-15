package com.farmeris.mobile.products.viewer.data

import com.farmeris.mobile.feature.products.BuildConfig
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
    val firstPrice = tags.firstNotNullOfOrNull { it.price }
    val imageUrls = listOfNotNull(
        cardImages.firstNotNullOfOrNull { it.toResolvedApiUrl() },
        *galleryImages.mapNotNull { it.toResolvedApiUrl() }.toTypedArray(),
    ).distinct()

    return ProductDetail(
        title = product.title.takeIf { it.isNotBlank() },
        description = product.description.takeIf { it.isNotBlank() },
        shortDescription = product.descriptionShort?.takeIf { it.isNotBlank() },
        authorId = product.sellerId.takeIf { it.isNotBlank() },
        priceLabel = firstPrice?.let { "$it EUR" },
        tagsLabel = tagNames.takeIf { it.isNotEmpty() }?.joinToString(", "),
        imageUrls = imageUrls,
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
