package com.farmeris.mobile.core.rbac

enum class UserRole(val wireValue: String) {
    GUEST("guest"),
    BUYER("buyer"),
    SELLER("seller"),
    MODERATOR("moderator"),
    ADMIN("admin"),
    SUPERADMIN("superadmin");

    companion object {
        fun fromWireValue(value: String?): UserRole {
            val normalized = value?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.wireValue == normalized } ?: GUEST
        }
    }
}
