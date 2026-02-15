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
import org.junit.Assert.assertNull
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

    @Test
    fun getDetail_mapsStructuredDetailAndImageCarouselUrls() = runTest {
        val response = productResponse(
            cardImages = listOf(
                UploadedImageDto(
                    imageId = "card-1",
                    fileName = "card.jpg",
                    filePath = "uploads/card.jpg",
                    url = null,
                ),
            ),
            galleryImages = listOf(
                UploadedImageDto(
                    imageId = "gallery-1",
                    fileName = "gallery-1.jpg",
                    filePath = null,
                    url = "https://cdn.example.com/gallery-1.jpg",
                ),
                UploadedImageDto(
                    imageId = "gallery-2",
                    fileName = "gallery-2.jpg",
                    filePath = "/static/uploads/gallery-2.jpg",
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

        val result = repository.getDetail("product-1")

        assertTrue(result.isSuccess)
        val detail = result.getOrThrow()
        assertEquals("Honey", detail.title)
        assertEquals("Forest honey from local beehives", detail.description)
        assertEquals("Forest honey", detail.shortDescription)
        assertEquals("seller-1", detail.authorId)
        assertEquals("10.50 EUR", detail.priceLabel)
        assertEquals("500g", detail.tagsLabel)
        assertEquals(
            listOf(
                "http://10.0.2.2:3006/static/uploads/card.jpg",
                "https://cdn.example.com/gallery-1.jpg",
                "http://10.0.2.2:3006/static/uploads/gallery-2.jpg",
            ),
            detail.imageUrls,
        )
    }

    @Test
    fun getDetail_omitsMissingFieldsWhenSourceDataIsEmpty() = runTest {
        val emptyResponse = ProductResponseDto(
            product = ProductDto(
                id = "product-empty",
                title = "",
                description = "",
                descriptionShort = "   ",
                sellerId = "",
            ),
            galleryImages = emptyList(),
            cardImages = emptyList(),
            tags = emptyList(),
        )
        val repository = ViewerProductsRepository(
            api = FakeViewerProductsApi(
                productsBySeller = listOf(emptyResponse),
                productDetail = emptyResponse,
            ),
        )

        val result = repository.getDetail("product-empty")

        assertTrue(result.isSuccess)
        val detail = result.getOrThrow()
        assertNull(detail.title)
        assertNull(detail.description)
        assertNull(detail.shortDescription)
        assertNull(detail.authorId)
        assertNull(detail.priceLabel)
        assertNull(detail.tagsLabel)
        assertTrue(detail.imageUrls.isEmpty())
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
    galleryImages: List<UploadedImageDto> = emptyList(),
): ProductResponseDto {
    return ProductResponseDto(
        product = ProductDto(
            id = "product-1",
            title = "Honey",
            description = "Forest honey from local beehives",
            descriptionShort = "Forest honey",
            sellerId = "seller-1",
        ),
        galleryImages = galleryImages,
        cardImages = cardImages,
        tags = listOf(TagDto(name = "500g", price = BigDecimal("10.50"))),
    )
}
