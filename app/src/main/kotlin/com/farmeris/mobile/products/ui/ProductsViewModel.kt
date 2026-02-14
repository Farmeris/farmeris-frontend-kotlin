package com.farmeris.mobile.products.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.core.network.ApiClient
import com.farmeris.mobile.products.data.ProductsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class ProductsViewModel : ViewModel() {
    private val repository = ProductsRepository(ApiClient.productsApi)

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ProductsUiEvent>()
    val events = _events.asSharedFlow()

    fun onSellerIdChanged(value: String) {
        _uiState.update { current ->
            current.copy(
                sellerIdInput = value.trim(),
                errorMessage = null,
            )
        }
    }

    fun loadProducts() {
        val sellerId = uiState.value.sellerIdInput
        val validatedId = validateUuidOrNull(sellerId)

        if (validatedId == null) {
            _uiState.update { it.copy(errorMessage = "Seller ID must be a valid UUID") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    products = emptyList(),
                )
            }

            val result = repository.listBySeller(validatedId)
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
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.getDetail(productId)
            _uiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { detail ->
                    _events.emit(ProductsUiEvent.ShowProductDetail(detail.title, detail.body))
                },
                onFailure = { error ->
                    _events.emit(
                        ProductsUiEvent.ShowMessage(error.message ?: "Failed to load product detail"),
                    )
                },
            )
        }
    }

    private fun validateUuidOrNull(value: String): String? {
        return try {
            UUID.fromString(value)
            value
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
