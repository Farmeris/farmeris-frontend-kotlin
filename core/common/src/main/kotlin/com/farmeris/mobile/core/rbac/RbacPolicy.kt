package com.farmeris.mobile.core.rbac

object RbacPolicy {
    private val adminScopeRoles = setOf(
        UserRole.MODERATOR,
        UserRole.ADMIN,
        UserRole.SUPERADMIN,
    )
    private val productCreateRoles = setOf(
        UserRole.SELLER,
        UserRole.MODERATOR,
        UserRole.ADMIN,
        UserRole.SUPERADMIN,
    )

    fun canAccessAdmin(role: UserRole): Boolean {
        return role in adminScopeRoles
    }

    fun canAccessAdmin(roleWireValue: String?): Boolean {
        return canAccessAdmin(UserRole.fromWireValue(roleWireValue))
    }

    fun canPromoteTargetToSeller(targetRole: UserRole): Boolean {
        return targetRole == UserRole.BUYER
    }

    fun canCreateProduct(role: UserRole): Boolean {
        return role in productCreateRoles
    }
}
