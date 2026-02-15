package com.farmeris.mobile.userprofile.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserInfoDto(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val name: String?,
    val owner: String?,
    val contact: String?,
    val address: String?,
    @SerialName("business_registration_number")
    val businessRegistrationNumber: String?,
    @SerialName("tax_id")
    val taxId: String?,
    @SerialName("vat_number")
    val vatNumber: String?,
    @SerialName("legal_address")
    val legalAddress: String?,
)

@Serializable
data class UpsertUserInfoRequestDto(
    val name: String?,
    val owner: String?,
    val contact: String?,
    val address: String?,
    @SerialName("business_registration_number")
    val businessRegistrationNumber: String?,
    @SerialName("tax_id")
    val taxId: String?,
    @SerialName("vat_number")
    val vatNumber: String?,
    @SerialName("legal_address")
    val legalAddress: String?,
)

@Serializable
data class PublicUserInfoDto(
    val id: String,
    val username: String,
    val email: String,
    val role: String,
)
