package com.farmeris.mobile.navigation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainMenuViewModel : ViewModel() {
    private val mutableDestination = MutableStateFlow(MainDestination.AUTH)
    val destination: StateFlow<MainDestination> = mutableDestination.asStateFlow()
    private var adminAccessEnabled: Boolean = false

    fun openAuth() {
        mutableDestination.value = MainDestination.AUTH
    }

    fun openProducts() {
        mutableDestination.value = MainDestination.PRODUCTS
    }

    fun openMaps() {
        mutableDestination.value = MainDestination.MAPS
    }

    fun openProductCreate() {
        mutableDestination.value = MainDestination.PRODUCT_CREATE
    }

    fun openProductManage() {
        mutableDestination.value = MainDestination.PRODUCT_MANAGE
    }

    fun openProductDetail() {
        mutableDestination.value = MainDestination.PRODUCT_DETAIL
    }

    fun openUserProfile() {
        mutableDestination.value = MainDestination.USER_PROFILE
    }

    fun openUserProfileDetail() {
        mutableDestination.value = MainDestination.USER_PROFILE_DETAIL
    }

    fun openAdmin() {
        if (adminAccessEnabled) {
            mutableDestination.value = MainDestination.ADMIN
        }
    }

    fun setAdminAccess(enabled: Boolean) {
        adminAccessEnabled = enabled
        if (!enabled && mutableDestination.value == MainDestination.ADMIN) {
            mutableDestination.value = MainDestination.AUTH
        }
    }
}
