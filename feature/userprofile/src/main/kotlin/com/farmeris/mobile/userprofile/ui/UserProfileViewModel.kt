package com.farmeris.mobile.userprofile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.products.viewer.data.ViewerProductsGateway
import com.farmeris.mobile.core.session.SessionRepository
import com.farmeris.mobile.userprofile.data.UserProfileRepository
import com.farmeris.mobile.userprofile.model.SellerUserListItem
import com.farmeris.mobile.userprofile.model.UserProfile
import com.farmeris.mobile.userprofile.model.UserProfileForm
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val repository: UserProfileRepository,
    private val sessionRepository: SessionRepository,
    private val viewerProductsGateway: ViewerProductsGateway,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(UserProfileUiState())
    val uiState: StateFlow<UserProfileUiState> = mutableUiState.asStateFlow()

    private val mutableEffects = MutableSharedFlow<UserProfileUiEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val effects: SharedFlow<UserProfileUiEffect> = mutableEffects.asSharedFlow()

    init {
        viewModelScope.launch {
            sessionRepository.session.collect { session ->
                mutableUiState.update {
                    val sessionUserId = session?.userId
                    val targetUserId = it.loadedProfile?.userId ?: it.selectedSeller?.userId
                    val isOwnerContext = sessionUserId != null && targetUserId == sessionUserId
                    it.copy(
                        hasSession = session != null,
                        sessionUserId = sessionUserId,
                        isEditMode = it.isEditMode && isOwnerContext,
                        isManageProductsMode = it.isManageProductsMode && isOwnerContext && !it.isEditMode,
                        isDeleteConfirmationMode = it.isDeleteConfirmationMode && isOwnerContext && it.isEditMode,
                        isDeleteFinalConfirmationMode = it.isDeleteFinalConfirmationMode &&
                            isOwnerContext &&
                            it.isEditMode &&
                            it.isDeleteConfirmationMode,
                    )
                }
            }
        }
        loadSellerUsers()
    }

    fun onAction(action: UserProfileUiAction) {
        when (action) {
            is UserProfileUiAction.SellerSearchQueryChanged -> onSellerSearchQueryChanged(action.value)
            is UserProfileUiAction.NameChanged -> onNameChanged(action.value)
            is UserProfileUiAction.OwnerChanged -> onOwnerChanged(action.value)
            is UserProfileUiAction.ContactChanged -> onContactChanged(action.value)
            is UserProfileUiAction.AddressChanged -> onAddressChanged(action.value)
            is UserProfileUiAction.BusinessRegistrationNumberChanged -> onBusinessRegistrationNumberChanged(action.value)
            is UserProfileUiAction.TaxIdChanged -> onTaxIdChanged(action.value)
            is UserProfileUiAction.VatNumberChanged -> onVatNumberChanged(action.value)
            is UserProfileUiAction.LegalAddressChanged -> onLegalAddressChanged(action.value)
            UserProfileUiAction.LoadSellerUsers -> loadSellerUsers()
            is UserProfileUiAction.OpenSellerProfile -> openSellerProfile(action.userId)
            UserProfileUiAction.LoadMine -> loadMine()
            UserProfileUiAction.EnterEditMode -> enterEditMode()
            UserProfileUiAction.CancelEditMode -> cancelEditMode()
            UserProfileUiAction.EnterManageProductsMode -> enterManageProductsMode()
            UserProfileUiAction.ExitManageProductsMode -> exitManageProductsMode()
            UserProfileUiAction.EnterDeleteConfirmationMode -> enterDeleteConfirmationMode()
            UserProfileUiAction.EnterDeleteFinalConfirmationMode -> enterDeleteFinalConfirmationMode()
            UserProfileUiAction.ExitDeleteFinalConfirmationMode -> exitDeleteFinalConfirmationMode()
            UserProfileUiAction.ExitDeleteConfirmationMode -> exitDeleteConfirmationMode()
            UserProfileUiAction.SaveMine -> saveMine()
            UserProfileUiAction.UpdateMine -> updateMine()
            UserProfileUiAction.DeleteMine -> deleteMine()
        }
    }

    private fun onSellerSearchQueryChanged(value: String) {
        mutableUiState.update { it.copy(sellerSearchQuery = value, errorMessage = null) }
    }

    private fun onNameChanged(value: String) = mutableUiState.update { it.copy(nameInput = value, errorMessage = null) }
    private fun onOwnerChanged(value: String) = mutableUiState.update { it.copy(ownerInput = value, errorMessage = null) }
    private fun onContactChanged(value: String) = mutableUiState.update { it.copy(contactInput = value, errorMessage = null) }
    private fun onAddressChanged(value: String) = mutableUiState.update { it.copy(addressInput = value, errorMessage = null) }
    private fun onBusinessRegistrationNumberChanged(value: String) = mutableUiState.update {
        it.copy(businessRegistrationNumberInput = value, errorMessage = null)
    }
    private fun onTaxIdChanged(value: String) = mutableUiState.update { it.copy(taxIdInput = value, errorMessage = null) }
    private fun onVatNumberChanged(value: String) = mutableUiState.update { it.copy(vatNumberInput = value, errorMessage = null) }
    private fun onLegalAddressChanged(value: String) = mutableUiState.update { it.copy(legalAddressInput = value, errorMessage = null) }

    private fun loadSellerUsers() {
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isSellerUsersLoading = true,
                    sellerUsersErrorMessage = null,
                )
            }

            val result = repository.listSellerUsers()
            result.fold(
                onSuccess = { sellers ->
                    mutableUiState.update { state ->
                        state.copy(
                            isSellerUsersLoading = false,
                            sellerUsers = sellers,
                            sellerUsersErrorMessage = null,
                            selectedSeller = sellers.firstOrNull { it.userId == state.selectedSeller?.userId },
                        )
                    }
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isSellerUsersLoading = false,
                            sellerUsers = emptyList(),
                            sellerUsersErrorMessage = error.message ?: "Failed to load seller users",
                        )
                    }
                },
            )
        }
    }

    private fun openSellerProfile(userId: String) {
        val normalizedUserId = userId.trim()
        if (normalizedUserId.isBlank()) {
            mutableUiState.update { it.copy(errorMessage = "User ID is required") }
            return
        }

        mutableUiState.update { state ->
            state.copy(
                selectedSeller = state.sellerUsers.firstOrNull { it.userId == normalizedUserId }
                    ?: SellerUserListItem(
                        userId = normalizedUserId,
                        title = normalizedUserId,
                        subtitle = "",
                    ),
                loadedProfile = null,
                isEditMode = false,
                isManageProductsMode = false,
                isDeleteConfirmationMode = false,
                isDeleteFinalConfirmationMode = false,
                errorMessage = null,
            )
        }
        loadSellerProducts(normalizedUserId)
        loadProfileByUserId(normalizedUserId)
    }

    private fun loadProfileByUserId(userId: String) {
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                )
            }
            val result = repository.getByUserId(userId)
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { profile -> fillFromProfile(profile) },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            errorMessage = error.message ?: "Failed to load profile",
                        )
                    }
                },
            )
        }
    }

    private fun loadMine() {
        viewModelScope.launch {
            val sessionUserId = uiState.value.sessionUserId
            if (sessionUserId.isNullOrBlank()) {
                mutableUiState.update { it.copy(errorMessage = "Login required to load your profile") }
                return@launch
            }

            mutableUiState.update {
                val selectedSeller = it.sellerUsers.firstOrNull { seller -> seller.userId == sessionUserId }
                    ?: SellerUserListItem(
                        userId = sessionUserId,
                        title = sessionUserId,
                        subtitle = "",
                    )
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    loadedProfile = null,
                    selectedSeller = selectedSeller,
                    isEditMode = false,
                    isManageProductsMode = false,
                    isDeleteConfirmationMode = false,
                    isDeleteFinalConfirmationMode = false,
                    nameInput = "",
                    ownerInput = "",
                    contactInput = "",
                    addressInput = "",
                    businessRegistrationNumberInput = "",
                    taxIdInput = "",
                    vatNumberInput = "",
                    legalAddressInput = "",
                    sellerProducts = emptyList(),
                    sellerProductsErrorMessage = null,
                    isSellerProductsLoading = true,
                )
            }
            val result = repository.getMine()
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { profile ->
                    fillFromProfile(profile)
                    loadSellerProducts(profile.userId)
                },
                onFailure = { error ->
                    if (isNotFoundError(error)) {
                        mutableUiState.update {
                            it.copy(
                                errorMessage = null,
                                isEditMode = false,
                                isManageProductsMode = false,
                                isDeleteConfirmationMode = false,
                                isDeleteFinalConfirmationMode = false,
                            )
                        }
                        loadSellerProducts(sessionUserId)
                    } else {
                        mutableUiState.update {
                            it.copy(
                                errorMessage = error.message ?: "Failed to load my profile",
                                sellerProducts = emptyList(),
                                sellerProductsErrorMessage = null,
                                isSellerProductsLoading = false,
                            )
                        }
                    }
                },
            )
        }
    }

    private fun loadSellerProducts(userId: String) {
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    sellerProducts = emptyList(),
                    isSellerProductsLoading = true,
                    sellerProductsErrorMessage = null,
                )
            }
            val result = viewerProductsGateway.listBySeller(userId)
            result.fold(
                onSuccess = { products ->
                    mutableUiState.update {
                        it.copy(
                            sellerProducts = products,
                            isSellerProductsLoading = false,
                            sellerProductsErrorMessage = null,
                        )
                    }
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            sellerProducts = emptyList(),
                            isSellerProductsLoading = false,
                            sellerProductsErrorMessage = error.message ?: "Failed to load seller products",
                        )
                    }
                },
            )
        }
    }

    private fun enterEditMode() {
        val current = uiState.value
        if (!canEditCurrentProfile(current)) {
            mutableUiState.update { it.copy(errorMessage = "Only profile owner can edit this profile") }
            return
        }

        mutableUiState.update {
            it.copy(
                isEditMode = true,
                isManageProductsMode = false,
                isDeleteConfirmationMode = false,
                isDeleteFinalConfirmationMode = false,
                errorMessage = null,
            )
        }
    }

    private fun cancelEditMode() {
        val profile = uiState.value.loadedProfile
        if (profile == null) {
            mutableUiState.update {
                it.copy(
                    isEditMode = false,
                    isManageProductsMode = false,
                    isDeleteConfirmationMode = false,
                    isDeleteFinalConfirmationMode = false,
                    errorMessage = null,
                )
            }
            return
        }

        mutableUiState.update {
            it.copy(
                isEditMode = false,
                isManageProductsMode = false,
                isDeleteConfirmationMode = false,
                isDeleteFinalConfirmationMode = false,
                nameInput = profile.name,
                ownerInput = profile.owner,
                contactInput = profile.contact,
                addressInput = profile.address,
                businessRegistrationNumberInput = profile.businessRegistrationNumber,
                taxIdInput = profile.taxId,
                vatNumberInput = profile.vatNumber,
                legalAddressInput = profile.legalAddress,
                errorMessage = null,
            )
        }
    }

    private fun saveMine() {
        val current = uiState.value
        if (!canEditCurrentProfile(current)) {
            mutableUiState.update { it.copy(errorMessage = "Only profile owner can edit this profile") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.saveMine(currentForm())
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { profile ->
                    fillFromProfile(profile)
                    loadSellerProducts(profile.userId)
                    mutableEffects.emit(UserProfileUiEffect.ShowMessage("Profile saved"))
                },
                onFailure = { error ->
                    mutableUiState.update { it.copy(errorMessage = error.message ?: "Failed to save profile") }
                },
            )
        }
    }

    private fun updateMine() {
        val current = uiState.value
        if (!canEditCurrentProfile(current)) {
            mutableUiState.update { it.copy(errorMessage = "Only profile owner can edit this profile") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.updateMine(currentForm())
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { profile ->
                    fillFromProfile(profile)
                    loadSellerProducts(profile.userId)
                    mutableEffects.emit(UserProfileUiEffect.ShowMessage("Profile updated"))
                },
                onFailure = { error ->
                    mutableUiState.update { it.copy(errorMessage = error.message ?: "Failed to update profile") }
                },
            )
        }
    }

    private fun deleteMine() {
        val current = uiState.value
        if (!canEditCurrentProfile(current)) {
            mutableUiState.update { it.copy(errorMessage = "Only profile owner can edit this profile") }
            return
        }
        if (current.loadedProfile == null) {
            mutableUiState.update { it.copy(errorMessage = "Profile does not exist yet") }
            return
        }
        if (!current.isDeleteFinalConfirmationMode) {
            mutableUiState.update { it.copy(errorMessage = "Confirm profile deletion first") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteMine()
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { message ->
                    mutableUiState.update {
                        it.copy(
                            loadedProfile = null,
                            nameInput = "",
                            ownerInput = "",
                            contactInput = "",
                            addressInput = "",
                            businessRegistrationNumberInput = "",
                            taxIdInput = "",
                            vatNumberInput = "",
                            legalAddressInput = "",
                            isEditMode = false,
                            isManageProductsMode = false,
                            isDeleteConfirmationMode = false,
                            isDeleteFinalConfirmationMode = false,
                            sellerProducts = emptyList(),
                            isSellerProductsLoading = false,
                            sellerProductsErrorMessage = null,
                        )
                    }
                    mutableEffects.emit(UserProfileUiEffect.ShowMessage(message.ifBlank { "Profile deleted" }))
                },
                onFailure = { error ->
                    mutableUiState.update { it.copy(errorMessage = error.message ?: "Failed to delete profile") }
                },
            )
        }
    }

    private fun fillFromProfile(profile: UserProfile) {
        mutableUiState.update { state ->
            val selectedSeller = state.sellerUsers.firstOrNull { it.userId == profile.userId }
                ?: SellerUserListItem(
                    userId = profile.userId,
                    title = profile.name.ifBlank { profile.owner.ifBlank { profile.userId } },
                    subtitle = "",
                )
            state.copy(
                loadedProfile = profile,
                nameInput = profile.name,
                ownerInput = profile.owner,
                contactInput = profile.contact,
                addressInput = profile.address,
                businessRegistrationNumberInput = profile.businessRegistrationNumber,
                taxIdInput = profile.taxId,
                vatNumberInput = profile.vatNumber,
                legalAddressInput = profile.legalAddress,
                errorMessage = null,
                isEditMode = false,
                isManageProductsMode = false,
                isDeleteConfirmationMode = false,
                isDeleteFinalConfirmationMode = false,
                selectedSeller = selectedSeller,
            )
        }
    }

    private fun enterManageProductsMode() {
        val current = uiState.value
        if (!canEditCurrentProfile(current)) {
            mutableUiState.update { it.copy(errorMessage = "Only profile owner can manage products here") }
            return
        }

        mutableUiState.update {
            it.copy(
                isManageProductsMode = true,
                isEditMode = false,
                isDeleteConfirmationMode = false,
                isDeleteFinalConfirmationMode = false,
                errorMessage = null,
            )
        }
    }

    private fun exitManageProductsMode() {
        mutableUiState.update { it.copy(isManageProductsMode = false, errorMessage = null) }
    }

    private fun enterDeleteConfirmationMode() {
        val current = uiState.value
        if (!canEditCurrentProfile(current)) {
            mutableUiState.update { it.copy(errorMessage = "Only profile owner can edit this profile") }
            return
        }
        if (current.loadedProfile == null) {
            mutableUiState.update { it.copy(errorMessage = "Profile does not exist yet") }
            return
        }

        mutableUiState.update {
            it.copy(
                isDeleteConfirmationMode = true,
                isDeleteFinalConfirmationMode = false,
                errorMessage = null,
            )
        }
    }

    private fun enterDeleteFinalConfirmationMode() {
        val current = uiState.value
        if (!canEditCurrentProfile(current)) {
            mutableUiState.update { it.copy(errorMessage = "Only profile owner can edit this profile") }
            return
        }
        if (current.loadedProfile == null) {
            mutableUiState.update { it.copy(errorMessage = "Profile does not exist yet") }
            return
        }
        if (!current.isDeleteConfirmationMode) {
            mutableUiState.update { it.copy(errorMessage = "Open delete confirmation first") }
            return
        }

        mutableUiState.update {
            it.copy(
                isDeleteFinalConfirmationMode = true,
                errorMessage = null,
            )
        }
    }

    private fun exitDeleteConfirmationMode() {
        mutableUiState.update {
            it.copy(
                isDeleteConfirmationMode = false,
                isDeleteFinalConfirmationMode = false,
                errorMessage = null,
            )
        }
    }

    private fun exitDeleteFinalConfirmationMode() {
        mutableUiState.update { it.copy(isDeleteFinalConfirmationMode = false, errorMessage = null) }
    }

    private fun currentForm(): UserProfileForm {
        val state = uiState.value
        return UserProfileForm(
            name = state.nameInput,
            owner = state.ownerInput,
            contact = state.contactInput,
            address = state.addressInput,
            businessRegistrationNumber = state.businessRegistrationNumberInput,
            taxId = state.taxIdInput,
            vatNumber = state.vatNumberInput,
            legalAddress = state.legalAddressInput,
        )
    }

    private fun canEditCurrentProfile(state: UserProfileUiState): Boolean {
        val sessionUserId = state.sessionUserId ?: return false
        val targetUserId = state.loadedProfile?.userId ?: state.selectedSeller?.userId ?: return false
        return targetUserId == sessionUserId
    }

    private fun isNotFoundError(error: Throwable): Boolean {
        val message = error.message ?: return false
        return message.contains("not found", ignoreCase = true) ||
            message.contains("404")
    }
}
