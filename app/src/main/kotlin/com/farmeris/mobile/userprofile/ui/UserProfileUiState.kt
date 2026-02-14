package com.farmeris.mobile.userprofile.ui

import com.farmeris.mobile.userprofile.model.UserProfile


data class UserProfileUiState(
    val lookupUserIdInput: String = "",
    val nameInput: String = "",
    val ownerInput: String = "",
    val contactInput: String = "",
    val addressInput: String = "",
    val businessRegistrationNumberInput: String = "",
    val taxIdInput: String = "",
    val vatNumberInput: String = "",
    val legalAddressInput: String = "",
    val loadedProfile: UserProfile? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val hasSession: Boolean = false,
)

sealed interface UserProfileUiEvent {
    data class ShowMessage(val message: String) : UserProfileUiEvent
}
