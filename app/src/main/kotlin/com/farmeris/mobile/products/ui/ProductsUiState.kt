package com.farmeris.mobile.products.ui

import com.farmeris.mobile.products.model.ProductListItem
import com.farmeris.mobile.products.model.ProductDetail

data class ProductsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val products: List<ProductListItem> = emptyList(),
    val canCreateProduct: Boolean = false,
    val createTitleInput: String = "",
    val createDescriptionInput: String = "",
    val createDescriptionShortInput: String = "",
    val createTagNameInput: String = "",
    val createTagPriceInput: String = "",
    val isCreateLoading: Boolean = false,
    val createErrorMessage: String? = null,
    val lastCreatedProductId: String? = null,
    val isGalleryUploadLoading: Boolean = false,
    val isCardUploadLoading: Boolean = false,
    val uploadErrorMessage: String? = null,
    val detail: ProductDetail? = null,
    val isDetailLoading: Boolean = false,
    val detailErrorMessage: String? = null,
)

sealed interface ProductsUiEvent {
    data class ShowMessage(val message: String) : ProductsUiEvent
    data class OpenProductMedia(val productId: String) : ProductsUiEvent
}
