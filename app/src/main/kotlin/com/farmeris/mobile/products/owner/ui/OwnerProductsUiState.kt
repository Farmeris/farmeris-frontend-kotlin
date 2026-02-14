package com.farmeris.mobile.products.owner.ui

import com.farmeris.mobile.products.owner.model.OwnerManagedProductImage

data class OwnerProductsUiState(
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
    val manageTitleInput: String = "",
    val manageDescriptionInput: String = "",
    val manageDescriptionShortInput: String = "",
    val manageGalleryImages: List<OwnerManagedProductImage> = emptyList(),
    val manageCardImages: List<OwnerManagedProductImage> = emptyList(),
    val isManageSaveLoading: Boolean = false,
    val manageErrorMessage: String? = null,
)

sealed interface OwnerProductsUiEvent {
    data class ShowMessage(val message: String) : OwnerProductsUiEvent
    data class OpenProductManage(val productId: String) : OwnerProductsUiEvent
}
