package com.farmeris.mobile.products.model

data class ProductListItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceLabel: String,
    val tagsLabel: String,
)

data class ProductDetail(
    val title: String,
    val body: String,
)
