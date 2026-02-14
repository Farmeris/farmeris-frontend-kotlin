package com.farmeris.mobile.products.owner.ui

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
    val isManageSaveLoading: Boolean = false,
    val manageErrorMessage: String? = null,
)

sealed interface OwnerProductsUiEvent {
    data class ShowMessage(val message: String) : OwnerProductsUiEvent
    data class OpenProductManage(val productId: String) : OwnerProductsUiEvent
}
