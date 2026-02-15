package com.farmeris.mobile.products.owner.ui

import com.farmeris.mobile.auth.model.AuthSession
import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.ProductUploadImage
import com.farmeris.mobile.products.model.UpdateProductRequestDto
import com.farmeris.mobile.products.owner.data.OwnerProductsGateway
import com.farmeris.mobile.products.owner.model.OwnerManagedProduct
import com.farmeris.mobile.products.owner.model.OwnerManagedProductImage
import com.farmeris.mobile.testing.FakeSessionRepository
import com.farmeris.mobile.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerProductsViewModelValidationTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun createProduct_withoutSellerRole_showsRoleError() {
        val viewModel = OwnerProductsViewModel(
            repository = NoopOwnerProductsGateway,
            sessionRepository = FakeSessionRepository(),
        )

        viewModel.onAction(
            OwnerProductsUiAction.CreateProduct(
                titleInput = "Valid title",
                descriptionInput = "Valid description with enough length",
                descriptionShortInput = "Valid short",
                tagNameInput = "",
                tagPriceInput = "",
            ),
        )

        assertEquals("Seller role or higher is required", viewModel.uiState.value.createErrorMessage)
    }

    @Test
    fun saveManagedProductDetails_withSellerRoleButNoLoadedProduct_showsMissingProductError() = runTest(mainDispatcherRule.dispatcher) {
        val sessionRepository = FakeSessionRepository()
        sessionRepository.save(
            AuthSession(
                userId = "user-1",
                username = "seller",
                email = "seller@example.com",
                role = "seller",
                verified = true,
                jwtToken = "jwt-token",
                csrfToken = "csrf-token",
            ),
        )

        val viewModel = OwnerProductsViewModel(
            repository = NoopOwnerProductsGateway,
            sessionRepository = sessionRepository,
        )
        testScheduler.advanceUntilIdle()

        viewModel.onAction(OwnerProductsUiAction.SaveManagedProductDetails)

        assertEquals("Create or load a product first", viewModel.uiState.value.manageErrorMessage)
    }

    @Test
    fun setCardImageFromGallery_withoutLoadedProduct_showsMissingProductError() {
        val viewModel = OwnerProductsViewModel(
            repository = NoopOwnerProductsGateway,
            sessionRepository = FakeSessionRepository(),
        )

        viewModel.onAction(OwnerProductsUiAction.SetCardImageFromGallery(imageId = "image-1"))

        assertEquals("Create or load a product first", viewModel.uiState.value.uploadErrorMessage)
    }
}

private object NoopOwnerProductsGateway : OwnerProductsGateway {
    override suspend fun createProduct(payload: CreateProductRequestDto): Result<OwnerManagedProduct> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun loadProduct(productId: String): Result<OwnerManagedProduct> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun updateProduct(
        productId: String,
        payload: UpdateProductRequestDto,
    ): Result<OwnerManagedProduct> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun uploadGalleryImages(
        productId: String,
        images: List<ProductUploadImage>,
    ): Result<OwnerManagedProduct> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun uploadCardImage(
        productId: String,
        image: ProductUploadImage,
    ): Result<OwnerManagedProduct> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun uploadCardImageFromGalleryImage(
        productId: String,
        image: OwnerManagedProductImage,
    ): Result<OwnerManagedProduct> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun deleteGalleryImage(
        productId: String,
        imageId: String,
    ): Result<OwnerManagedProduct> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun deleteCardImage(productId: String): Result<OwnerManagedProduct> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }
}
