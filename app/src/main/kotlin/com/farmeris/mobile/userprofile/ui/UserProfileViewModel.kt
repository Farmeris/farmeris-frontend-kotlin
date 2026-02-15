package com.farmeris.mobile.userprofile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.core.session.SessionStore
import com.farmeris.mobile.userprofile.data.UserProfileRepository
import com.farmeris.mobile.userprofile.model.UserProfile
import com.farmeris.mobile.userprofile.model.UserProfileForm
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val repository: UserProfileRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(UserProfileUiState())
    val uiState: StateFlow<UserProfileUiState> = mutableState.asStateFlow()

    private val mutableEvents = MutableSharedFlow<UserProfileUiEvent>()
    val events = mutableEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            SessionStore.session.collect { session ->
                mutableState.update {
                    it.copy(
                        hasSession = session != null,
                        lookupUserIdInput = session?.userId ?: it.lookupUserIdInput,
                    )
                }
            }
        }
    }

    fun onLookupUserIdChanged(value: String) {
        mutableState.update { it.copy(lookupUserIdInput = value.trim(), errorMessage = null) }
    }

    fun onNameChanged(value: String) = mutableState.update { it.copy(nameInput = value, errorMessage = null) }
    fun onOwnerChanged(value: String) = mutableState.update { it.copy(ownerInput = value, errorMessage = null) }
    fun onContactChanged(value: String) = mutableState.update { it.copy(contactInput = value, errorMessage = null) }
    fun onAddressChanged(value: String) = mutableState.update { it.copy(addressInput = value, errorMessage = null) }
    fun onBusinessRegistrationNumberChanged(value: String) = mutableState.update {
        it.copy(businessRegistrationNumberInput = value, errorMessage = null)
    }
    fun onTaxIdChanged(value: String) = mutableState.update { it.copy(taxIdInput = value, errorMessage = null) }
    fun onVatNumberChanged(value: String) = mutableState.update { it.copy(vatNumberInput = value, errorMessage = null) }
    fun onLegalAddressChanged(value: String) = mutableState.update { it.copy(legalAddressInput = value, errorMessage = null) }

    fun loadByLookupUserId() {
        val userId = uiState.value.lookupUserIdInput
        if (userId.isBlank()) {
            mutableState.update { it.copy(errorMessage = "User ID is required") }
            return
        }

        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getByUserId(userId)
            mutableState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { profile ->
                    fillFromProfile(profile)
                },
                onFailure = { error ->
                    mutableState.update { it.copy(errorMessage = error.message ?: "Failed to load profile") }
                },
            )
        }
    }

    fun loadMine() {
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getMine()
            mutableState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { profile -> fillFromProfile(profile) },
                onFailure = { error ->
                    mutableState.update { it.copy(errorMessage = error.message ?: "Failed to load my profile") }
                },
            )
        }
    }

    fun saveMine() {
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.saveMine(currentForm())
            mutableState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { profile ->
                    fillFromProfile(profile)
                    mutableEvents.emit(UserProfileUiEvent.ShowMessage("Profile saved"))
                },
                onFailure = { error ->
                    mutableState.update { it.copy(errorMessage = error.message ?: "Failed to save profile") }
                },
            )
        }
    }

    fun updateMine() {
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.updateMine(currentForm())
            mutableState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { profile ->
                    fillFromProfile(profile)
                    mutableEvents.emit(UserProfileUiEvent.ShowMessage("Profile updated"))
                },
                onFailure = { error ->
                    mutableState.update { it.copy(errorMessage = error.message ?: "Failed to update profile") }
                },
            )
        }
    }

    fun deleteMine() {
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.deleteMine()
            mutableState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = { message ->
                    mutableState.update {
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
                        )
                    }
                    mutableEvents.emit(UserProfileUiEvent.ShowMessage(message.ifBlank { "Profile deleted" }))
                },
                onFailure = { error ->
                    mutableState.update { it.copy(errorMessage = error.message ?: "Failed to delete profile") }
                },
            )
        }
    }

    private fun fillFromProfile(profile: UserProfile) {
        mutableState.update {
            it.copy(
                loadedProfile = profile,
                lookupUserIdInput = profile.userId,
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
}
