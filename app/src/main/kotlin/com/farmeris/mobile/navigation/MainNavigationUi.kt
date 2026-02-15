package com.farmeris.mobile.navigation

import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.farmeris.mobile.R

class MainNavigationUi(
    activity: AppCompatActivity,
) {
    private val menuAuthButton: Button = activity.findViewById(R.id.menuAuthButton)
    private val menuProductsButton: Button = activity.findViewById(R.id.menuProductsButton)
    private val menuUserProfileButton: Button = activity.findViewById(R.id.menuUserProfileButton)
    private val menuAdminButton: Button = activity.findViewById(R.id.menuAdminButton)

    private val authSection: View = activity.findViewById(R.id.authSection)
    private val productsSection: View = activity.findViewById(R.id.productsSection)
    private val productsCreateSection: View = activity.findViewById(R.id.productsCreateSection)
    private val productsManageSection: View = activity.findViewById(R.id.productsManageSection)
    private val productDetailSection: View = activity.findViewById(R.id.productDetailSection)
    private val userProfileSection: View = activity.findViewById(R.id.userProfileSection)
    private val adminSection: View = activity.findViewById(R.id.adminSection)

    fun bindMenuActions(
        onOpenAuth: () -> Unit,
        onOpenProducts: () -> Unit,
        onOpenUserProfile: () -> Unit,
        onOpenAdmin: () -> Unit,
    ) {
        menuAuthButton.setOnClickListener { onOpenAuth() }
        menuProductsButton.setOnClickListener { onOpenProducts() }
        menuUserProfileButton.setOnClickListener { onOpenUserProfile() }
        menuAdminButton.setOnClickListener { onOpenAdmin() }
    }

    fun setAdminButtonVisible(visible: Boolean) {
        menuAdminButton.visibility = if (visible) View.VISIBLE else View.GONE
    }

    fun renderDestination(
        destination: MainDestination,
        onProductDetailVisible: () -> Unit,
    ) {
        when (destination) {
            MainDestination.AUTH -> {
                authSection.visibility = View.VISIBLE
                productsSection.visibility = View.GONE
                productsCreateSection.visibility = View.GONE
                productsManageSection.visibility = View.GONE
                productDetailSection.visibility = View.GONE
                userProfileSection.visibility = View.GONE
                adminSection.visibility = View.GONE
                menuAuthButton.isEnabled = false
                menuProductsButton.isEnabled = true
                menuUserProfileButton.isEnabled = true
                menuAdminButton.isEnabled = true
            }

            MainDestination.PRODUCTS -> {
                authSection.visibility = View.GONE
                productsSection.visibility = View.VISIBLE
                productsCreateSection.visibility = View.GONE
                productsManageSection.visibility = View.GONE
                productDetailSection.visibility = View.GONE
                userProfileSection.visibility = View.GONE
                adminSection.visibility = View.GONE
                menuAuthButton.isEnabled = true
                menuProductsButton.isEnabled = false
                menuUserProfileButton.isEnabled = true
                menuAdminButton.isEnabled = true
            }

            MainDestination.PRODUCT_CREATE -> {
                authSection.visibility = View.GONE
                productsSection.visibility = View.GONE
                productsCreateSection.visibility = View.VISIBLE
                productsManageSection.visibility = View.GONE
                productDetailSection.visibility = View.GONE
                userProfileSection.visibility = View.GONE
                adminSection.visibility = View.GONE
                menuAuthButton.isEnabled = true
                menuProductsButton.isEnabled = true
                menuUserProfileButton.isEnabled = true
                menuAdminButton.isEnabled = true
            }

            MainDestination.PRODUCT_MANAGE -> {
                authSection.visibility = View.GONE
                productsSection.visibility = View.GONE
                productsCreateSection.visibility = View.GONE
                productsManageSection.visibility = View.VISIBLE
                productDetailSection.visibility = View.GONE
                userProfileSection.visibility = View.GONE
                adminSection.visibility = View.GONE
                menuAuthButton.isEnabled = true
                menuProductsButton.isEnabled = true
                menuUserProfileButton.isEnabled = true
                menuAdminButton.isEnabled = true
            }

            MainDestination.PRODUCT_DETAIL -> {
                authSection.visibility = View.GONE
                productsSection.visibility = View.GONE
                productsCreateSection.visibility = View.GONE
                productsManageSection.visibility = View.GONE
                productDetailSection.visibility = View.VISIBLE
                userProfileSection.visibility = View.GONE
                adminSection.visibility = View.GONE
                menuAuthButton.isEnabled = true
                menuProductsButton.isEnabled = true
                menuUserProfileButton.isEnabled = true
                menuAdminButton.isEnabled = true
                onProductDetailVisible()
            }

            MainDestination.USER_PROFILE -> {
                authSection.visibility = View.GONE
                productsSection.visibility = View.GONE
                productsCreateSection.visibility = View.GONE
                productsManageSection.visibility = View.GONE
                productDetailSection.visibility = View.GONE
                userProfileSection.visibility = View.VISIBLE
                adminSection.visibility = View.GONE
                menuAuthButton.isEnabled = true
                menuProductsButton.isEnabled = true
                menuUserProfileButton.isEnabled = false
                menuAdminButton.isEnabled = true
            }

            MainDestination.ADMIN -> {
                authSection.visibility = View.GONE
                productsSection.visibility = View.GONE
                productsCreateSection.visibility = View.GONE
                productsManageSection.visibility = View.GONE
                productDetailSection.visibility = View.GONE
                userProfileSection.visibility = View.GONE
                adminSection.visibility = View.VISIBLE
                menuAuthButton.isEnabled = true
                menuProductsButton.isEnabled = true
                menuUserProfileButton.isEnabled = true
                menuAdminButton.isEnabled = false
            }
        }
    }
}
