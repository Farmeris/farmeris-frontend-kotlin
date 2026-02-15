package com.farmeris.mobile.orchestration

import androidx.appcompat.app.AppCompatActivity
import com.farmeris.mobile.R
import com.farmeris.mobile.admin.ui.AdminSectionUi
import com.farmeris.mobile.admin.ui.AdminViewModel
import com.farmeris.mobile.auth.ui.AuthLoginForm
import com.farmeris.mobile.auth.ui.AuthRegisterForm
import com.farmeris.mobile.auth.ui.AuthSectionUi
import com.farmeris.mobile.auth.ui.AuthUiAction
import com.farmeris.mobile.auth.ui.AuthViewModel
import com.farmeris.mobile.navigation.MainMenuViewModel
import com.farmeris.mobile.navigation.MainNavigationUi
import com.farmeris.mobile.products.navigation.ProductFlowCoordinator
import com.farmeris.mobile.products.owner.ui.OwnerProductsUiAction
import com.farmeris.mobile.products.owner.ui.OwnerProductsViewModel
import com.farmeris.mobile.products.ui.CreateProductForm
import com.farmeris.mobile.products.ui.ProductsSectionUi
import com.farmeris.mobile.userprofile.ui.UserProfileFormValues
import com.farmeris.mobile.userprofile.ui.UserProfileUiAction
import com.farmeris.mobile.userprofile.ui.UserProfileSectionUi
import com.farmeris.mobile.userprofile.ui.UserProfileViewModel
import com.farmeris.mobile.admin.ui.AdminUiAction

