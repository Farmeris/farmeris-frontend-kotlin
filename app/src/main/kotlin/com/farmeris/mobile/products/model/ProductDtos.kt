package com.farmeris.mobile.products.model

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

// Backend contract DTOs (JSON layer only).
data class ProductResponseDto(
    val product: ProductDto,
    @SerializedName("gallery_images")
    val galleryImages: List<UploadedImageDto>,
    @SerializedName("card_images")
    val cardImages: List<UploadedImageDto>,
    val tags: List<TagDto>,
)

data class ProductDto(
    val id: String,
    val title: String,
    val description: String,
    @SerializedName("description_short")
    val descriptionShort: String?,
    @SerializedName("seller_id")
    val sellerId: String,
)

data class UploadedImageDto(
    @SerializedName("image_id")
    val imageId: String,
    @SerializedName("file_name")
    val fileName: String,
    @SerializedName("file_path")
    val filePath: String?,
    val url: String?,
)

data class TagDto(
    val name: String?,
    val price: BigDecimal?,
)

data class CreateProductRequestDto(
    val title: String,
    val description: String,
    @SerializedName("description_short")
    val descriptionShort: String?,
    val tags: List<CreateProductTagRequestDto>,
)

data class UpdateProductRequestDto(
    val title: String?,
    val description: String?,
    @SerializedName("description_short")
    val descriptionShort: String?,
)

data class CreateProductTagRequestDto(
    val name: String?,
    val weight: BigDecimal?,
    val price: BigDecimal?,
)

data class PublicUserInfoDto(
    val id: String,
    val username: String,
    val email: String,
    val role: String,
)
