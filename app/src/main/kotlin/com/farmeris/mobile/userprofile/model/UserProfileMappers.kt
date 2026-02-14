package com.farmeris.mobile.userprofile.model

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
