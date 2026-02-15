package com.farmeris.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.farmeris.mobile.admin.ui.AdminSectionUi
import com.farmeris.mobile.admin.ui.AdminUiAction
import com.farmeris.mobile.admin.ui.AdminUsersAdapter
import com.farmeris.mobile.admin.ui.AdminViewModel
import com.farmeris.mobile.auth.oauth.GoogleOAuthActivity
import com.farmeris.mobile.auth.ui.AuthSectionUi
import com.farmeris.mobile.auth.ui.AuthViewModel
import com.farmeris.mobile.core.session.SessionStore
import com.farmeris.mobile.navigation.MainMenuViewModel
import com.farmeris.mobile.navigation.MainNavigationUi
import com.farmeris.mobile.orchestration.MainActionBinder
import com.farmeris.mobile.orchestration.MainStateCollector
import com.farmeris.mobile.products.navigation.ProductFlowCoordinator
import com.farmeris.mobile.products.navigation.ProductFlowMenuPort
import com.farmeris.mobile.products.navigation.ProductFlowOwnerPort
import com.farmeris.mobile.products.navigation.ProductFlowViewerPort
import com.farmeris.mobile.products.owner.ui.OwnerProductImagesAdapter
import com.farmeris.mobile.products.owner.ui.OwnerProductsUiAction
import com.farmeris.mobile.products.owner.ui.OwnerProductsViewModel
import com.farmeris.mobile.products.ui.ProductsSectionUi
import com.farmeris.mobile.products.upload.ProductImageUriReader
import com.farmeris.mobile.products.viewer.ui.ViewerProductsAdapter
import com.farmeris.mobile.products.viewer.ui.ViewerProductsUiAction
import com.farmeris.mobile.products.viewer.ui.ViewerProductsViewModel
import com.farmeris.mobile.userprofile.ui.UserProfileSectionUi
import com.farmeris.mobile.userprofile.ui.UserProfileViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewerProductsViewModel: ViewerProductsViewModel by viewModels()
    private val ownerProductsViewModel: OwnerProductsViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val userProfileViewModel: UserProfileViewModel by viewModels()
    private val adminViewModel: AdminViewModel by viewModels()
    private val mainMenuViewModel: MainMenuViewModel by viewModels()

    private lateinit var navigationUi: MainNavigationUi

    private lateinit var authUi: AuthSectionUi

    private lateinit var productsUi: ProductsSectionUi

    private lateinit var userProfileUi: UserProfileSectionUi

    private lateinit var adminUi: AdminSectionUi
    private val productFlowViewerPort: ProductFlowViewerPort = object : ProductFlowViewerPort {
        override fun loadAllProducts() {
            viewerProductsViewModel.onAction(ViewerProductsUiAction.LoadAllProducts)
        }

        override fun loadProductsBySeller(sellerId: String) {
            viewerProductsViewModel.onAction(ViewerProductsUiAction.LoadProductsBySeller(sellerId))
        }

        override fun openProductDetail(productId: String) {
            viewerProductsViewModel.onAction(ViewerProductsUiAction.OpenProductDetail(productId))
        }

        override fun clearProductDetail() {
            viewerProductsViewModel.onAction(ViewerProductsUiAction.ClearProductDetail)
        }
    }
    private val productFlowOwnerPort: ProductFlowOwnerPort = object : ProductFlowOwnerPort {
        override fun loadManagedProduct(productId: String) {
            ownerProductsViewModel.onAction(OwnerProductsUiAction.LoadManagedProduct(productId))
        }

        override fun lastManagedProductId(): String? = ownerProductsViewModel.uiState.value.lastCreatedProductId
    }
    private val productFlowMenuPort: ProductFlowMenuPort = object : ProductFlowMenuPort {
        override fun openProducts() {
            mainMenuViewModel.openProducts()
        }

        override fun openProductManage() {
            mainMenuViewModel.openProductManage()
        }

        override fun openProductDetail() {
            mainMenuViewModel.openProductDetail()
        }
    }
    private val productImageUriReader: ProductImageUriReader by lazy {
        ProductImageUriReader(contentResolver)
    }
    private val productFlowCoordinator: ProductFlowCoordinator by lazy {
        ProductFlowCoordinator(
            viewerPort = productFlowViewerPort,
            ownerPort = productFlowOwnerPort,
            menuPort = productFlowMenuPort,
            currentUserIdProvider = { SessionStore.snapshot()?.userId },
            showNotice = ::showNotice,
        )
    }
    private val mainStateCollector: MainStateCollector by lazy {
        MainStateCollector(
            activity = this,
            mainMenuViewModel = mainMenuViewModel,
            navigationUi = navigationUi,
            authViewModel = authViewModel,
            authUi = authUi,
            viewerProductsViewModel = viewerProductsViewModel,
            ownerProductsViewModel = ownerProductsViewModel,
            productsUi = productsUi,
            productFlowCoordinator = productFlowCoordinator,
            userProfileViewModel = userProfileViewModel,
            userProfileUi = userProfileUi,
            adminViewModel = adminViewModel,
            adminUi = adminUi,
            adminUsersAdapter = adminUsersAdapter,
            onOpenGoogleOAuth = ::openGoogleOAuthScreen,
            showNotice = ::showNotice,
        )
    }
    private val mainActionBinder: MainActionBinder by lazy {
        MainActionBinder(
            activity = this,
            navigationUi = navigationUi,
            mainMenuViewModel = mainMenuViewModel,
            authUi = authUi,
            authViewModel = authViewModel,
            productsUi = productsUi,
            productFlowCoordinator = productFlowCoordinator,
            ownerProductsViewModel = ownerProductsViewModel,
            userProfileUi = userProfileUi,
            userProfileViewModel = userProfileViewModel,
            adminUi = adminUi,
            adminViewModel = adminViewModel,
            onUploadGallery = { galleryImagesPickerLauncher.launch("image/*") },
            onUploadCard = { cardImagePickerLauncher.launch("image/*") },
        )
    }
    private val manageGalleryImagesAdapter = OwnerProductImagesAdapter(
        onDeleteClicked = { image ->
            ownerProductsViewModel.onAction(OwnerProductsUiAction.DeleteGalleryImage(image.id))
        },
        onSetAsCardClicked = { image ->
            ownerProductsViewModel.onAction(OwnerProductsUiAction.SetCardImageFromGallery(image.id))
        },
    )
    private val manageCardImagesAdapter = OwnerProductImagesAdapter(
        onDeleteClicked = {
            ownerProductsViewModel.onAction(OwnerProductsUiAction.DeleteCardImage)
        },
    )

    private val productsAdapter = ViewerProductsAdapter { product ->
        productFlowCoordinator.onProductSelected(product.id)
    }

    private val adminUsersAdapter = AdminUsersAdapter { item ->
        adminViewModel.onAction(AdminUiAction.PromoteBuyerToSeller(item.id))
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
            productImageUriReader.read(uri)
        }
        if (images.isNotEmpty()) {
            ownerProductsViewModel.onAction(OwnerProductsUiAction.UploadGalleryImagesForLastCreated(images))
        }
    }

    private val cardImagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        val image = uri?.let { productImageUriReader.read(it) } ?: return@registerForActivityResult
        ownerProductsViewModel.onAction(OwnerProductsUiAction.UploadCardImageForLastCreated(image))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupViews()
        setupLists()
        mainActionBinder.bindAll()
        mainStateCollector.start()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val destination = mainMenuViewModel.destination.value
                if (productFlowCoordinator.handleBackPressed(destination)) {
                    return
                }
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
                isEnabled = true
            }
        })
    }

    private fun setupViews() {
        navigationUi = MainNavigationUi(this)
        authUi = AuthSectionUi(this)
        productsUi = ProductsSectionUi(this)
        userProfileUi = UserProfileSectionUi(this)
        adminUi = AdminSectionUi(this)
    }

    private fun setupLists() {
        productsUi.setupLists(
            productsAdapter = productsAdapter,
            manageGalleryImagesAdapter = manageGalleryImagesAdapter,
            manageCardImagesAdapter = manageCardImagesAdapter,
        )

        adminUi.setupList()
        adminUi.bindListAdapter(adminUsersAdapter)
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

}
