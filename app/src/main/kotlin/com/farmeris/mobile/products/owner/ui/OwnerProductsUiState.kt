package com.farmeris.mobile.products.owner.ui

import com.farmeris.mobile.products.model.ProductUploadImage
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

sealed interface OwnerProductsUiAction {
    data class CreateTitleChanged(val value: String) : OwnerProductsUiAction
    data class CreateDescriptionChanged(val value: String) : OwnerProductsUiAction
    data class CreateDescriptionShortChanged(val value: String) : OwnerProductsUiAction
    data class CreateTagNameChanged(val value: String) : OwnerProductsUiAction
    data class CreateTagPriceChanged(val value: String) : OwnerProductsUiAction
    data class ManageTitleChanged(val value: String) : OwnerProductsUiAction
    data class ManageDescriptionChanged(val value: String) : OwnerProductsUiAction
    data class ManageDescriptionShortChanged(val value: String) : OwnerProductsUiAction
    data class LoadManagedProduct(val productId: String) : OwnerProductsUiAction
    data class CreateProduct(
        val titleInput: String,
        val descriptionInput: String,
        val descriptionShortInput: String,
        val tagNameInput: String,
        val tagPriceInput: String,
    ) : OwnerProductsUiAction
    data object SaveManagedProductDetails : OwnerProductsUiAction
    data class UploadGalleryImagesForLastCreated(val images: List<ProductUploadImage>) : OwnerProductsUiAction
    data class UploadCardImageForLastCreated(val image: ProductUploadImage) : OwnerProductsUiAction
    data class DeleteGalleryImage(val imageId: String) : OwnerProductsUiAction
    data object DeleteCardImage : OwnerProductsUiAction
    data class SetCardImageFromGallery(val imageId: String) : OwnerProductsUiAction
}

sealed interface OwnerProductsUiEffect {
    data class ShowMessage(val message: String) : OwnerProductsUiEffect
    data class OpenProductManage(val productId: String) : OwnerProductsUiEffect
}
