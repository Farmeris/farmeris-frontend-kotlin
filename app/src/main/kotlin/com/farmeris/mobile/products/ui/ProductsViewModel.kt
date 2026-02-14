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

class ProductsViewModel : ViewModel() {
    private val repository = ProductsRepository(ApiClient.productsApi)

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ProductsUiEvent>()
    val events = _events.asSharedFlow()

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
}
