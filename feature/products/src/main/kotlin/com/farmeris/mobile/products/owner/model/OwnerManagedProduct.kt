package com.farmeris.mobile.products.owner.model

data class OwnerManagedProduct(
    val id: String,
    val title: String,
    val description: String,
    val descriptionShort: String?,
    val galleryImages: List<OwnerManagedProductImage>,
    val cardImages: List<OwnerManagedProductImage>,
)
