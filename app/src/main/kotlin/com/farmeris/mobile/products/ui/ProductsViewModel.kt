package com.farmeris.mobile.products.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.core.network.ApiClient
import com.farmeris.mobile.core.rbac.RbacPolicy
import com.farmeris.mobile.core.rbac.UserRole
import com.farmeris.mobile.core.session.SessionStore
import com.farmeris.mobile.products.data.ProductsRepository
import com.farmeris.mobile.products.model.CreateProductRequestDto
import com.farmeris.mobile.products.model.CreateProductTagRequestDto
import com.farmeris.mobile.products.model.ProductListItem
import com.farmeris.mobile.products.model.ProductUploadImage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

class ProductsViewModel : ViewModel() {
    private val repository = ProductsRepository(ApiClient.productsApi)

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ProductsUiEvent>()
    val events = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            SessionStore.session.collect { session ->
                val role = UserRole.fromWireValue(session?.role)
                _uiState.update { current ->
                    current.copy(
                        canCreateProduct = RbacPolicy.canCreateProduct(role),
                    )
                }
            }
        }
    }

    fun onCreateTitleChanged(value: String) {
        _uiState.update { it.copy(createTitleInput = value, createErrorMessage = null) }
    }

    fun onCreateDescriptionChanged(value: String) {
        _uiState.update { it.copy(createDescriptionInput = value, createErrorMessage = null) }
    }

    fun onCreateDescriptionShortChanged(value: String) {
        _uiState.update { it.copy(createDescriptionShortInput = value, createErrorMessage = null) }
    }

    fun onCreateTagNameChanged(value: String) {
        _uiState.update { it.copy(createTagNameInput = value, createErrorMessage = null) }
    }

    fun onCreateTagPriceChanged(value: String) {
        _uiState.update { it.copy(createTagPriceInput = value, createErrorMessage = null) }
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
            _uiState.update { it.copy(createErrorMessage = "Seller role or higher is required") }
            return
        }

        val title = titleInput.trim()
        if (title.length < 3) {
            _uiState.update { it.copy(createErrorMessage = "Title must be at least 3 characters") }
            return
        }

        val description = descriptionInput.trim()
        if (description.length < 10) {
            _uiState.update { it.copy(createErrorMessage = "Description must be at least 10 characters") }
            return
        }

        val descriptionShort = descriptionShortInput.trim()
            .ifBlank { null }
        if (descriptionShort != null && descriptionShort.length < 5) {
            _uiState.update {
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
                    _uiState.update {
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
            _uiState.update {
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
                    _uiState.update { state ->
                        state.copy(
                            isCreateLoading = false,
                            createErrorMessage = null,
                            createTitleInput = "",
                            createDescriptionInput = "",
                            createDescriptionShortInput = "",
                            createTagNameInput = "",
                            createTagPriceInput = "",
                            lastCreatedProductId = product.id,
                            uploadErrorMessage = null,
                            products = withProductAtTop(state.products, product),
                        )
                    }
                    _events.emit(ProductsUiEvent.OpenProductMedia(product.id))
                    _events.emit(ProductsUiEvent.ShowMessage("Product created"))
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isCreateLoading = false,
                            createErrorMessage = error.message ?: "Failed to create product",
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
            _uiState.update { it.copy(uploadErrorMessage = "Create a product first") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isGalleryUploadLoading = true, uploadErrorMessage = null) }

            val result = repository.uploadGalleryImages(productId, images)
            result.fold(
                onSuccess = { updatedProduct ->
                    _uiState.update { state ->
                        state.copy(
                            isGalleryUploadLoading = false,
                            uploadErrorMessage = null,
                            products = withProductAtTop(state.products, updatedProduct),
                        )
                    }
                    _events.emit(ProductsUiEvent.ShowMessage("Gallery images uploaded"))
                },
                onFailure = { error ->
                    _uiState.update {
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
            _uiState.update { it.copy(uploadErrorMessage = "Create a product first") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCardUploadLoading = true, uploadErrorMessage = null) }

            val result = repository.uploadCardImage(productId, image)
            result.fold(
                onSuccess = { updatedProduct ->
                    _uiState.update { state ->
                        state.copy(
                            isCardUploadLoading = false,
                            uploadErrorMessage = null,
                            products = withProductAtTop(state.products, updatedProduct),
                        )
                    }
                    _events.emit(ProductsUiEvent.ShowMessage("Card image uploaded"))
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isCardUploadLoading = false,
                            uploadErrorMessage = error.message ?: "Failed to upload card image",
                        )
                    }
                },
            )
        }
    }

    fun loadAllProducts() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    products = emptyList(),
                )
            }

            val result = repository.listAllProducts()
            result.fold(
                onSuccess = { products ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            products = products,
                            errorMessage = if (products.isEmpty()) "No products found" else null,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to load products",
                        )
                    }
                },
            )
        }
    }

    fun openProductDetail(productId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDetailLoading = true,
                    detailErrorMessage = null,
                    detail = null,
                )
            }

            val result = repository.getDetail(productId)

            result.fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(
                            isDetailLoading = false,
                            detailErrorMessage = null,
                            detail = detail,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isDetailLoading = false,
                            detailErrorMessage = error.message ?: "Failed to load product detail",
                            detail = null,
                        )
                    }
                },
            )
        }
    }

    fun clearProductDetail() {
        _uiState.update {
            it.copy(
                detail = null,
                detailErrorMessage = null,
                isDetailLoading = false,
            )
        }
    }

    private fun withProductAtTop(
        currentProducts: List<ProductListItem>,
        product: ProductListItem,
    ): List<ProductListItem> {
        return listOf(product) + currentProducts.filterNot { it.id == product.id }
    }
}
