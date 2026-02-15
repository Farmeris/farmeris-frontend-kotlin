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
    val sessionUserId: String? = null,
    val isEditMode: Boolean = false,
)

sealed interface UserProfileUiAction {
    data class LookupUserIdChanged(val value: String) : UserProfileUiAction
    data class NameChanged(val value: String) : UserProfileUiAction
    data class OwnerChanged(val value: String) : UserProfileUiAction
    data class ContactChanged(val value: String) : UserProfileUiAction
    data class AddressChanged(val value: String) : UserProfileUiAction
    data class BusinessRegistrationNumberChanged(val value: String) : UserProfileUiAction
    data class TaxIdChanged(val value: String) : UserProfileUiAction
    data class VatNumberChanged(val value: String) : UserProfileUiAction
    data class LegalAddressChanged(val value: String) : UserProfileUiAction
    data object LoadByLookupUserId : UserProfileUiAction
    data object LoadMine : UserProfileUiAction
    data object EnterEditMode : UserProfileUiAction
    data object CancelEditMode : UserProfileUiAction
    data object SaveMine : UserProfileUiAction
    data object UpdateMine : UserProfileUiAction
    data object DeleteMine : UserProfileUiAction
}

sealed interface UserProfileUiEffect {
    data class ShowMessage(val message: String) : UserProfileUiEffect
}
