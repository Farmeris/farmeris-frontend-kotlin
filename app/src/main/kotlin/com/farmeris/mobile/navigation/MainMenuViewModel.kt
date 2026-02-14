package com.farmeris.mobile.navigation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainMenuViewModel : ViewModel() {
    private val mutableDestination = MutableStateFlow(MainDestination.AUTH)
    val destination: StateFlow<MainDestination> = mutableDestination.asStateFlow()

    fun openAuth() {
        mutableDestination.value = MainDestination.AUTH
    }

    fun openProducts() {
        mutableDestination.value = MainDestination.PRODUCTS
    }

    fun openUserProfile() {
        mutableDestination.value = MainDestination.USER_PROFILE
    }
}
