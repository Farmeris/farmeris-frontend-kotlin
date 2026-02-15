package com.farmeris.mobile.products.viewer.data

import com.farmeris.mobile.products.model.ProductDto
import com.farmeris.mobile.products.model.ProductResponseDto
import com.farmeris.mobile.products.model.PublicUserInfoDto
import com.farmeris.mobile.products.model.TagDto
import com.farmeris.mobile.products.model.UploadedImageDto
import com.farmeris.mobile.products.viewer.api.ViewerProductsApi
import java.math.BigDecimal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewerProductsRepositoryMappingTest {
    @Test
    fun listBySeller_mapsCardImageFromFilePathWhenUrlMissing() = runTest {
        val response = productResponse(
            cardImages = listOf(
                UploadedImageDto(
                    imageId = "card-1",
                    fileName = "card.jpg",
                    filePath = "uploads/card.jpg",
                    url = null,
                ),
            ),
        )
        val repository = ViewerProductsRepository(
            api = FakeViewerProductsApi(
                productsBySeller = listOf(response),
                productDetail = response,
            ),
        )

        val result = repository.listBySeller("seller-1")

        assertTrue(result.isSuccess)
        val items = result.getOrThrow()
        assertEquals(1, items.size)
        assertEquals(
            "http://10.0.2.2:3006/static/uploads/card.jpg",
            items.first().cardImageUrl,
        )
    }

    @Test
    fun listBySeller_keepsAbsoluteCardImageUrlWhenProvided() = runTest {
        val response = productResponse(
            cardImages = listOf(
                UploadedImageDto(
                    imageId = "card-1",
                    fileName = "card.jpg",
                    filePath = null,
                    url = "https://cdn.example.com/card.jpg",
                ),
            ),
        )
        val repository = ViewerProductsRepository(
            api = FakeViewerProductsApi(
                productsBySeller = listOf(response),
                productDetail = response,
            ),
        )

        val result = repository.listBySeller("seller-1")

        assertTrue(result.isSuccess)
        val items = result.getOrThrow()
        assertEquals("https://cdn.example.com/card.jpg", items.first().cardImageUrl)
    }
}

private class FakeViewerProductsApi(
    private val productsBySeller: List<ProductResponseDto>,
    private val productDetail: ProductResponseDto,
) : ViewerProductsApi {
    override suspend fun listProductsBySeller(userId: String): List<ProductResponseDto> = productsBySeller

    override suspend fun getProduct(productId: String): ProductResponseDto = productDetail

    override suspend fun listAllUsersPublic(): List<PublicUserInfoDto> {
        return listOf(
            PublicUserInfoDto(
                id = "seller-1",
                username = "seller",
                email = "seller@example.com",
                role = "seller",
            ),
        )
    }
}

private fun productResponse(
    cardImages: List<UploadedImageDto>,
): ProductResponseDto {
    return ProductResponseDto(
        product = ProductDto(
            id = "product-1",
            title = "Honey",
            description = "Forest honey from local beehives",
            descriptionShort = "Forest honey",
            sellerId = "seller-1",
        ),
        galleryImages = emptyList(),
        cardImages = cardImages,
        tags = listOf(TagDto(name = "500g", price = BigDecimal("10.50"))),
    )
}
