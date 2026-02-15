package com.farmeris.mobile.userprofile.model

data class UserProfile(
    val id: String,
    val userId: String,
    val name: String,
    val owner: String,
    val contact: String,
    val address: String,
    val businessRegistrationNumber: String,
    val taxId: String,
    val vatNumber: String,
    val legalAddress: String,
) {
    fun summary(): String {
        return buildString {
            appendLine("User ID: $userId")
            appendLine("Name: ${name.ifBlank { "-" }}")
            appendLine("Owner: ${owner.ifBlank { "-" }}")
            appendLine("Contact: ${contact.ifBlank { "-" }}")
            appendLine("Address: ${address.ifBlank { "-" }}")
            appendLine("Business registration: ${businessRegistrationNumber.ifBlank { "-" }}")
            appendLine("Tax ID: ${taxId.ifBlank { "-" }}")
            appendLine("VAT number: ${vatNumber.ifBlank { "-" }}")
            append("Legal address: ${legalAddress.ifBlank { "-" }}")
        }
    }
}

data class UserProfileForm(
    val name: String,
    val owner: String,
    val contact: String,
    val address: String,
    val businessRegistrationNumber: String,
    val taxId: String,
    val vatNumber: String,
    val legalAddress: String,
)

data class SellerUserListItem(
    val userId: String,
    val title: String,
    val subtitle: String,
)
