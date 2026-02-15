package com.farmeris.mobile.userprofile.model

import com.farmeris.mobile.core.rbac.UserRole

fun UserInfoDto.toUserProfile(): UserProfile {
    return UserProfile(
        id = id,
        userId = userId,
        name = name.orEmpty(),
        owner = owner.orEmpty(),
        contact = contact.orEmpty(),
        address = address.orEmpty(),
        businessRegistrationNumber = businessRegistrationNumber.orEmpty(),
        taxId = taxId.orEmpty(),
        vatNumber = vatNumber.orEmpty(),
        legalAddress = legalAddress.orEmpty(),
    )
}

fun PublicUserInfoDto.toSellerListItemOrNull(): SellerUserListItem? {
    if (UserRole.fromWireValue(role) != UserRole.SELLER) {
        return null
    }

    return SellerUserListItem(
        userId = id,
        title = username.ifBlank { id },
        subtitle = email,
    )
}

fun UserProfileForm.toRequestDto(): UpsertUserInfoRequestDto {
    fun nullableTrimmed(value: String): String? {
        val trimmed = value.trim()
        return if (trimmed.isEmpty()) null else trimmed
    }

    return UpsertUserInfoRequestDto(
        name = nullableTrimmed(name),
        owner = nullableTrimmed(owner),
        contact = nullableTrimmed(contact),
        address = nullableTrimmed(address),
        businessRegistrationNumber = nullableTrimmed(businessRegistrationNumber),
        taxId = nullableTrimmed(taxId),
        vatNumber = nullableTrimmed(vatNumber),
        legalAddress = nullableTrimmed(legalAddress),
    )
}
