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

sealed interface AdminUiAction {
    data object LoadUsers : AdminUiAction
    data class PromoteBuyerToSeller(val userId: String) : AdminUiAction
}

sealed interface AdminUiEffect {
    data class ShowMessage(val message: String) : AdminUiEffect
}
