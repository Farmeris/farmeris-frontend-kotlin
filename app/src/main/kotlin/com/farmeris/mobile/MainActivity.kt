package com.farmeris.mobile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.farmeris.mobile.admin.model.toListItem
import com.farmeris.mobile.admin.ui.AdminUiEvent
import com.farmeris.mobile.admin.ui.AdminUsersAdapter
import com.farmeris.mobile.admin.ui.AdminViewModel
import com.farmeris.mobile.auth.oauth.GoogleOAuthActivity
import com.farmeris.mobile.auth.ui.AuthMode
import com.farmeris.mobile.auth.ui.AuthUiEvent
import com.farmeris.mobile.auth.ui.AuthViewModel
import com.farmeris.mobile.core.rbac.RbacPolicy
import com.farmeris.mobile.core.session.SessionStore
import com.farmeris.mobile.navigation.MainDestination
import com.farmeris.mobile.navigation.MainMenuViewModel
import com.farmeris.mobile.products.model.ProductUploadImage
import com.farmeris.mobile.products.owner.ui.OwnerProductImagesAdapter
import com.farmeris.mobile.products.owner.ui.OwnerProductsUiEvent
import com.farmeris.mobile.products.owner.ui.OwnerProductsViewModel
import com.farmeris.mobile.products.viewer.ui.ViewerProductsAdapter
import com.farmeris.mobile.products.viewer.ui.ViewerProductsViewModel
import com.farmeris.mobile.userprofile.ui.UserProfileUiEvent
import com.farmeris.mobile.userprofile.ui.UserProfileViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private enum class ProductListMode {
        BROWSE_ALL,
        MANAGE_OWNED,
    }

    private enum class ProductDetailOrigin {
        PRODUCTS,
        MANAGE,
    }

    private val viewerProductsViewModel: ViewerProductsViewModel by viewModels()
    private val ownerProductsViewModel: OwnerProductsViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val userProfileViewModel: UserProfileViewModel by viewModels()
    private val adminViewModel: AdminViewModel by viewModels()
    private val mainMenuViewModel: MainMenuViewModel by viewModels()

    private lateinit var menuAuthButton: Button
    private lateinit var menuProductsButton: Button
    private lateinit var menuUserProfileButton: Button
    private lateinit var menuAdminButton: Button
    private lateinit var authSection: View
    private lateinit var productsSection: View
    private lateinit var productDetailSection: View
    private lateinit var userProfileSection: View
    private lateinit var adminSection: View

    private lateinit var authModeContainer: View
    private lateinit var authModeLoginButton: Button
    private lateinit var authModeRegisterButton: Button
    private lateinit var authGuestContainer: View
    private lateinit var authAuthenticatedContainer: View
    private lateinit var authLoginFieldsContainer: View
    private lateinit var authRegisterFieldsContainer: View

    private lateinit var authLoginInput: EditText
    private lateinit var authLoginPasswordInput: EditText
    private lateinit var authRegisterUsernameInput: EditText
    private lateinit var authRegisterEmailInput: EditText
    private lateinit var authRegisterPasswordInput: EditText
    private lateinit var authRegisterPasswordConfirmationInput: EditText

    private lateinit var authLoginButton: Button
    private lateinit var authRegisterButton: Button
    private lateinit var authGoogleOauthButton: Button
    private lateinit var authLogoutButton: Button
    private lateinit var authRefreshCsrfButton: Button

    private lateinit var authLoadingBar: ProgressBar
    private lateinit var authErrorText: TextView
    private lateinit var authSessionText: TextView

    private lateinit var loadAllProductsButton: Button
    private lateinit var openProductCreateButton: Button
    private lateinit var openMyProductsManageButton: Button
    private lateinit var productsLoadingBar: ProgressBar
    private lateinit var productsErrorText: TextView
    private lateinit var productsList: RecyclerView
    private lateinit var productsCreateSection: View
    private lateinit var productsManageSection: View
    private lateinit var productsCreateBackButton: Button
    private lateinit var productsManageBackButton: Button
    private lateinit var productsCreateTitleInput: EditText
    private lateinit var productsCreateDescriptionInput: EditText
    private lateinit var productsCreateDescriptionShortInput: EditText
    private lateinit var productsCreateTagNameInput: EditText
    private lateinit var productsCreateTagPriceInput: EditText
    private lateinit var productsCreateButton: Button
    private lateinit var productsCreateLoadingBar: ProgressBar
    private lateinit var productsCreateErrorText: TextView
    private lateinit var productsManageTitleInput: EditText
    private lateinit var productsManageDescriptionInput: EditText
    private lateinit var productsManageDescriptionShortInput: EditText
    private lateinit var productsManageSaveButton: Button
    private lateinit var productsManagePreviewButton: Button
    private lateinit var productsManageSaveLoadingBar: ProgressBar
    private lateinit var productsManageSaveErrorText: TextView
    private lateinit var productsManageGalleryImagesList: RecyclerView
    private lateinit var productsManageCardImagesList: RecyclerView
    private lateinit var productsManageGalleryEmptyText: TextView
    private lateinit var productsManageCardEmptyText: TextView
    private lateinit var productsCreatedProductIdText: TextView
    private lateinit var productsUploadGalleryButton: Button
    private lateinit var productsUploadCardButton: Button
    private lateinit var productsUploadLoadingBar: ProgressBar
    private lateinit var productsUploadErrorText: TextView
    private lateinit var productDetailBackButton: Button
    private lateinit var productDetailTitle: TextView
    private lateinit var productDetailBody: TextView
    private lateinit var productDetailLoadingBar: ProgressBar
    private lateinit var productDetailErrorText: TextView

    private lateinit var userProfileLookupUserIdInput: EditText
    private lateinit var userProfileLoadByIdButton: Button
    private lateinit var userProfileLoadMineButton: Button
    private lateinit var userProfileLoadingBar: ProgressBar
    private lateinit var userProfileErrorText: TextView
    private lateinit var userProfileSummaryText: TextView
    private lateinit var userProfileNameInput: EditText
    private lateinit var userProfileOwnerInput: EditText
    private lateinit var userProfileContactInput: EditText
    private lateinit var userProfileAddressInput: EditText
    private lateinit var userProfileBusinessRegistrationInput: EditText
    private lateinit var userProfileTaxIdInput: EditText
    private lateinit var userProfileVatNumberInput: EditText
    private lateinit var userProfileLegalAddressInput: EditText
    private lateinit var userProfileSaveButton: Button
    private lateinit var userProfileUpdateButton: Button
    private lateinit var userProfileDeleteButton: Button

    private lateinit var adminCurrentRoleText: TextView
    private lateinit var adminAccessHintText: TextView
    private lateinit var adminLoadUsersButton: Button
    private lateinit var adminLoadingBar: ProgressBar
    private lateinit var adminErrorText: TextView
    private lateinit var adminEmptyText: TextView
    private lateinit var adminUsersList: RecyclerView
    private var productListMode: ProductListMode = ProductListMode.BROWSE_ALL
    private var productDetailOrigin: ProductDetailOrigin = ProductDetailOrigin.PRODUCTS
    private val manageGalleryImagesAdapter = OwnerProductImagesAdapter(
        onDeleteClicked = { image ->
            ownerProductsViewModel.deleteGalleryImage(image.id)
        },
        onSetAsCardClicked = { image ->
            ownerProductsViewModel.setCardImageFromGallery(image.id)
        },
    )
    private val manageCardImagesAdapter = OwnerProductImagesAdapter(
        onDeleteClicked = {
            ownerProductsViewModel.deleteCardImage()
        },
    )

    private val productsAdapter = ViewerProductsAdapter { product ->
        if (productListMode == ProductListMode.MANAGE_OWNED) {
            ownerProductsViewModel.loadManagedProduct(product.id)
            mainMenuViewModel.openProductManage()
        } else {
            productDetailOrigin = ProductDetailOrigin.PRODUCTS
            viewerProductsViewModel.openProductDetail(product.id)
            mainMenuViewModel.openProductDetail()
        }
    }

    private val adminUsersAdapter = AdminUsersAdapter { item ->
        adminViewModel.promoteBuyerToSeller(item.id)
    }

    private val googleOauthLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val errorMessage = result.data?.getStringExtra(GoogleOAuthActivity.EXTRA_ERROR_MESSAGE)

        when {
            result.resultCode == RESULT_OK -> {
                showNotice(getString(R.string.auth_oauth_success))
            }

            !errorMessage.isNullOrBlank() -> {
                showNotice(errorMessage)
            }

            result.resultCode == RESULT_CANCELED -> {
                showNotice(getString(R.string.auth_oauth_cancelled))
            }
        }
    }

    private val galleryImagesPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents(),
    ) { uris ->
        val images = uris.mapNotNull { uri ->
            readImageFromUri(uri)
        }
        if (images.isNotEmpty()) {
            ownerProductsViewModel.uploadGalleryImagesForLastCreated(images)
        }
    }

    private val cardImagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        val image = uri?.let { readImageFromUri(it) } ?: return@registerForActivityResult
        ownerProductsViewModel.uploadCardImageForLastCreated(image)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupViews()
        setupLists()
        bindActions()
        collectMainMenuState()
        collectAuthUiState()
        collectAuthEvents()
        collectViewerProductsUiState()
        collectOwnerProductsUiState()
        collectOwnerProductsEvents()
        collectUserProfileUiState()
        collectUserProfileEvents()
        collectAdminUiState()
        collectAdminEvents()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (mainMenuViewModel.destination.value) {
                    MainDestination.PRODUCT_DETAIL -> {
                        viewerProductsViewModel.clearProductDetail()
                        if (productDetailOrigin == ProductDetailOrigin.MANAGE) {
                            mainMenuViewModel.openProductManage()
                        } else {
                            mainMenuViewModel.openProducts()
                        }
                    }

                    MainDestination.PRODUCT_CREATE -> {
                        mainMenuViewModel.openProducts()
                    }

                    MainDestination.PRODUCT_MANAGE -> {
                        mainMenuViewModel.openProducts()
                    }

                    else -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            }
        })
    }

    private fun setupViews() {
        menuAuthButton = findViewById(R.id.menuAuthButton)
        menuProductsButton = findViewById(R.id.menuProductsButton)
        menuUserProfileButton = findViewById(R.id.menuUserProfileButton)
        menuAdminButton = findViewById(R.id.menuAdminButton)
        authSection = findViewById(R.id.authSection)
        productsSection = findViewById(R.id.productsSection)
        productDetailSection = findViewById(R.id.productDetailSection)
        userProfileSection = findViewById(R.id.userProfileSection)
        adminSection = findViewById(R.id.adminSection)

        authModeContainer = findViewById(R.id.authModeContainer)
        authModeLoginButton = findViewById(R.id.authModeLoginButton)
        authModeRegisterButton = findViewById(R.id.authModeRegisterButton)
        authGuestContainer = findViewById(R.id.authGuestContainer)
        authAuthenticatedContainer = findViewById(R.id.authAuthenticatedContainer)
        authLoginFieldsContainer = findViewById(R.id.authLoginFieldsContainer)
        authRegisterFieldsContainer = findViewById(R.id.authRegisterFieldsContainer)

        authLoginInput = findViewById(R.id.authLoginInput)
        authLoginPasswordInput = findViewById(R.id.authLoginPasswordInput)
        authRegisterUsernameInput = findViewById(R.id.authRegisterUsernameInput)
        authRegisterEmailInput = findViewById(R.id.authRegisterEmailInput)
        authRegisterPasswordInput = findViewById(R.id.authRegisterPasswordInput)
        authRegisterPasswordConfirmationInput = findViewById(R.id.authRegisterPasswordConfirmationInput)

        authLoginButton = findViewById(R.id.authLoginButton)
        authRegisterButton = findViewById(R.id.authRegisterButton)
        authGoogleOauthButton = findViewById(R.id.authGoogleOauthButton)
        authLogoutButton = findViewById(R.id.authLogoutButton)
        authRefreshCsrfButton = findViewById(R.id.authRefreshCsrfButton)

        authLoadingBar = findViewById(R.id.authLoadingBar)
        authErrorText = findViewById(R.id.authErrorText)
        authSessionText = findViewById(R.id.authSessionText)

        loadAllProductsButton = findViewById(R.id.loadAllProductsButton)
        openProductCreateButton = findViewById(R.id.openProductCreateButton)
        openMyProductsManageButton = findViewById(R.id.openMyProductsManageButton)
        productsLoadingBar = findViewById(R.id.productsLoadingBar)
        productsErrorText = findViewById(R.id.productsErrorText)
        productsList = findViewById(R.id.productsList)
        productsCreateSection = findViewById(R.id.productsCreateSection)
        productsManageSection = findViewById(R.id.productsManageSection)
        productsCreateBackButton = findViewById(R.id.productsCreateBackButton)
        productsManageBackButton = findViewById(R.id.productsManageBackButton)
        productsCreateTitleInput = findViewById(R.id.productsCreateTitleInput)
        productsCreateDescriptionInput = findViewById(R.id.productsCreateDescriptionInput)
        productsCreateDescriptionShortInput = findViewById(R.id.productsCreateDescriptionShortInput)
        productsCreateTagNameInput = findViewById(R.id.productsCreateTagNameInput)
        productsCreateTagPriceInput = findViewById(R.id.productsCreateTagPriceInput)
        productsCreateButton = findViewById(R.id.productsCreateButton)
        productsCreateLoadingBar = findViewById(R.id.productsCreateLoadingBar)
        productsCreateErrorText = findViewById(R.id.productsCreateErrorText)
        productsManageTitleInput = findViewById(R.id.productsManageTitleInput)
        productsManageDescriptionInput = findViewById(R.id.productsManageDescriptionInput)
        productsManageDescriptionShortInput = findViewById(R.id.productsManageDescriptionShortInput)
        productsManageSaveButton = findViewById(R.id.productsManageSaveButton)
        productsManagePreviewButton = findViewById(R.id.productsManagePreviewButton)
        productsManageSaveLoadingBar = findViewById(R.id.productsManageSaveLoadingBar)
        productsManageSaveErrorText = findViewById(R.id.productsManageSaveErrorText)
        productsManageGalleryImagesList = findViewById(R.id.productsManageGalleryImagesList)
        productsManageCardImagesList = findViewById(R.id.productsManageCardImagesList)
        productsManageGalleryEmptyText = findViewById(R.id.productsManageGalleryEmptyText)
        productsManageCardEmptyText = findViewById(R.id.productsManageCardEmptyText)
        productsCreatedProductIdText = findViewById(R.id.productsCreatedProductIdText)
        productsUploadGalleryButton = findViewById(R.id.productsUploadGalleryButton)
        productsUploadCardButton = findViewById(R.id.productsUploadCardButton)
        productsUploadLoadingBar = findViewById(R.id.productsUploadLoadingBar)
        productsUploadErrorText = findViewById(R.id.productsUploadErrorText)
        productDetailBackButton = findViewById(R.id.productDetailBackButton)
        productDetailTitle = findViewById(R.id.productDetailTitle)
        productDetailBody = findViewById(R.id.productDetailBody)
        productDetailLoadingBar = findViewById(R.id.productDetailLoadingBar)
        productDetailErrorText = findViewById(R.id.productDetailErrorText)

        userProfileLookupUserIdInput = findViewById(R.id.userProfileLookupUserIdInput)
        userProfileLoadByIdButton = findViewById(R.id.userProfileLoadByIdButton)
        userProfileLoadMineButton = findViewById(R.id.userProfileLoadMineButton)
        userProfileLoadingBar = findViewById(R.id.userProfileLoadingBar)
        userProfileErrorText = findViewById(R.id.userProfileErrorText)
        userProfileSummaryText = findViewById(R.id.userProfileSummaryText)
        userProfileNameInput = findViewById(R.id.userProfileNameInput)
        userProfileOwnerInput = findViewById(R.id.userProfileOwnerInput)
        userProfileContactInput = findViewById(R.id.userProfileContactInput)
        userProfileAddressInput = findViewById(R.id.userProfileAddressInput)
        userProfileBusinessRegistrationInput = findViewById(R.id.userProfileBusinessRegistrationInput)
        userProfileTaxIdInput = findViewById(R.id.userProfileTaxIdInput)
        userProfileVatNumberInput = findViewById(R.id.userProfileVatNumberInput)
        userProfileLegalAddressInput = findViewById(R.id.userProfileLegalAddressInput)
        userProfileSaveButton = findViewById(R.id.userProfileSaveButton)
        userProfileUpdateButton = findViewById(R.id.userProfileUpdateButton)
        userProfileDeleteButton = findViewById(R.id.userProfileDeleteButton)

        adminCurrentRoleText = findViewById(R.id.adminCurrentRoleText)
        adminAccessHintText = findViewById(R.id.adminAccessHintText)
        adminLoadUsersButton = findViewById(R.id.adminLoadUsersButton)
        adminLoadingBar = findViewById(R.id.adminLoadingBar)
        adminErrorText = findViewById(R.id.adminErrorText)
        adminEmptyText = findViewById(R.id.adminEmptyText)
        adminUsersList = findViewById(R.id.adminUsersList)
    }

    private fun setupLists() {
        productsList.layoutManager = LinearLayoutManager(this)
        productsList.adapter = productsAdapter
        productsManageGalleryImagesList.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false,
        )
        productsManageGalleryImagesList.adapter = manageGalleryImagesAdapter
        productsManageCardImagesList.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false,
        )
        productsManageCardImagesList.adapter = manageCardImagesAdapter

        adminUsersList.layoutManager = LinearLayoutManager(this)
        adminUsersList.adapter = adminUsersAdapter
    }

    private fun bindActions() {
        menuAuthButton.setOnClickListener { mainMenuViewModel.openAuth() }
        menuProductsButton.setOnClickListener {
            mainMenuViewModel.openProducts()
            productListMode = ProductListMode.BROWSE_ALL
            reloadProductListForCurrentMode()
        }
        menuUserProfileButton.setOnClickListener { mainMenuViewModel.openUserProfile() }
        menuAdminButton.setOnClickListener { mainMenuViewModel.openAdmin() }

        authModeLoginButton.setOnClickListener { authViewModel.switchToLoginMode() }
        authModeRegisterButton.setOnClickListener { authViewModel.switchToRegisterMode() }
        authGoogleOauthButton.setOnClickListener { authViewModel.startGoogleOAuth() }

        authLoginButton.setOnClickListener {
            val loginValue = authLoginInput.text.toString()
            val passwordValue = authLoginPasswordInput.text.toString()
            authViewModel.onLoginInputChanged(loginValue)
            authViewModel.onLoginPasswordInputChanged(passwordValue)
            authViewModel.login()
        }

        authRegisterButton.setOnClickListener {
            val usernameValue = authRegisterUsernameInput.text.toString()
            val emailValue = authRegisterEmailInput.text.toString()
            val passwordValue = authRegisterPasswordInput.text.toString()
            val passwordConfirmationValue = authRegisterPasswordConfirmationInput.text.toString()

            authViewModel.onRegisterUsernameChanged(usernameValue)
            authViewModel.onRegisterEmailChanged(emailValue)
            authViewModel.onRegisterPasswordChanged(passwordValue)
            authViewModel.onRegisterPasswordConfirmationChanged(passwordConfirmationValue)
            authViewModel.register()
        }

        authRefreshCsrfButton.setOnClickListener {
            authViewModel.refreshCsrfToken()
        }

        authLogoutButton.setOnClickListener {
            authViewModel.logout()
        }

        loadAllProductsButton.setOnClickListener {
            productListMode = ProductListMode.BROWSE_ALL
            reloadProductListForCurrentMode()
        }

        openProductCreateButton.setOnClickListener {
            mainMenuViewModel.openProductCreate()
        }

        openMyProductsManageButton.setOnClickListener {
            val sellerId = SessionStore.snapshot()?.userId
            if (sellerId.isNullOrBlank()) {
                showNotice("Login required")
                return@setOnClickListener
            }

            productListMode = ProductListMode.MANAGE_OWNED
            viewerProductsViewModel.loadProductsBySeller(sellerId)
        }

        productsCreateButton.setOnClickListener {
            ownerProductsViewModel.createProduct(
                titleInput = productsCreateTitleInput.text.toString(),
                descriptionInput = productsCreateDescriptionInput.text.toString(),
                descriptionShortInput = productsCreateDescriptionShortInput.text.toString(),
                tagNameInput = productsCreateTagNameInput.text.toString(),
                tagPriceInput = productsCreateTagPriceInput.text.toString(),
            )
        }

        productsCreateTitleInput.doAfterTextChanged {
            ownerProductsViewModel.onCreateTitleChanged(it?.toString().orEmpty())
        }
        productsCreateDescriptionInput.doAfterTextChanged {
            ownerProductsViewModel.onCreateDescriptionChanged(it?.toString().orEmpty())
        }
        productsCreateDescriptionShortInput.doAfterTextChanged {
            ownerProductsViewModel.onCreateDescriptionShortChanged(it?.toString().orEmpty())
        }
        productsCreateTagNameInput.doAfterTextChanged {
            ownerProductsViewModel.onCreateTagNameChanged(it?.toString().orEmpty())
        }
        productsCreateTagPriceInput.doAfterTextChanged {
            ownerProductsViewModel.onCreateTagPriceChanged(it?.toString().orEmpty())
        }

        productsCreateBackButton.setOnClickListener {
            mainMenuViewModel.openProducts()
            viewerProductsViewModel.loadAllProducts()
        }

        productsManageTitleInput.doAfterTextChanged {
            ownerProductsViewModel.onManageTitleChanged(it?.toString().orEmpty())
        }
        productsManageDescriptionInput.doAfterTextChanged {
            ownerProductsViewModel.onManageDescriptionChanged(it?.toString().orEmpty())
        }
        productsManageDescriptionShortInput.doAfterTextChanged {
            ownerProductsViewModel.onManageDescriptionShortChanged(it?.toString().orEmpty())
        }

        productsManageSaveButton.setOnClickListener {
            ownerProductsViewModel.saveManagedProductDetails()
        }

        productsManagePreviewButton.setOnClickListener {
            val productId = ownerProductsViewModel.uiState.value.lastCreatedProductId
            if (productId.isNullOrBlank()) {
                showNotice("Create or load a product first")
                return@setOnClickListener
            }
            productDetailOrigin = ProductDetailOrigin.MANAGE
            viewerProductsViewModel.openProductDetail(productId)
            mainMenuViewModel.openProductDetail()
        }

        productsManageBackButton.setOnClickListener {
            mainMenuViewModel.openProducts()
            reloadProductListForCurrentMode()
        }

        productsUploadGalleryButton.setOnClickListener {
            galleryImagesPickerLauncher.launch("image/*")
        }

        productsUploadCardButton.setOnClickListener {
            cardImagePickerLauncher.launch("image/*")
        }

        productDetailBackButton.setOnClickListener {
            viewerProductsViewModel.clearProductDetail()
            if (productDetailOrigin == ProductDetailOrigin.MANAGE) {
                mainMenuViewModel.openProductManage()
            } else {
                mainMenuViewModel.openProducts()
            }
        }

        userProfileLoadByIdButton.setOnClickListener {
            userProfileViewModel.onLookupUserIdChanged(userProfileLookupUserIdInput.text.toString())
            userProfileViewModel.loadByLookupUserId()
        }

        userProfileLoadMineButton.setOnClickListener {
            userProfileViewModel.loadMine()
        }

        userProfileSaveButton.setOnClickListener {
            syncUserProfileFormInputs()
            userProfileViewModel.saveMine()
        }

        userProfileUpdateButton.setOnClickListener {
            syncUserProfileFormInputs()
            userProfileViewModel.updateMine()
        }

        userProfileDeleteButton.setOnClickListener {
            userProfileViewModel.deleteMine()
        }

        adminLoadUsersButton.setOnClickListener {
            adminViewModel.loadUsers()
        }
    }

    private fun collectMainMenuState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mainMenuViewModel.destination.collect { destination ->
                    renderDestination(destination)
                }
            }
        }
    }

    private fun collectAuthUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.uiState.collect { state ->
                    authLoginInput.setTextIfChanged(state.loginInput)
                    authLoginPasswordInput.setTextIfChanged(state.loginPasswordInput)
                    authRegisterUsernameInput.setTextIfChanged(state.registerUsernameInput)
                    authRegisterEmailInput.setTextIfChanged(state.registerEmailInput)
                    authRegisterPasswordInput.setTextIfChanged(state.registerPasswordInput)
                    authRegisterPasswordConfirmationInput
                        .setTextIfChanged(state.registerPasswordConfirmationInput)

                    authLoadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

                    authErrorText.text = state.errorMessage.orEmpty()
                    authErrorText.visibility = if (state.errorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                    val isAuthenticated = state.session != null
                    authGuestContainer.visibility = if (isAuthenticated) View.GONE else View.VISIBLE
                    authAuthenticatedContainer.visibility = if (isAuthenticated) View.VISIBLE else View.GONE
                    authModeContainer.visibility = if (isAuthenticated) View.GONE else View.VISIBLE

                    authSessionText.text = state.session?.toSummary()
                        ?: getString(R.string.auth_session_none)

                    val isLoginMode = state.mode == AuthMode.LOGIN
                    authLoginFieldsContainer.visibility = if (isLoginMode) View.VISIBLE else View.GONE
                    authRegisterFieldsContainer.visibility = if (isLoginMode) View.GONE else View.VISIBLE
                    authLoginButton.visibility = if (isLoginMode) View.VISIBLE else View.GONE
                    authRegisterButton.visibility = if (isLoginMode) View.GONE else View.VISIBLE
                    authModeLoginButton.isEnabled = !isLoginMode
                    authModeRegisterButton.isEnabled = isLoginMode

                    val canAccessAdmin = RbacPolicy.canAccessAdmin(state.session?.role)
                    mainMenuViewModel.setAdminAccess(canAccessAdmin)
                    menuAdminButton.visibility = if (canAccessAdmin) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun collectAuthEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.events.collect { event ->
                    when (event) {
                        AuthUiEvent.OpenGoogleOAuth -> {
                            openGoogleOAuthScreen()
                        }

                        is AuthUiEvent.ShowMessage -> {
                            showNotice(event.message)
                        }
                    }
                }
            }
        }
    }

    private fun collectViewerProductsUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewerProductsViewModel.uiState.collect { state ->
                    productsLoadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

                    productsErrorText.text = state.errorMessage.orEmpty()
                    productsErrorText.visibility = if (state.errorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                    loadAllProductsButton.isEnabled = !state.isLoading
                    productsAdapter.submitList(state.products)

                    productDetailLoadingBar.visibility = if (state.isDetailLoading) View.VISIBLE else View.GONE
                    productDetailErrorText.text = state.detailErrorMessage.orEmpty()
                    productDetailErrorText.visibility = if (state.detailErrorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                    productDetailTitle.text = state.detail?.title
                        ?: getString(R.string.product_detail_title_placeholder)
                    productDetailBody.text = state.detail?.body
                        ?: getString(R.string.product_detail_body_placeholder)
                }
            }
        }
    }

    private fun collectOwnerProductsUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                ownerProductsViewModel.uiState.collect { state ->
                    productsCreateTitleInput.setTextIfChanged(state.createTitleInput)
                    productsCreateDescriptionInput.setTextIfChanged(state.createDescriptionInput)
                    productsCreateDescriptionShortInput.setTextIfChanged(state.createDescriptionShortInput)
                    productsCreateTagNameInput.setTextIfChanged(state.createTagNameInput)
                    productsCreateTagPriceInput.setTextIfChanged(state.createTagPriceInput)
                    productsManageTitleInput.setTextIfChanged(state.manageTitleInput)
                    productsManageDescriptionInput.setTextIfChanged(state.manageDescriptionInput)
                    productsManageDescriptionShortInput.setTextIfChanged(state.manageDescriptionShortInput)
                    manageGalleryImagesAdapter.setShowSetAsCardAction(
                        value = state.manageCardImages.isEmpty(),
                    )
                    manageGalleryImagesAdapter.submitList(state.manageGalleryImages)
                    manageCardImagesAdapter.submitList(state.manageCardImages)
                    productsManageGalleryEmptyText.visibility = if (state.manageGalleryImages.isEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                    productsManageCardEmptyText.visibility = if (state.manageCardImages.isEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

                    openProductCreateButton.visibility = if (state.canCreateProduct) View.VISIBLE else View.GONE
                    openProductCreateButton.isEnabled = state.canCreateProduct && !state.isCreateLoading
                    openMyProductsManageButton.visibility = if (state.canCreateProduct) View.VISIBLE else View.GONE
                    openMyProductsManageButton.isEnabled = state.canCreateProduct && !state.isCreateLoading

                    productsCreateLoadingBar.visibility = if (state.isCreateLoading) View.VISIBLE else View.GONE
                    productsCreateErrorText.text = state.createErrorMessage.orEmpty()
                    productsCreateErrorText.visibility = if (state.createErrorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                    productsCreateButton.isEnabled = state.canCreateProduct && !state.isCreateLoading
                    productsManageSaveLoadingBar.visibility = if (state.isManageSaveLoading) View.VISIBLE else View.GONE
                    productsManageSaveErrorText.text = state.manageErrorMessage.orEmpty()
                    productsManageSaveErrorText.visibility = if (state.manageErrorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                    val createdProductId = state.lastCreatedProductId
                    productsCreatedProductIdText.text = createdProductId?.let {
                        getString(R.string.products_created_product_format, it)
                    } ?: getString(R.string.products_created_product_none)

                    val isUploadLoading = state.isGalleryUploadLoading || state.isCardUploadLoading
                    val isBusyManaging = state.isManageSaveLoading || isUploadLoading
                    productsUploadLoadingBar.visibility = if (isUploadLoading) View.VISIBLE else View.GONE
                    productsUploadErrorText.text = state.uploadErrorMessage.orEmpty()
                    productsUploadErrorText.visibility = if (state.uploadErrorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                    val canManage = state.canCreateProduct && !createdProductId.isNullOrBlank() && !isBusyManaging
                    productsManageSaveButton.isEnabled = canManage
                    productsManagePreviewButton.isEnabled = canManage
                    val canUpload = state.canCreateProduct && !createdProductId.isNullOrBlank() && !isUploadLoading
                    productsUploadGalleryButton.isEnabled = canUpload
                    productsUploadCardButton.isEnabled = canUpload
                }
            }
        }
    }

    private fun collectOwnerProductsEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                ownerProductsViewModel.events.collect { event ->
                    when (event) {
                        is OwnerProductsUiEvent.OpenProductManage -> {
                            ownerProductsViewModel.loadManagedProduct(event.productId)
                            mainMenuViewModel.openProductManage()
                        }

                        is OwnerProductsUiEvent.ShowMessage -> {
                            showNotice(event.message)
                        }
                    }
                }
            }
        }
    }

    private fun collectUserProfileUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                userProfileViewModel.uiState.collect { state ->
                    userProfileLookupUserIdInput.setTextIfChanged(state.lookupUserIdInput)
                    userProfileNameInput.setTextIfChanged(state.nameInput)
                    userProfileOwnerInput.setTextIfChanged(state.ownerInput)
                    userProfileContactInput.setTextIfChanged(state.contactInput)
                    userProfileAddressInput.setTextIfChanged(state.addressInput)
                    userProfileBusinessRegistrationInput
                        .setTextIfChanged(state.businessRegistrationNumberInput)
                    userProfileTaxIdInput.setTextIfChanged(state.taxIdInput)
                    userProfileVatNumberInput.setTextIfChanged(state.vatNumberInput)
                    userProfileLegalAddressInput.setTextIfChanged(state.legalAddressInput)

                    userProfileLoadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

                    userProfileErrorText.text = state.errorMessage.orEmpty()
                    userProfileErrorText.visibility = if (state.errorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                    userProfileSummaryText.text = state.loadedProfile?.summary()
                        ?: getString(R.string.user_profile_summary_empty)

                    val canMutateMine = state.hasSession && !state.isLoading
                    userProfileLoadByIdButton.isEnabled = !state.isLoading
                    userProfileLoadMineButton.isEnabled = canMutateMine
                    userProfileSaveButton.isEnabled = canMutateMine
                    userProfileUpdateButton.isEnabled = canMutateMine
                    userProfileDeleteButton.isEnabled = canMutateMine
                }
            }
        }
    }

    private fun collectUserProfileEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                userProfileViewModel.events.collect { event ->
                    when (event) {
                        is UserProfileUiEvent.ShowMessage -> showNotice(event.message)
                    }
                }
            }
        }
    }

    private fun collectAdminUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                adminViewModel.uiState.collect { state ->
                    adminCurrentRoleText.text = getString(
                        R.string.admin_current_role_format,
                        state.currentRole.wireValue,
                    )
                    adminAccessHintText.visibility = if (state.hasAdminAccess) View.GONE else View.VISIBLE

                    adminLoadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

                    adminErrorText.text = state.errorMessage.orEmpty()
                    adminErrorText.visibility = if (state.errorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                    val isBusy = state.isLoading || state.promotingUserId != null
                    adminLoadUsersButton.isEnabled = state.hasAdminAccess && !isBusy

                    adminEmptyText.visibility = if (
                        !state.isLoading &&
                        state.users.isEmpty() &&
                        state.errorMessage.isNullOrBlank() &&
                        state.hasAdminAccess
                    ) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

                    adminUsersAdapter.submitList(
                        state.users.map { user ->
                            user.toListItem(isPromoting = state.promotingUserId == user.id)
                        },
                    )
                }
            }
        }
    }

    private fun collectAdminEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                adminViewModel.events.collect { event ->
                    when (event) {
                        is AdminUiEvent.ShowMessage -> showNotice(event.message)
                    }
                }
            }
        }
    }

    private fun renderDestination(destination: MainDestination) {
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
                productDetailBackButton.text = if (productDetailOrigin == ProductDetailOrigin.MANAGE) {
                    getString(R.string.product_detail_back_to_manage_button)
                } else {
                    getString(R.string.product_detail_back_button)
                }
                userProfileSection.visibility = View.GONE
                adminSection.visibility = View.GONE
                menuAuthButton.isEnabled = true
                menuProductsButton.isEnabled = true
                menuUserProfileButton.isEnabled = true
                menuAdminButton.isEnabled = true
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

    private fun openGoogleOAuthScreen() {
        val intent = Intent(this, GoogleOAuthActivity::class.java)
        googleOauthLauncher.launch(intent)
    }

    private fun showNotice(message: String) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.notice_title))
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun EditText.setTextIfChanged(newValue: String) {
        if (text.toString() != newValue) {
            setText(newValue)
            setSelection(newValue.length)
        }
    }

    private fun readImageFromUri(uri: Uri): ProductUploadImage? {
        val bytes = runCatching {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.readBytes()
            }
        }.getOrNull() ?: return null

        val mimeType = contentResolver.getType(uri).orEmpty().ifBlank { "application/octet-stream" }
        val fileName = queryDisplayName(uri).ifBlank { "upload_${System.currentTimeMillis()}" }

        return ProductUploadImage(
            fileName = fileName,
            mimeType = mimeType,
            bytes = bytes,
        )
    }

    private fun queryDisplayName(uri: Uri): String {
        val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
        return runCatching {
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex == -1 || !cursor.moveToFirst()) {
                    ""
                } else {
                    cursor.getString(nameIndex).orEmpty()
                }
            }.orEmpty()
        }.getOrDefault("")
    }

    private fun reloadProductListForCurrentMode() {
        when (productListMode) {
            ProductListMode.BROWSE_ALL -> {
                viewerProductsViewModel.loadAllProducts()
            }

            ProductListMode.MANAGE_OWNED -> {
                val sellerId = SessionStore.snapshot()?.userId
                if (sellerId.isNullOrBlank()) {
                    productListMode = ProductListMode.BROWSE_ALL
                    viewerProductsViewModel.loadAllProducts()
                } else {
                    viewerProductsViewModel.loadProductsBySeller(sellerId)
                }
            }
        }
    }

    private fun syncUserProfileFormInputs() {
        val nameValue = userProfileNameInput.text.toString()
        val ownerValue = userProfileOwnerInput.text.toString()
        val contactValue = userProfileContactInput.text.toString()
        val addressValue = userProfileAddressInput.text.toString()
        val businessRegistrationValue = userProfileBusinessRegistrationInput.text.toString()
        val taxIdValue = userProfileTaxIdInput.text.toString()
        val vatNumberValue = userProfileVatNumberInput.text.toString()
        val legalAddressValue = userProfileLegalAddressInput.text.toString()

        userProfileViewModel.onNameChanged(nameValue)
        userProfileViewModel.onOwnerChanged(ownerValue)
        userProfileViewModel.onContactChanged(contactValue)
        userProfileViewModel.onAddressChanged(addressValue)
        userProfileViewModel.onBusinessRegistrationNumberChanged(
            businessRegistrationValue,
        )
        userProfileViewModel.onTaxIdChanged(taxIdValue)
        userProfileViewModel.onVatNumberChanged(vatNumberValue)
        userProfileViewModel.onLegalAddressChanged(legalAddressValue)
    }
}
