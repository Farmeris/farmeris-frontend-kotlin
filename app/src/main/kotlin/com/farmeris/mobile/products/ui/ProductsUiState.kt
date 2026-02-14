package com.farmeris.mobile.products.ui

import com.farmeris.mobile.products.model.ProductListItem

data class ProductsUiState(
    val sellerIdInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val products: List<ProductListItem> = emptyList(),
)

sealed interface ProductsUiEvent {
    data class ShowMessage(val message: String) : ProductsUiEvent
    data class ShowProductDetail(val title: String, val body: String) : ProductsUiEvent
}
