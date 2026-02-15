package com.farmeris.mobile.products.owner.ui

import com.farmeris.mobile.auth.model.AuthSession
import com.farmeris.mobile.core.session.SessionStore
import com.farmeris.mobile.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerProductsViewModelValidationTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Before
    fun setUp() {
        SessionStore.clear()
    }

    @After
    fun tearDown() {
        SessionStore.clear()
    }

    @Test
    fun createProduct_withoutSellerRole_showsRoleError() {
        val viewModel = OwnerProductsViewModel()

        viewModel.createProduct(
            titleInput = "Valid title",
            descriptionInput = "Valid description with enough length",
            descriptionShortInput = "Valid short",
            tagNameInput = "",
            tagPriceInput = "",
        )

        assertEquals("Seller role or higher is required", viewModel.uiState.value.createErrorMessage)
    }

    @Test
    fun saveManagedProductDetails_withSellerRoleButNoLoadedProduct_showsMissingProductError() = runTest(mainDispatcherRule.dispatcher) {
        SessionStore.save(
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

        val viewModel = OwnerProductsViewModel()
        testScheduler.advanceUntilIdle()

        viewModel.saveManagedProductDetails()

        assertEquals("Create or load a product first", viewModel.uiState.value.manageErrorMessage)
    }

    @Test
    fun setCardImageFromGallery_withoutLoadedProduct_showsMissingProductError() {
        val viewModel = OwnerProductsViewModel()

        viewModel.setCardImageFromGallery(imageId = "image-1")

        assertEquals("Create or load a product first", viewModel.uiState.value.uploadErrorMessage)
    }
}
