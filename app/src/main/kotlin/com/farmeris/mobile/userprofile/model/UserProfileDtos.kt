package com.farmeris.mobile.userprofile.model

import com.google.gson.annotations.SerializedName

data class UserInfoDto(
    val id: String,
    @SerializedName("user_id")
    val userId: String,
    val name: String?,
    val owner: String?,
    val contact: String?,
    val address: String?,
    @SerializedName("business_registration_number")
    val businessRegistrationNumber: String?,
    @SerializedName("tax_id")
    val taxId: String?,
    @SerializedName("vat_number")
    val vatNumber: String?,
    @SerializedName("legal_address")
    val legalAddress: String?,
)

data class UpsertUserInfoRequestDto(
    val name: String?,
    val owner: String?,
    val contact: String?,
    val address: String?,
    @SerializedName("business_registration_number")
    val businessRegistrationNumber: String?,
    @SerializedName("tax_id")
    val taxId: String?,
    @SerializedName("vat_number")
    val vatNumber: String?,
    @SerializedName("legal_address")
    val legalAddress: String?,
)