class MainActionBinder(
    private val activity: AppCompatActivity,
    private val navigationUi: MainNavigationUi,
    private val mainMenuViewModel: MainMenuViewModel,
    private val authUi: AuthSectionUi,
    private val authViewModel: AuthViewModel,
    private val productsUi: ProductsSectionUi,
    private val productFlowCoordinator: ProductFlowCoordinator,
    private val ownerProductsViewModel: OwnerProductsViewModel,
    private val userProfileUi: UserProfileSectionUi,
    private val userProfileViewModel: UserProfileViewModel,
    private val adminUi: AdminSectionUi,
    private val adminViewModel: AdminViewModel,
    private val onUploadGallery: () -> Unit,
    private val onUploadCard: () -> Unit,
) {
    fun bindAll() {
        bindNavigationActions()
        bindAuthActions()
        bindProductsActions()
        bindUserProfileActions()
        bindAdminActions()
    }

    private fun bindNavigationActions() {
        navigationUi.bindMenuActions(
            onOpenAuth = { mainMenuViewModel.openAuth() },
            onOpenProducts = { productFlowCoordinator.onProductsMenuOpened() },
            onOpenUserProfile = { mainMenuViewModel.openUserProfile() },
            onOpenAdmin = { mainMenuViewModel.openAdmin() },
        )
    }

    private fun bindAuthActions() {
        authUi.bindActions(
            onSwitchLoginMode = { authViewModel.onAction(AuthUiAction.SwitchToLoginMode) },
            onSwitchRegisterMode = { authViewModel.onAction(AuthUiAction.SwitchToRegisterMode) },
            onStartGoogleOAuth = { authViewModel.onAction(AuthUiAction.StartGoogleOAuth) },
            onLogin = { form: AuthLoginForm ->
                authViewModel.onAction(AuthUiAction.LoginInputChanged(form.login))
                authViewModel.onAction(AuthUiAction.LoginPasswordInputChanged(form.password))
                authViewModel.onAction(AuthUiAction.SubmitLogin)
            },
            onRegister = { form: AuthRegisterForm ->
                authViewModel.onAction(AuthUiAction.RegisterUsernameChanged(form.username))
                authViewModel.onAction(AuthUiAction.RegisterEmailChanged(form.email))
                authViewModel.onAction(AuthUiAction.RegisterPasswordChanged(form.password))
                authViewModel.onAction(AuthUiAction.RegisterPasswordConfirmationChanged(form.passwordConfirmation))
                authViewModel.onAction(AuthUiAction.SubmitRegister)
            },
            onRefreshCsrf = { authViewModel.onAction(AuthUiAction.RefreshCsrfToken) },
            onLogout = { authViewModel.onAction(AuthUiAction.Logout) },
        )
    }

    private fun bindProductsActions() {
        productsUi.bindActions(
            onLoadAllProducts = { productFlowCoordinator.onLoadAllProducts() },
            onOpenProductCreate = { mainMenuViewModel.openProductCreate() },
            onOpenMyProductsManage = {
                productFlowCoordinator.onOpenMyProductsManage(
                    loginRequiredMessage = activity.getString(R.string.auth_login_required),
                )
            },
            onCreateProduct = { form: CreateProductForm ->
                ownerProductsViewModel.onAction(
                    OwnerProductsUiAction.CreateProduct(
                        titleInput = form.title,
                        descriptionInput = form.description,
                        descriptionShortInput = form.descriptionShort,
                        tagNameInput = form.tagName,
                        tagPriceInput = form.tagPrice,
                    ),
                )
            },
            onCreateTitleChanged = { value ->
                ownerProductsViewModel.onAction(OwnerProductsUiAction.CreateTitleChanged(value))
            },
            onCreateDescriptionChanged = { value ->
                ownerProductsViewModel.onAction(OwnerProductsUiAction.CreateDescriptionChanged(value))
            },
            onCreateDescriptionShortChanged = { value ->
                ownerProductsViewModel.onAction(OwnerProductsUiAction.CreateDescriptionShortChanged(value))
            },
            onCreateTagNameChanged = { value ->
                ownerProductsViewModel.onAction(OwnerProductsUiAction.CreateTagNameChanged(value))
            },
            onCreateTagPriceChanged = { value ->
                ownerProductsViewModel.onAction(OwnerProductsUiAction.CreateTagPriceChanged(value))
            },
            onCreateBack = { productFlowCoordinator.onCreateBack() },
            onManageTitleChanged = { value ->
                ownerProductsViewModel.onAction(OwnerProductsUiAction.ManageTitleChanged(value))
            },
            onManageDescriptionChanged = { value ->
                ownerProductsViewModel.onAction(OwnerProductsUiAction.ManageDescriptionChanged(value))
            },
            onManageDescriptionShortChanged = { value ->
                ownerProductsViewModel.onAction(OwnerProductsUiAction.ManageDescriptionShortChanged(value))
            },
            onManageSave = { ownerProductsViewModel.onAction(OwnerProductsUiAction.SaveManagedProductDetails) },
            onManagePreview = {
                productFlowCoordinator.onManagePreview(
                    productRequiredMessage = activity.getString(
                        R.string.products_manage_open_product_first,
                    ),
                )
            },
            onManageBack = { productFlowCoordinator.onManageBack() },
            onUploadGallery = onUploadGallery,
            onUploadCard = onUploadCard,
            onDetailBack = { productFlowCoordinator.onDetailBack() },
        )
    }

    private fun bindUserProfileActions() {
        userProfileUi.bindActions(
            onLoadById = { lookupUserId ->
                userProfileViewModel.onAction(UserProfileUiAction.LookupUserIdChanged(lookupUserId))
                userProfileViewModel.onAction(UserProfileUiAction.LoadByLookupUserId)
            },
            onLoadMine = { userProfileViewModel.onAction(UserProfileUiAction.LoadMine) },
            onSave = {
                syncUserProfileFormInputs()
                userProfileViewModel.onAction(UserProfileUiAction.SaveMine)
            },
            onUpdate = {
                syncUserProfileFormInputs()
                userProfileViewModel.onAction(UserProfileUiAction.UpdateMine)
            },
            onDelete = { userProfileViewModel.onAction(UserProfileUiAction.DeleteMine) },
        )
    }

    private fun bindAdminActions() {
        adminUi.bindLoadUsers { adminViewModel.onAction(AdminUiAction.LoadUsers) }
    }

    private fun syncUserProfileFormInputs() {
        val values: UserProfileFormValues = userProfileUi.currentFormValues()

        userProfileViewModel.onAction(UserProfileUiAction.NameChanged(values.name))
        userProfileViewModel.onAction(UserProfileUiAction.OwnerChanged(values.owner))
        userProfileViewModel.onAction(UserProfileUiAction.ContactChanged(values.contact))
        userProfileViewModel.onAction(UserProfileUiAction.AddressChanged(values.address))
        userProfileViewModel.onAction(
            UserProfileUiAction.BusinessRegistrationNumberChanged(values.businessRegistrationNumber),
        )
        userProfileViewModel.onAction(UserProfileUiAction.TaxIdChanged(values.taxId))
        userProfileViewModel.onAction(UserProfileUiAction.VatNumberChanged(values.vatNumber))
        userProfileViewModel.onAction(UserProfileUiAction.LegalAddressChanged(values.legalAddress))
    }
}
