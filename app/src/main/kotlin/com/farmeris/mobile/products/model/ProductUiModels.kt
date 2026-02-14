package com.farmeris.mobile.products.model

data class ProductListItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceLabel: String,
    val sellerId: String,
    val tagsLabel: String,
    val cardImageUrl: String?,
)

data class ProductDetail(
    val title: String,
    val body: String,
)

data class ProductUploadImage(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray,
)
