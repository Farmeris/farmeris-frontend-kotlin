@file:kotlinx.serialization.UseSerializers(
    com.farmeris.mobile.core.serialization.BigDecimalAsJsonSerializer::class,
)

package com.farmeris.mobile.products.model

import java.math.BigDecimal
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Backend contract DTOs (JSON layer only).
@Serializable
data class ProductResponseDto(
    val product: ProductDto,
    @SerialName("gallery_images")
    val galleryImages: List<UploadedImageDto>,
    @SerialName("card_images")
    val cardImages: List<UploadedImageDto>,
    val tags: List<TagDto>,
)

@Serializable
data class ProductDto(
    val id: String,
    val title: String,
    val description: String,
    @SerialName("description_short")
    val descriptionShort: String?,
    @SerialName("seller_id")
    val sellerId: String,
)

@Serializable
data class UploadedImageDto(
    @SerialName("image_id")
    val imageId: String,
    @SerialName("file_name")
    val fileName: String,
    @SerialName("file_path")
    val filePath: String?,
    val url: String?,
)

@Serializable
data class TagDto(
    val name: String?,
    val price: BigDecimal?,
)

@Serializable
data class CreateProductRequestDto(
    val title: String,
    val description: String,
    @SerialName("description_short")
    val descriptionShort: String?,
    val tags: List<CreateProductTagRequestDto>,
)

@Serializable
data class UpdateProductRequestDto(
    val title: String?,
    val description: String?,
    @SerialName("description_short")
    val descriptionShort: String?,
)

@Serializable
data class CreateProductTagRequestDto(
    val name: String?,
    val weight: BigDecimal?,
    val price: BigDecimal?,
)

@Serializable
data class PublicUserInfoDto(
    val id: String,
    val username: String,
    val email: String,
    val role: String,
)
