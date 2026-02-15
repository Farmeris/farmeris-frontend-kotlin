package com.farmeris.mobile.admin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.admin.data.AdminRepository
import com.farmeris.mobile.core.rbac.RbacPolicy
import com.farmeris.mobile.core.rbac.UserRole
import com.farmeris.mobile.core.session.SessionStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val repository: AdminRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = mutableState.asStateFlow()

    private val mutableEffects = MutableSharedFlow<AdminUiEffect>()
    val effects = mutableEffects.asSharedFlow()

    init {
        viewModelScope.launch {
            SessionStore.session.collect { session ->
                val role = UserRole.fromWireValue(session?.role)
                val hasAdminAccess = RbacPolicy.canAccessAdmin(role)

                mutableState.update { current ->
                    current.copy(
                        hasAdminAccess = hasAdminAccess,
                        currentRole = role,
                        users = if (hasAdminAccess) current.users else emptyList(),
                        promotingUserId = if (hasAdminAccess) current.promotingUserId else null,
                        errorMessage = if (hasAdminAccess) current.errorMessage else null,
                    )
                }
            }
        }
    }

    fun onAction(action: AdminUiAction) {
        when (action) {
            AdminUiAction.LoadUsers -> loadUsers()
            is AdminUiAction.PromoteBuyerToSeller -> promoteBuyerToSeller(action.userId)
        }
    }

    private fun loadUsers() {
        val current = uiState.value
        if (!current.hasAdminAccess) {
            mutableState.update { it.copy(errorMessage = "Admin scope is required") }
            return
        }

        viewModelScope.launch {
            mutableState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    users = emptyList(),
                )
            }

            val result = repository.listAllUsers()
            result.fold(
                onSuccess = { users ->
                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            users = users,
                            errorMessage = if (users.isEmpty()) "No users found" else null,
                        )
                    }
                },
                onFailure = { error ->
                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Failed to load users",
                        )
                    }
                },
            )
        }
    }

    private fun promoteBuyerToSeller(userId: String) {
        val current = uiState.value
        if (!current.hasAdminAccess) {
            mutableState.update { it.copy(errorMessage = "Admin scope is required") }
            return
        }

        if (!isValidUuid(userId)) {
            mutableState.update { it.copy(errorMessage = "User ID must be a valid UUID") }
            return
        }

        val target = current.users.firstOrNull { it.id == userId }
        if (target == null) {
            mutableState.update { it.copy(errorMessage = "Selected user not found") }
            return
        }

        if (!RbacPolicy.canPromoteTargetToSeller(target.role)) {
            viewModelScope.launch {
                mutableEffects.emit(AdminUiEffect.ShowMessage("Only buyer can be promoted to seller"))
            }
            return
        }

        viewModelScope.launch {
            mutableState.update {
                it.copy(
                    promotingUserId = userId,
                    errorMessage = null,
                )
            }

            val result = repository.verifySeller(userId)
            result.fold(
                onSuccess = { message ->
                    mutableState.update { state ->
                        state.copy(
                            promotingUserId = null,
                            users = state.users.map { user ->
                                if (user.id == userId) {
                                    user.copy(role = UserRole.SELLER, verified = true)
                                } else {
                                    user
                                }
                            },
                        )
                    }
                    mutableEffects.emit(AdminUiEffect.ShowMessage(message.ifBlank { "User promoted to seller" }))
                },
                onFailure = { error ->
                    mutableState.update {
                        it.copy(
                            promotingUserId = null,
                            errorMessage = error.message ?: "Failed to promote user",
                        )
                    }
                },
            )
        }
    }

    private fun isValidUuid(value: String): Boolean {
        return try {
            UUID.fromString(value)
            true
        } catch (_: IllegalArgumentException) {
            false
        }
    }
}
