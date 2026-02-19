package com.farmeris.mobile

import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.farmeris.mobile.admin.ui.AdminUiAction
import com.farmeris.mobile.admin.ui.AdminUiEffect
import com.farmeris.mobile.admin.ui.AdminViewModel
import com.farmeris.mobile.auth.ui.AuthUiAction
import com.farmeris.mobile.auth.ui.AuthUiEffect
import com.farmeris.mobile.auth.ui.AuthViewModel
import com.farmeris.mobile.core.rbac.RbacPolicy
import com.farmeris.mobile.maps.ui.MapsUiAction
import com.farmeris.mobile.maps.ui.MapsViewModel
import com.farmeris.mobile.navigation.MainDestination
import com.farmeris.mobile.navigation.MainMenuViewModel
import com.farmeris.mobile.products.navigation.ProductFlowCoordinator
import com.farmeris.mobile.products.navigation.ProductFlowMenuPort
import com.farmeris.mobile.products.navigation.ProductFlowOwnerPort
import com.farmeris.mobile.products.navigation.ProductFlowViewerPort
import com.farmeris.mobile.products.owner.ui.OwnerProductsUiEffect
import com.farmeris.mobile.products.owner.ui.OwnerProductsUiAction
import com.farmeris.mobile.products.owner.ui.OwnerProductsViewModel
import com.farmeris.mobile.products.upload.ProductImageUriReader
import com.farmeris.mobile.products.viewer.ui.ViewerProductsUiAction
import com.farmeris.mobile.products.viewer.ui.ViewerProductsViewModel
import com.farmeris.mobile.ui.MainScreen
import com.farmeris.mobile.userprofile.ui.UserProfileUiEffect
import com.farmeris.mobile.userprofile.ui.UserProfileViewModel
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import dagger.hilt.android.AndroidEntryPoint
import java.util.UUID

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewerProductsViewModel: ViewerProductsViewModel by viewModels()
    private val ownerProductsViewModel: OwnerProductsViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val userProfileViewModel: UserProfileViewModel by viewModels()
    private val adminViewModel: AdminViewModel by viewModels()
    private val mapsViewModel: MapsViewModel by viewModels()
    private val mainMenuViewModel: MainMenuViewModel by viewModels()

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

        override fun openUserProfileDetail() {
            mainMenuViewModel.openUserProfileDetail()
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
            currentUserIdProvider = { authViewModel.uiState.value.session?.userId },
            showNotice = ::showNotice,
        )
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
        setContent {
            val destination by mainMenuViewModel.destination.collectAsStateWithLifecycle()
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()
            val viewerState by viewerProductsViewModel.uiState.collectAsStateWithLifecycle()
            val ownerState by ownerProductsViewModel.uiState.collectAsStateWithLifecycle()
            val userProfileState by userProfileViewModel.uiState.collectAsStateWithLifecycle()
            val adminState by adminViewModel.uiState.collectAsStateWithLifecycle()
            val mapsState by mapsViewModel.uiState.collectAsStateWithLifecycle()

            val canAccessAdmin = RbacPolicy.canAccessAdmin(authState.session?.role)

            LaunchedEffect(canAccessAdmin) {
                mainMenuViewModel.setAdminAccess(canAccessAdmin)
            }

            LaunchedEffect(Unit) {
                authViewModel.effects.collect { effect ->
                    when (effect) {
                        AuthUiEffect.StartGoogleSignIn -> startGoogleSignIn()
                        is AuthUiEffect.ShowMessage -> showNotice(effect.message)
                    }
                }
            }

            LaunchedEffect(Unit) {
                ownerProductsViewModel.effects.collect { effect ->
                    when (effect) {
                        is OwnerProductsUiEffect.OpenProductManage -> {
                            productFlowCoordinator.onOwnerOpenProductManageFromProfile(effect.productId)
                        }
                        is OwnerProductsUiEffect.ShowMessage -> showNotice(effect.message)
                    }
                }
            }

            LaunchedEffect(Unit) {
                userProfileViewModel.effects.collect { effect ->
                    when (effect) {
                        is UserProfileUiEffect.ShowMessage -> showNotice(effect.message)
                    }
                }
            }

            LaunchedEffect(Unit) {
                adminViewModel.effects.collect { effect ->
                    when (effect) {
                        is AdminUiEffect.ShowMessage -> showNotice(effect.message)
                    }
                }
            }

            BackHandler {
                if (destination == MainDestination.USER_PROFILE_DETAIL) {
                    mainMenuViewModel.openUserProfile()
                } else {
                    if (!productFlowCoordinator.handleBackPressed(destination)) {
                        finish()
                    }
                }
            }

            MainScreen(
                destination = destination,
                canAccessAdmin = canAccessAdmin,
                authState = authState,
                viewerState = viewerState,
                ownerState = ownerState,
                userProfileState = userProfileState,
                adminState = adminState,
                mapsState = mapsState,
                productDetailBackLabel = productFlowCoordinator.resolveProductDetailBackLabel(
                    backToManageText = stringResource(R.string.product_detail_back_to_manage_button),
                    backToProfileText = stringResource(R.string.product_detail_back_to_profile_button),
                    backToProductsText = stringResource(R.string.product_detail_back_button),
                ),
                productManageBackLabel = productFlowCoordinator.resolveProductManageBackLabel(
                    backToProfileText = stringResource(R.string.products_manage_back_to_profile_button),
                    backToProductsText = stringResource(R.string.products_manage_back_button),
                ),
                onOpenAuth = { mainMenuViewModel.openAuth() },
                onOpenProducts = { productFlowCoordinator.onProductsMenuOpened() },
                onOpenMaps = {
                    mainMenuViewModel.openMaps()
                    mapsViewModel.onAction(MapsUiAction.LoadMapData)
                },
                onOpenUserProfile = { mainMenuViewModel.openUserProfile() },
                onOpenAdmin = { mainMenuViewModel.openAdmin() },
                onAuthAction = { action -> authViewModel.onAction(action) },
                onOpenProductCreate = { mainMenuViewModel.openProductCreate() },
                onOpenOwnedProductManage = { productId ->
                    productFlowCoordinator.onOwnerOpenProductManageFromProfile(productId)
                },
                onProductSelected = { productId ->
                    productFlowCoordinator.onProductSelected(productId)
                },
                onCreateBack = { mainMenuViewModel.openUserProfileDetail() },
                onManagePreview = {
                    productFlowCoordinator.onManagePreview(
                        productRequiredMessage = getString(R.string.products_manage_open_product_first),
                    )
                },
                onManageBack = { productFlowCoordinator.onManageBack() },
                onUploadGallery = { galleryImagesPickerLauncher.launch("image/*") },
                onUploadCard = { cardImagePickerLauncher.launch("image/*") },
                onDetailBack = { productFlowCoordinator.onDetailBack() },
                onOpenSellerProductDetail = { sellerId, productId ->
                    productFlowCoordinator.onOpenSellerProductDetail(sellerId, productId)
                },
                onOpenUserProfileDetail = { mainMenuViewModel.openUserProfileDetail() },
                onUserProfileDetailBack = { mainMenuViewModel.openUserProfile() },
                onOwnerAction = { action -> ownerProductsViewModel.onAction(action) },
                onUserProfileAction = { action -> userProfileViewModel.onAction(action) },
                onAdminAction = { action -> adminViewModel.onAction(action) },
                onMapsAction = { action -> mapsViewModel.onAction(action) },
            )
        }
    }

    private suspend fun startGoogleSignIn() {
        val result = requestGoogleIdToken()
        result.fold(
            onSuccess = { idToken ->
                authViewModel.onAction(AuthUiAction.SubmitGoogleIdToken(idToken))
            },
            onFailure = { error ->
                val reason = error.message ?: getString(R.string.auth_google_signin_failed)
                val fallbackHint = getString(R.string.auth_google_use_standard_login)
                showNotice("$reason\n$fallbackHint")
            },
        )
    }

    private suspend fun requestGoogleIdToken(): Result<String> {
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        if (webClientId.isBlank()) {
            return Result.failure(
                IllegalStateException(getString(R.string.auth_google_signin_client_id_missing)),
            )
        }

        val credentialManager = CredentialManager.create(this)
        val nonce = UUID.randomUUID().toString()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(
                GetSignInWithGoogleOption.Builder(webClientId)
                    .setNonce(nonce)
                    .build(),
            )
            .build()

        return runCatching {
            requestIdTokenWith(credentialManager, request)
        }.recoverCatching { error ->
            when (error) {
                is GetCredentialCancellationException -> {
                    throw IllegalStateException(getString(R.string.auth_oauth_cancelled), error)
                }
                is NoCredentialException -> {
                    throw IllegalStateException(
                        getString(R.string.auth_google_no_credentials_device_hint_after_fallback),
                        error,
                    )
                }
                is GetCredentialException -> {
                    val baseMessage = getString(R.string.auth_google_signin_unavailable)
                    val diagnostic = if (BuildConfig.DEBUG) {
                        val reason = error.message?.trim().orEmpty().ifBlank { error.javaClass.simpleName }
                        "$baseMessage\n$reason"
                    } else {
                        baseMessage
                    }
                    throw IllegalStateException(diagnostic, error)
                }
                is GoogleIdTokenParsingException -> {
                    val baseMessage = getString(R.string.auth_google_signin_failed)
                    val diagnostic = if (BuildConfig.DEBUG) {
                        val reason = error.message?.trim().orEmpty().ifBlank { error.javaClass.simpleName }
                        "$baseMessage\n$reason"
                    } else {
                        baseMessage
                    }
                    throw IllegalStateException(diagnostic, error)
                }
                else -> throw error
            }
        }
    }

    private suspend fun requestIdTokenWith(
        credentialManager: CredentialManager,
        request: GetCredentialRequest,
    ): String {
        val response = credentialManager.getCredential(
            context = this,
            request = request,
        )
        val credential = response.credential
        if (
            credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val idToken = googleCredential.idToken.trim()
            if (idToken.isBlank()) {
                throw IllegalStateException(getString(R.string.auth_google_signin_token_missing))
            }
            return idToken
        }
        throw IllegalStateException(getString(R.string.auth_google_signin_unavailable))
    }

    private fun showNotice(message: String) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.notice_title))
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

}
