package com.farmeris.mobile.products.viewer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.products.viewer.data.ViewerProductsGateway
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ViewerProductsViewModel @Inject constructor(
    private val repository: ViewerProductsGateway,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(ViewerProductsUiState())
    val uiState: StateFlow<ViewerProductsUiState> = mutableUiState.asStateFlow()

    fun onAction(action: ViewerProductsUiAction) {
        when (action) {
            ViewerProductsUiAction.LoadAllProducts -> loadAllProducts()
            is ViewerProductsUiAction.LoadProductsBySeller -> loadProductsBySeller(action.userId)
            is ViewerProductsUiAction.OpenProductDetail -> openProductDetail(action.productId)
            ViewerProductsUiAction.ClearProductDetail -> clearProductDetail()
        }
    }

    private fun loadAllProducts() {
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    products = emptyList(),
                )
            }

            val result = repository.listAllProducts()
            result.fold(
                onSuccess = { products ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            products = products,
                            errorMessage = if (products.isEmpty()) "No products found" else null,
                        )
                    }
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to load products",
                        )
                    }
                },
            )
        }
    }

    private fun loadProductsBySeller(userId: String) {
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    products = emptyList(),
                )
            }

            val result = repository.listBySeller(userId)
            result.fold(
                onSuccess = { products ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            products = products,
                            errorMessage = if (products.isEmpty()) "No products found for your account" else null,
                        )
                    }
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to load your products",
                        )
                    }
                },
            )
        }
    }

    private fun openProductDetail(productId: String) {
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isDetailLoading = true,
                    detailErrorMessage = null,
                    detail = null,
                )
            }

            val result = repository.getDetail(productId)
            result.fold(
                onSuccess = { detail ->
                    mutableUiState.update {
                        it.copy(
                            isDetailLoading = false,
                            detailErrorMessage = null,
                            detail = detail,
                        )
                    }
                },
                onFailure = { error ->
                    mutableUiState.update {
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

    private fun clearProductDetail() {
        mutableUiState.update {
            it.copy(
                detail = null,
                detailErrorMessage = null,
                isDetailLoading = false,
            )
        }
    }
}
