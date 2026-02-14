package com.farmeris.mobile.products.ui

import com.farmeris.mobile.products.model.ProductListItem
import com.farmeris.mobile.products.model.ProductDetail

data class ProductsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val products: List<ProductListItem> = emptyList(),
    val detail: ProductDetail? = null,
    val isDetailLoading: Boolean = false,
    val detailErrorMessage: String? = null,
)

sealed interface ProductsUiEvent {
    data class ShowMessage(val message: String) : ProductsUiEvent
}
