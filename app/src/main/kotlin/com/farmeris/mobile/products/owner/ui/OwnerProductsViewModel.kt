package com.farmeris.mobile.products.owner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.core.network.ApiClient
import com.farmeris.mobile.core.rbac.RbacPolicy
import com.farmeris.mobile.core.rbac.UserRole
import com.farmeris.mobile.core.session.SessionStore
import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.CreateProductTagRequestDto
import com.farmeris.mobile.products.model.ProductUploadImage
import com.farmeris.mobile.products.model.UpdateProductRequestDto
import com.farmeris.mobile.products.owner.data.OwnerProductsGateway
import com.farmeris.mobile.products.owner.data.OwnerProductsRepository
import com.farmeris.mobile.products.owner.model.OwnerManagedProduct
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

class OwnerProductsViewModel(
    private val repository: OwnerProductsGateway = OwnerProductsRepository(ApiClient.ownerProductsApi),
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(OwnerProductsUiState())
    val uiState: StateFlow<OwnerProductsUiState> = mutableUiState.asStateFlow()

    private val mutableEvents = MutableSharedFlow<OwnerProductsUiEvent>()
    val events = mutableEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            SessionStore.session.collect { session ->
                val role = UserRole.fromWireValue(session?.role)
                mutableUiState.update {
                    it.copy(canCreateProduct = RbacPolicy.canCreateProduct(role))
                }
            }
        }
    }

    fun onCreateTitleChanged(value: String) {
        mutableUiState.update { it.copy(createTitleInput = value, createErrorMessage = null) }
    }

    fun onCreateDescriptionChanged(value: String) {
        mutableUiState.update { it.copy(createDescriptionInput = value, createErrorMessage = null) }
    }

    fun onCreateDescriptionShortChanged(value: String) {
        mutableUiState.update { it.copy(createDescriptionShortInput = value, createErrorMessage = null) }
    }

    fun onCreateTagNameChanged(value: String) {
        mutableUiState.update { it.copy(createTagNameInput = value, createErrorMessage = null) }
    }

    fun onCreateTagPriceChanged(value: String) {
        mutableUiState.update { it.copy(createTagPriceInput = value, createErrorMessage = null) }
    }

    fun onManageTitleChanged(value: String) {
        mutableUiState.update { it.copy(manageTitleInput = value, manageErrorMessage = null) }
    }

    fun onManageDescriptionChanged(value: String) {
        mutableUiState.update { it.copy(manageDescriptionInput = value, manageErrorMessage = null) }
    }

    fun onManageDescriptionShortChanged(value: String) {
        mutableUiState.update { it.copy(manageDescriptionShortInput = value, manageErrorMessage = null) }
    }

    fun loadManagedProduct(productId: String) {
        if (productId.isBlank()) {
            mutableUiState.update { it.copy(manageErrorMessage = "Product ID is required") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isManageSaveLoading = true, manageErrorMessage = null) }

            val result = repository.loadProduct(productId)
            result.fold(
                onSuccess = { product ->
                    mutableUiState.update {
                        it.copy(isManageSaveLoading = false)
                    }
                    setManagedProduct(product)
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isManageSaveLoading = false,
                            manageErrorMessage = error.message ?: "Failed to load product",
                        )
                    }
                },
            )
        }
    }

    fun createProduct(
        titleInput: String,
        descriptionInput: String,
        descriptionShortInput: String,
        tagNameInput: String,
        tagPriceInput: String,
    ) {
        val current = uiState.value
        if (!current.canCreateProduct) {
            mutableUiState.update { it.copy(createErrorMessage = "Seller role or higher is required") }
            return
        }

        val title = titleInput.trim()
        if (title.length < 3) {
            mutableUiState.update { it.copy(createErrorMessage = "Title must be at least 3 characters") }
            return
        }

        val description = descriptionInput.trim()
        if (description.length < 10) {
            mutableUiState.update { it.copy(createErrorMessage = "Description must be at least 10 characters") }
            return
        }

        val descriptionShort = descriptionShortInput.trim().ifBlank { null }
        if (descriptionShort != null && descriptionShort.length < 5) {
            mutableUiState.update {
                it.copy(createErrorMessage = "Short description must be at least 5 characters")
            }
            return
        }

        val tagName = tagNameInput.trim().ifBlank { null }
        val tagPriceRaw = tagPriceInput.trim()
        val tagPrice = if (tagPriceRaw.isBlank()) {
            null
        } else {
            runCatching { BigDecimal(tagPriceRaw) }.getOrNull()
                ?: run {
                    mutableUiState.update {
                        it.copy(createErrorMessage = "Tag price must be a valid decimal number")
                    }
                    return
                }
        }

        val tags = if (tagName == null && tagPrice == null) {
            emptyList()
        } else {
            listOf(
                CreateProductTagRequestDto(
                    name = tagName,
                    weight = null,
                    price = tagPrice,
                ),
            )
        }

        val payload = CreateProductRequestDto(
            title = title,
            description = description,
            descriptionShort = descriptionShort,
            tags = tags,
        )

        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isCreateLoading = true,
                    createErrorMessage = null,
                    createTitleInput = titleInput,
                    createDescriptionInput = descriptionInput,
                    createDescriptionShortInput = descriptionShortInput,
                    createTagNameInput = tagNameInput,
                    createTagPriceInput = tagPriceInput,
                )
            }

            val result = repository.createProduct(payload)
            result.fold(
                onSuccess = { product ->
                    mutableUiState.update {
                        it.copy(
                            isCreateLoading = false,
                            createErrorMessage = null,
                            createTitleInput = "",
                            createDescriptionInput = "",
                            createDescriptionShortInput = "",
                            createTagNameInput = "",
                            createTagPriceInput = "",
                            uploadErrorMessage = null,
                        )
                    }
                    setManagedProduct(product)
                    mutableEvents.emit(OwnerProductsUiEvent.OpenProductManage(product.id))
                    mutableEvents.emit(OwnerProductsUiEvent.ShowMessage("Product created"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isCreateLoading = false,
                            createErrorMessage = error.message ?: "Failed to create product",
                        )
                    }
                },
            )
        }
    }

    fun saveManagedProductDetails() {
        val current = uiState.value
        if (!current.canCreateProduct) {
            mutableUiState.update { it.copy(manageErrorMessage = "Seller role or higher is required") }
            return
        }

        val productId = current.lastCreatedProductId
        if (productId.isNullOrBlank()) {
            mutableUiState.update { it.copy(manageErrorMessage = "Create or load a product first") }
            return
        }

        val title = current.manageTitleInput.trim()
        if (title.length < 3) {
            mutableUiState.update { it.copy(manageErrorMessage = "Title must be at least 3 characters") }
            return
        }

        val description = current.manageDescriptionInput.trim()
        if (description.length < 10) {
            mutableUiState.update { it.copy(manageErrorMessage = "Description must be at least 10 characters") }
            return
        }

        val descriptionShort = current.manageDescriptionShortInput.trim().ifBlank { null }
        if (descriptionShort != null && descriptionShort.length < 5) {
            mutableUiState.update {
                it.copy(manageErrorMessage = "Short description must be at least 5 characters")
            }
            return
        }

        val payload = UpdateProductRequestDto(
            title = title,
            description = description,
            descriptionShort = descriptionShort,
        )

        viewModelScope.launch {
            mutableUiState.update { it.copy(isManageSaveLoading = true, manageErrorMessage = null) }

            val result = repository.updateProduct(productId, payload)
            result.fold(
                onSuccess = { updatedProduct ->
                    mutableUiState.update { it.copy(isManageSaveLoading = false) }
                    setManagedProduct(updatedProduct)
                    mutableEvents.emit(OwnerProductsUiEvent.ShowMessage("Product details updated"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isManageSaveLoading = false,
                            manageErrorMessage = error.message ?: "Failed to update product",
                        )
                    }
                },
            )
        }
    }

    fun uploadGalleryImagesForLastCreated(images: List<ProductUploadImage>) {
        if (images.isEmpty()) {
            return
        }

        val productId = uiState.value.lastCreatedProductId
        if (productId.isNullOrBlank()) {
            mutableUiState.update { it.copy(uploadErrorMessage = "Create or load a product first") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isGalleryUploadLoading = true, uploadErrorMessage = null) }

            val result = repository.uploadGalleryImages(productId, images)
            result.fold(
                onSuccess = { updatedProduct ->
                    mutableUiState.update {
                        it.copy(
                            isGalleryUploadLoading = false,
                            uploadErrorMessage = null,
                        )
                    }
                    setManagedProduct(updatedProduct)
                    mutableEvents.emit(OwnerProductsUiEvent.ShowMessage("Gallery images uploaded"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isGalleryUploadLoading = false,
                            uploadErrorMessage = error.message ?: "Failed to upload gallery images",
                        )
                    }
                },
            )
        }
    }

    fun uploadCardImageForLastCreated(image: ProductUploadImage) {
        val productId = uiState.value.lastCreatedProductId
        if (productId.isNullOrBlank()) {
            mutableUiState.update { it.copy(uploadErrorMessage = "Create or load a product first") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isCardUploadLoading = true, uploadErrorMessage = null) }

            val result = repository.uploadCardImage(productId, image)
            result.fold(
                onSuccess = { updatedProduct ->
                    mutableUiState.update {
                        it.copy(
                            isCardUploadLoading = false,
                            uploadErrorMessage = null,
                        )
                    }
                    setManagedProduct(updatedProduct)
                    mutableEvents.emit(OwnerProductsUiEvent.ShowMessage("Card image uploaded"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isCardUploadLoading = false,
                            uploadErrorMessage = error.message ?: "Failed to upload card image",
                        )
                    }
                },
            )
        }
    }

    fun deleteGalleryImage(imageId: String) {
        val productId = uiState.value.lastCreatedProductId
        if (productId.isNullOrBlank()) {
            mutableUiState.update { it.copy(uploadErrorMessage = "Create or load a product first") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isGalleryUploadLoading = true, uploadErrorMessage = null) }

            val result = repository.deleteGalleryImage(productId, imageId)
            result.fold(
                onSuccess = { updatedProduct ->
                    mutableUiState.update {
                        it.copy(
                            isGalleryUploadLoading = false,
                            uploadErrorMessage = null,
                        )
                    }
                    setManagedProduct(updatedProduct)
                    mutableEvents.emit(OwnerProductsUiEvent.ShowMessage("Gallery image deleted"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isGalleryUploadLoading = false,
                            uploadErrorMessage = error.message ?: "Failed to delete gallery image",
                        )
                    }
                },
            )
        }
    }

    fun deleteCardImage() {
        val productId = uiState.value.lastCreatedProductId
        if (productId.isNullOrBlank()) {
            mutableUiState.update { it.copy(uploadErrorMessage = "Create or load a product first") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isCardUploadLoading = true, uploadErrorMessage = null) }

            val result = repository.deleteCardImage(productId)
            result.fold(
                onSuccess = { updatedProduct ->
                    mutableUiState.update {
                        it.copy(
                            isCardUploadLoading = false,
                            uploadErrorMessage = null,
                        )
                    }
                    setManagedProduct(updatedProduct)
                    mutableEvents.emit(OwnerProductsUiEvent.ShowMessage("Card image deleted"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isCardUploadLoading = false,
                            uploadErrorMessage = error.message ?: "Failed to delete card image",
                        )
                    }
                },
            )
        }
    }

    fun setCardImageFromGallery(imageId: String) {
        val current = uiState.value
        val productId = current.lastCreatedProductId
        if (productId.isNullOrBlank()) {
            mutableUiState.update { it.copy(uploadErrorMessage = "Create or load a product first") }
            return
        }

        val sourceImage = current.manageGalleryImages.firstOrNull { it.id == imageId }
        if (sourceImage == null) {
            mutableUiState.update { it.copy(uploadErrorMessage = "Selected gallery image was not found") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isCardUploadLoading = true, uploadErrorMessage = null) }

            if (current.manageCardImages.isNotEmpty()) {
                val deleteResult = repository.deleteCardImage(productId)
                if (deleteResult.isFailure) {
                    mutableUiState.update {
                        it.copy(
                            isCardUploadLoading = false,
                            uploadErrorMessage = deleteResult.exceptionOrNull()?.message
                                ?: "Failed to replace current card image",
                        )
                    }
                    return@launch
                }
            }

            val uploadResult = repository.uploadCardImageFromGalleryImage(productId, sourceImage)
            uploadResult.fold(
                onSuccess = { updatedProduct ->
                    mutableUiState.update {
                        it.copy(
                            isCardUploadLoading = false,
                            uploadErrorMessage = null,
                        )
                    }
                    setManagedProduct(updatedProduct)
                    mutableEvents.emit(OwnerProductsUiEvent.ShowMessage("Card image set from gallery"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isCardUploadLoading = false,
                            uploadErrorMessage = error.message ?: "Failed to set card image from gallery",
                        )
                    }
                },
            )
        }
    }

    private fun setManagedProduct(product: OwnerManagedProduct) {
        mutableUiState.update {
            it.copy(
                lastCreatedProductId = product.id,
                manageTitleInput = product.title,
                manageDescriptionInput = product.description,
                manageDescriptionShortInput = product.descriptionShort.orEmpty(),
                manageGalleryImages = product.galleryImages,
                manageCardImages = product.cardImages,
                manageErrorMessage = null,
            )
        }
    }
}
