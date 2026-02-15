package com.farmeris.mobile.orchestration

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.farmeris.mobile.R
import com.farmeris.mobile.admin.ui.AdminSectionUi
import com.farmeris.mobile.admin.ui.AdminUiEffect
import com.farmeris.mobile.admin.ui.AdminUsersAdapter
import com.farmeris.mobile.admin.ui.AdminViewModel
import com.farmeris.mobile.auth.ui.AuthSectionUi
import com.farmeris.mobile.auth.ui.AuthUiEffect
import com.farmeris.mobile.auth.ui.AuthViewModel
import com.farmeris.mobile.core.rbac.RbacPolicy
import com.farmeris.mobile.navigation.MainMenuViewModel
import com.farmeris.mobile.navigation.MainNavigationUi
import com.farmeris.mobile.products.navigation.ProductFlowCoordinator
import com.farmeris.mobile.products.owner.ui.OwnerProductsUiEffect
import com.farmeris.mobile.products.owner.ui.OwnerProductsViewModel
import com.farmeris.mobile.products.ui.ProductsSectionUi
import com.farmeris.mobile.products.viewer.ui.ViewerProductsViewModel
import com.farmeris.mobile.userprofile.ui.UserProfileSectionUi
import com.farmeris.mobile.userprofile.ui.UserProfileUiEffect
import com.farmeris.mobile.userprofile.ui.UserProfileViewModel
import kotlinx.coroutines.launch

class MainStateCollector(
    private val activity: AppCompatActivity,
    private val mainMenuViewModel: MainMenuViewModel,
    private val navigationUi: MainNavigationUi,
    private val authViewModel: AuthViewModel,
    private val authUi: AuthSectionUi,
    private val viewerProductsViewModel: ViewerProductsViewModel,
    private val ownerProductsViewModel: OwnerProductsViewModel,
    private val productsUi: ProductsSectionUi,
    private val productFlowCoordinator: ProductFlowCoordinator,
    private val userProfileViewModel: UserProfileViewModel,
    private val userProfileUi: UserProfileSectionUi,
    private val adminViewModel: AdminViewModel,
    private val adminUi: AdminSectionUi,
    private val adminUsersAdapter: AdminUsersAdapter,
    private val onOpenGoogleOAuth: () -> Unit,
    private val showNotice: (String) -> Unit,
) {
    fun start() {
        collectMainMenuState()
        collectAuthUiState()
        collectAuthEffects()
        collectViewerProductsUiState()
        collectOwnerProductsUiState()
        collectOwnerProductsEffects()
        collectUserProfileUiState()
        collectUserProfileEffects()
        collectAdminUiState()
        collectAdminEffects()
    }

    private fun collectMainMenuState() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                mainMenuViewModel.destination.collect { destination ->
                    navigationUi.renderDestination(
                        destination = destination,
                        onProductDetailVisible = {
                            productsUi.setProductDetailBackButtonText(
                                text = productFlowCoordinator.resolveProductDetailBackLabel(
                                    backToManageText = activity.getString(
                                        R.string.product_detail_back_to_manage_button,
                                    ),
                                    backToProductsText = activity.getString(
                                        R.string.product_detail_back_button,
                                    ),
                                ),
                            )
                        },
                    )
                }
            }
        }
    }

    private fun collectAuthUiState() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.uiState.collect { state ->
                    authUi.render(
                        state = state,
                        sessionNoneText = activity.getString(R.string.auth_session_none),
                    )

                    val canAccessAdmin = RbacPolicy.canAccessAdmin(state.session?.role)
                    mainMenuViewModel.setAdminAccess(canAccessAdmin)
                    navigationUi.setAdminButtonVisible(canAccessAdmin)
                }
            }
        }
    }

    private fun collectAuthEffects() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.effects.collect { effect ->
                    when (effect) {
                        AuthUiEffect.OpenGoogleOAuth -> {
                            onOpenGoogleOAuth()
                        }

                        is AuthUiEffect.ShowMessage -> {
                            showNotice(effect.message)
                        }
                    }
                }
            }
        }
    }

    private fun collectViewerProductsUiState() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewerProductsViewModel.uiState.collect { state ->
                    productsUi.renderViewerState(
                        state = state,
                        detailTitlePlaceholder = activity.getString(
                            R.string.product_detail_title_placeholder,
                        ),
                        detailBodyPlaceholder = activity.getString(
                            R.string.product_detail_body_placeholder,
                        ),
                    )
                }
            }
        }
    }

    private fun collectOwnerProductsUiState() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ownerProductsViewModel.uiState.collect { state ->
                    productsUi.renderOwnerState(
                        state = state,
                        createdProductFormat = activity.getString(
                            R.string.products_created_product_format,
                        ),
                        createdProductNoneText = activity.getString(
                            R.string.products_created_product_none,
                        ),
                    )
                }
            }
        }
    }

    private fun collectOwnerProductsEffects() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ownerProductsViewModel.effects.collect { effect ->
                    when (effect) {
                        is OwnerProductsUiEffect.OpenProductManage -> {
                            productFlowCoordinator.onOwnerOpenProductManage(effect.productId)
                        }

                        is OwnerProductsUiEffect.ShowMessage -> {
                            showNotice(effect.message)
                        }
                    }
                }
            }
        }
    }

    private fun collectUserProfileUiState() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                userProfileViewModel.uiState.collect { state ->
                    userProfileUi.render(
                        state = state,
                        summaryEmptyText = activity.getString(R.string.user_profile_summary_empty),
                    )
                }
            }
        }
    }

    private fun collectUserProfileEffects() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                userProfileViewModel.effects.collect { effect ->
                    when (effect) {
                        is UserProfileUiEffect.ShowMessage -> showNotice(effect.message)
                    }
                }
            }
        }
    }

    private fun collectAdminUiState() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                adminViewModel.uiState.collect { state ->
                    adminUi.render(
                        state = state,
                        adapter = adminUsersAdapter,
                        currentRoleFormat = activity.getString(R.string.admin_current_role_format),
                    )
                }
            }
        }
    }

    private fun collectAdminEffects() {
        activity.lifecycleScope.launch {
            activity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                adminViewModel.effects.collect { effect ->
                    when (effect) {
                        is AdminUiEffect.ShowMessage -> showNotice(effect.message)
                    }
                }
            }
        }
    }
}
