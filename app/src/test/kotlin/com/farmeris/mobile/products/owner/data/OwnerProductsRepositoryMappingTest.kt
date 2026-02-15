package com.farmeris.mobile.products.owner.data

import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.ProductDto
import com.farmeris.mobile.products.model.ProductResponseDto
import com.farmeris.mobile.products.model.TagDto
import com.farmeris.mobile.products.model.UpdateProductRequestDto
import com.farmeris.mobile.products.model.UploadedImageDto
import com.farmeris.mobile.products.owner.api.OwnerProductsApi
import java.math.BigDecimal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.MultipartBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerProductsRepositoryMappingTest {
    @Test
    fun loadProduct_mapsBothUrlAndFilePathToAbsoluteUrls() = runTest {
        val response = productResponse(
            galleryImages = listOf(
                UploadedImageDto(
                    imageId = "gallery-1",
                    fileName = "gallery.jpg",
                    filePath = "uploads/gallery.jpg",
                    url = null,
                ),
            ),
            cardImages = listOf(
                UploadedImageDto(
                    imageId = "card-1",
                    fileName = "card.jpg",
                    filePath = null,
                    url = "/static/uploads/card.jpg",
                ),
            ),
        )
        val repository = OwnerProductsRepository(FakeOwnerProductsApi(getProductResponse = response))

        val result = repository.loadProduct("product-1")

        assertTrue(result.isSuccess)
        val model = result.getOrThrow()
        assertEquals(1, model.galleryImages.size)
        assertEquals(1, model.cardImages.size)
        assertEquals(
            "http://10.0.2.2:3006/static/uploads/gallery.jpg",
            model.galleryImages.first().url,
        )
        assertEquals(
            "http://10.0.2.2:3006/static/uploads/card.jpg",
            model.cardImages.first().url,
        )
    }

    @Test
    fun loadProduct_dropsImagesWithoutUrlAndFilePath() = runTest {
        val response = productResponse(
            galleryImages = listOf(
                UploadedImageDto(
                    imageId = "bad-gallery",
                    fileName = "bad.jpg",
                    filePath = null,
                    url = null,
                ),
            ),
            cardImages = emptyList(),
        )
        val repository = OwnerProductsRepository(FakeOwnerProductsApi(getProductResponse = response))

        val result = repository.loadProduct("product-1")

        assertTrue(result.isSuccess)
        val model = result.getOrThrow()
        assertTrue(model.galleryImages.isEmpty())
        assertTrue(model.cardImages.isEmpty())
    }
}

private class FakeOwnerProductsApi(
    private val getProductResponse: ProductResponseDto,
) : OwnerProductsApi {
    override suspend fun createProduct(payload: CreateProductRequestDto): ProductResponseDto = getProductResponse

    override suspend fun getProduct(productId: String): ProductResponseDto = getProductResponse

    override suspend fun updateProduct(
        productId: String,
        payload: UpdateProductRequestDto,
    ): ProductResponseDto = getProductResponse

    override suspend fun addGalleryImages(
        productId: String,
        images: List<MultipartBody.Part>,
    ): ProductResponseDto = getProductResponse

    override suspend fun addCardImage(
        productId: String,
        image: MultipartBody.Part,
    ): ProductResponseDto = getProductResponse

    override suspend fun deleteGalleryImage(
        productId: String,
        imageId: String,
    ): ProductResponseDto = getProductResponse

    override suspend fun deleteCardImage(productId: String): ProductResponseDto = getProductResponse
}

private fun productResponse(
    galleryImages: List<UploadedImageDto>,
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
        galleryImages = galleryImages,
        cardImages = cardImages,
        tags = listOf(TagDto(name = "500g", price = BigDecimal("10.50"))),
    )
}
