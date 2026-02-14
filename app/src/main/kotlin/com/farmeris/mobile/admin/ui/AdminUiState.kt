package com.farmeris.mobile.admin.ui

import com.farmeris.mobile.admin.model.AdminUser
import com.farmeris.mobile.core.rbac.UserRole

data class AdminUiState(
    val users: List<AdminUser> = emptyList(),
    val isLoading: Boolean = false,
    val promotingUserId: String? = null,
    val errorMessage: String? = null,
    val hasAdminAccess: Boolean = false,
    val currentRole: UserRole = UserRole.GUEST,
)

sealed interface AdminUiEvent {
    data class ShowMessage(val message: String) : AdminUiEvent
}
