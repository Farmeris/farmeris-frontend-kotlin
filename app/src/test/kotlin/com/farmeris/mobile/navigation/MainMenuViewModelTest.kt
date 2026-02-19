package com.farmeris.mobile.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class MainMenuViewModelTest {
    @Test
    fun openAdmin_whenAccessDisabled_keepsCurrentDestination() {
        val viewModel = MainMenuViewModel()

        viewModel.openProducts()
        viewModel.openAdmin()

        assertEquals(MainDestination.PRODUCTS, viewModel.destination.value)
    }

    @Test
    fun openAdmin_whenAccessEnabled_navigatesToAdmin() {
        val viewModel = MainMenuViewModel()

        viewModel.setAdminAccess(true)
        viewModel.openAdmin()

        assertEquals(MainDestination.ADMIN, viewModel.destination.value)
    }

    @Test
    fun disableAdminAccess_whileOnAdmin_redirectsToAuth() {
        val viewModel = MainMenuViewModel()
        viewModel.setAdminAccess(true)
        viewModel.openAdmin()

        viewModel.setAdminAccess(false)

        assertEquals(MainDestination.AUTH, viewModel.destination.value)
    }

    @Test
    fun productDestinations_areSelectableIndependently() {
        val viewModel = MainMenuViewModel()

        viewModel.openProducts()
        assertEquals(MainDestination.PRODUCTS, viewModel.destination.value)

        viewModel.openMaps()
        assertEquals(MainDestination.MAPS, viewModel.destination.value)

        viewModel.openProductCreate()
        assertEquals(MainDestination.PRODUCT_CREATE, viewModel.destination.value)

        viewModel.openProductManage()
        assertEquals(MainDestination.PRODUCT_MANAGE, viewModel.destination.value)

        viewModel.openProductDetail()
        assertEquals(MainDestination.PRODUCT_DETAIL, viewModel.destination.value)
    }

    @Test
    fun userProfileDetail_destination_isSelectable() {
        val viewModel = MainMenuViewModel()

        viewModel.openUserProfileDetail()

        assertEquals(MainDestination.USER_PROFILE_DETAIL, viewModel.destination.value)
    }
}
