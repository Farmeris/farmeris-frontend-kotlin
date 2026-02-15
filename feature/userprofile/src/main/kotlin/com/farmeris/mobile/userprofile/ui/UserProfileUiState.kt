package com.farmeris.mobile.userprofile.ui

import com.farmeris.mobile.userprofile.model.UserProfile
import com.farmeris.mobile.userprofile.model.SellerUserListItem
import com.farmeris.mobile.products.model.ProductListItem


data class UserProfileUiState(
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
    val isManageProductsMode: Boolean = false,
    val isDeleteConfirmationMode: Boolean = false,
    val isDeleteFinalConfirmationMode: Boolean = false,
    val sellerSearchQuery: String = "",
    val sellerUsers: List<SellerUserListItem> = emptyList(),
    val isSellerUsersLoading: Boolean = false,
    val sellerUsersErrorMessage: String? = null,
    val selectedSeller: SellerUserListItem? = null,
    val sellerProducts: List<ProductListItem> = emptyList(),
    val isSellerProductsLoading: Boolean = false,
    val sellerProductsErrorMessage: String? = null,
)

sealed interface UserProfileUiAction {
    data class SellerSearchQueryChanged(val value: String) : UserProfileUiAction
    data class NameChanged(val value: String) : UserProfileUiAction
    data class OwnerChanged(val value: String) : UserProfileUiAction
    data class ContactChanged(val value: String) : UserProfileUiAction
    data class AddressChanged(val value: String) : UserProfileUiAction
    data class BusinessRegistrationNumberChanged(val value: String) : UserProfileUiAction
    data class TaxIdChanged(val value: String) : UserProfileUiAction
    data class VatNumberChanged(val value: String) : UserProfileUiAction
    data class LegalAddressChanged(val value: String) : UserProfileUiAction
    data object LoadSellerUsers : UserProfileUiAction
    data class OpenSellerProfile(val userId: String) : UserProfileUiAction
    data object LoadMine : UserProfileUiAction
    data object EnterEditMode : UserProfileUiAction
    data object CancelEditMode : UserProfileUiAction
    data object EnterManageProductsMode : UserProfileUiAction
    data object ExitManageProductsMode : UserProfileUiAction
    data object EnterDeleteConfirmationMode : UserProfileUiAction
    data object EnterDeleteFinalConfirmationMode : UserProfileUiAction
    data object ExitDeleteFinalConfirmationMode : UserProfileUiAction
    data object ExitDeleteConfirmationMode : UserProfileUiAction
    data object SaveMine : UserProfileUiAction
    data object UpdateMine : UserProfileUiAction
    data object DeleteMine : UserProfileUiAction
}

sealed interface UserProfileUiEffect {
    data class ShowMessage(val message: String) : UserProfileUiEffect
}
