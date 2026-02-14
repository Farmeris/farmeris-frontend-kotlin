package com.farmeris.mobile.admin.model

import com.farmeris.mobile.core.rbac.RbacPolicy
import com.farmeris.mobile.core.rbac.UserRole

data class AdminUser(
    val id: String,
    val username: String,
    val email: String,
    val role: UserRole,
    val verified: Boolean,
)

data class AdminUserListItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val roleLabel: String,
    val verifiedLabel: String,
    val canPromoteToSeller: Boolean,
    val isPromoting: Boolean,
)

fun AdminUser.toListItem(isPromoting: Boolean): AdminUserListItem {
    return AdminUserListItem(
        id = id,
        title = username,
        subtitle = email,
        roleLabel = role.wireValue,
        verifiedLabel = if (verified) "yes" else "no",
        canPromoteToSeller = RbacPolicy.canPromoteTargetToSeller(role),
        isPromoting = isPromoting,
    )
}
