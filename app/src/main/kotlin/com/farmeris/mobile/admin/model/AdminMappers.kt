package com.farmeris.mobile.admin.model

import com.farmeris.mobile.core.rbac.UserRole

fun AdminUserDto.toAdminUser(): AdminUser {
    return AdminUser(
        id = id,
        username = username,
        email = email,
        role = UserRole.fromWireValue(role),
        verified = verified,
    )
}
