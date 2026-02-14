package com.farmeris.mobile.products.viewer.ui

import com.farmeris.mobile.products.model.ProductDetail
import com.farmeris.mobile.products.model.ProductListItem

data class ViewerProductsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val products: List<ProductListItem> = emptyList(),
    val detail: ProductDetail? = null,
    val isDetailLoading: Boolean = false,
    val detailErrorMessage: String? = null,
)
