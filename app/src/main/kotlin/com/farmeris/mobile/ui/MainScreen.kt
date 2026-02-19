package com.farmeris.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.farmeris.mobile.R
import com.farmeris.mobile.admin.model.toListItem
import com.farmeris.mobile.admin.ui.AdminUiAction
import com.farmeris.mobile.admin.ui.AdminUiState
import com.farmeris.mobile.auth.ui.AuthMode
import com.farmeris.mobile.auth.ui.AuthUiAction
import com.farmeris.mobile.auth.ui.AuthUiState
import com.farmeris.mobile.maps.ui.MapScreen
import com.farmeris.mobile.maps.ui.MapsUiAction
import com.farmeris.mobile.maps.ui.MapsUiState
import com.farmeris.mobile.navigation.MainDestination
import com.farmeris.mobile.products.owner.model.OwnerManagedProductImage
import com.farmeris.mobile.products.owner.ui.OwnerProductsUiAction
import com.farmeris.mobile.products.owner.ui.OwnerProductsUiState
import com.farmeris.mobile.products.ui.ProductListItemCard
import com.farmeris.mobile.products.viewer.ui.ViewerProductsUiState
import com.farmeris.mobile.userprofile.ui.UserProfileUiAction
import com.farmeris.mobile.userprofile.ui.UserProfileUiState

@Composable
fun MainScreen(
    destination: MainDestination,
    canAccessAdmin: Boolean,
    authState: AuthUiState,
    viewerState: ViewerProductsUiState,
    ownerState: OwnerProductsUiState,
    userProfileState: UserProfileUiState,
    adminState: AdminUiState,
    mapsState: MapsUiState,
    productDetailBackLabel: String,
    productManageBackLabel: String,
    onOpenAuth: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenMaps: () -> Unit,
    onOpenUserProfile: () -> Unit,
    onOpenAdmin: () -> Unit,
    onAuthAction: (AuthUiAction) -> Unit,
    onOpenProductCreate: () -> Unit,
    onOpenOwnedProductManage: (String) -> Unit,
    onProductSelected: (String) -> Unit,
    onCreateBack: () -> Unit,
    onManagePreview: () -> Unit,
    onManageBack: () -> Unit,
    onUploadGallery: () -> Unit,
    onUploadCard: () -> Unit,
    onDetailBack: () -> Unit,
    onOpenSellerProductDetail: (String, String) -> Unit,
    onOpenUserProfileDetail: () -> Unit,
    onUserProfileDetailBack: () -> Unit,
    onOwnerAction: (OwnerProductsUiAction) -> Unit,
    onUserProfileAction: (UserProfileUiAction) -> Unit,
    onAdminAction: (AdminUiAction) -> Unit,
    onMapsAction: (MapsUiAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.main_menu_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onOpenAuth,
                enabled = destination != MainDestination.AUTH,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.menu_auth_button))
            }
            Button(
                onClick = onOpenProducts,
                enabled = destination != MainDestination.PRODUCTS,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.menu_products_button))
            }
            Button(
                onClick = onOpenMaps,
                enabled = destination != MainDestination.MAPS,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.menu_maps_button))
            }
            Button(
                onClick = onOpenUserProfile,
                enabled = destination != MainDestination.USER_PROFILE &&
                    destination != MainDestination.USER_PROFILE_DETAIL,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.menu_user_profile_button))
            }
            if (canAccessAdmin) {
                Button(
                    onClick = onOpenAdmin,
                    enabled = destination != MainDestination.ADMIN,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.menu_admin_button))
                }
            }
        }

        HorizontalDivider()

        when (destination) {
            MainDestination.AUTH -> AuthScreen(
                state = authState,
                onAction = onAuthAction,
            )

            MainDestination.PRODUCTS -> ProductsScreen(
                viewerState = viewerState,
                onProductSelected = onProductSelected,
            )

            MainDestination.MAPS -> MapScreen(
                state = mapsState,
                onAction = onMapsAction,
            )

            MainDestination.PRODUCT_CREATE -> ProductCreateScreen(
                state = ownerState,
                onBack = onCreateBack,
                onAction = onOwnerAction,
            )

            MainDestination.PRODUCT_MANAGE -> ProductManageScreen(
                state = ownerState,
                backLabel = productManageBackLabel,
                onBack = onManageBack,
                onPreview = onManagePreview,
                onUploadGallery = onUploadGallery,
                onUploadCard = onUploadCard,
                onAction = onOwnerAction,
            )

            MainDestination.PRODUCT_DETAIL -> ProductDetailScreen(
                state = viewerState,
                backLabel = productDetailBackLabel,
                onBack = onDetailBack,
            )

            MainDestination.USER_PROFILE -> UserProfileScreen(
                state = userProfileState,
                onAction = onUserProfileAction,
                onOpenProfileDetail = onOpenUserProfileDetail,
            )

            MainDestination.USER_PROFILE_DETAIL -> UserProfileDetailScreen(
                state = userProfileState,
                canCreateProduct = ownerState.canCreateProduct,
                onOpenSellerProductDetail = onOpenSellerProductDetail,
                onOpenOwnedProductManage = onOpenOwnedProductManage,
                onOpenProductCreate = onOpenProductCreate,
                onAction = onUserProfileAction,
                onBack = onUserProfileDetailBack,
            )

            MainDestination.ADMIN -> AdminScreen(
                state = adminState,
                onAction = onAdminAction,
            )
        }
    }
}

@Composable
private fun AuthScreen(
    state: AuthUiState,
    onAction: (AuthUiAction) -> Unit,
) {
    val isLoginMode = state.mode == AuthMode.LOGIN
    val isAuthenticated = state.session != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.auth_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.auth_subtitle), style = MaterialTheme.typography.bodyMedium)

        if (!isAuthenticated) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onAction(AuthUiAction.SwitchToLoginMode) },
                    enabled = !isLoginMode,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.auth_mode_login))
                }
                Button(
                    onClick = { onAction(AuthUiAction.SwitchToRegisterMode) },
                    enabled = isLoginMode,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.auth_mode_register))
                }
            }

            if (isLoginMode) {
                OutlinedTextField(
                    value = state.loginInput,
                    onValueChange = { onAction(AuthUiAction.LoginInputChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.auth_login_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
                OutlinedTextField(
                    value = state.loginPasswordInput,
                    onValueChange = { onAction(AuthUiAction.LoginPasswordInputChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.auth_password_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                Button(
                    onClick = { onAction(AuthUiAction.SubmitLogin) },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.auth_login_button))
                }
            } else {
                OutlinedTextField(
                    value = state.registerUsernameInput,
                    onValueChange = { onAction(AuthUiAction.RegisterUsernameChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.auth_register_username_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = state.registerEmailInput,
                    onValueChange = { onAction(AuthUiAction.RegisterEmailChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.auth_register_email_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
                OutlinedTextField(
                    value = state.registerPasswordInput,
                    onValueChange = { onAction(AuthUiAction.RegisterPasswordChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.auth_register_password_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                OutlinedTextField(
                    value = state.registerPasswordConfirmationInput,
                    onValueChange = { onAction(AuthUiAction.RegisterPasswordConfirmationChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.auth_register_password_confirmation_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                Button(
                    onClick = { onAction(AuthUiAction.SubmitRegister) },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.auth_register_button))
                }
            }

            OutlinedButton(
                onClick = { onAction(AuthUiAction.StartGoogleSignIn) },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.auth_google_oauth_button))
            }
        } else {
            val session = state.session
            Text(
                text = session?.toSummary().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onAction(AuthUiAction.RefreshCsrfToken) },
                    enabled = !state.isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.auth_refresh_csrf_button))
                }
                Button(
                    onClick = { onAction(AuthUiAction.Logout) },
                    enabled = !state.isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.auth_logout_button))
                }
            }
        }

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
        ErrorText(state.errorMessage)
    }
}

@Composable
private fun ProductsScreen(
    viewerState: ViewerProductsUiState,
    onProductSelected: (String) -> Unit,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val normalizedQuery = searchQuery.trim()
    val filteredProducts = if (normalizedQuery.isBlank()) {
        viewerState.products
    } else {
        viewerState.products.filter { item ->
            item.title.contains(normalizedQuery, ignoreCase = true) ||
                item.subtitle.contains(normalizedQuery, ignoreCase = true) ||
                item.sellerId.contains(normalizedQuery, ignoreCase = true) ||
                item.tagsLabel.contains(normalizedQuery, ignoreCase = true) ||
                item.priceLabel.contains(normalizedQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.products_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_search_label)) },
            singleLine = true,
        )

        if (viewerState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
        ErrorText(viewerState.errorMessage)
        if (!viewerState.isLoading && normalizedQuery.isNotBlank() && filteredProducts.isEmpty()) {
            Text(
                text = stringResource(R.string.products_search_no_results),
                style = MaterialTheme.typography.bodySmall,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filteredProducts, key = { it.id }) { item ->
                ProductListItemCard(
                    item = item,
                    onClick = { onProductSelected(item.id) },
                )
            }
        }
    }
}

@Composable
private fun ProductCreateScreen(
    state: OwnerProductsUiState,
    onBack: () -> Unit,
    onAction: (OwnerProductsUiAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.products_create_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = state.createTitleInput,
            onValueChange = { onAction(OwnerProductsUiAction.CreateTitleChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_create_name_label)) },
        )
        OutlinedTextField(
            value = state.createDescriptionInput,
            onValueChange = { onAction(OwnerProductsUiAction.CreateDescriptionChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_create_description_label)) },
        )
        OutlinedTextField(
            value = state.createDescriptionShortInput,
            onValueChange = { onAction(OwnerProductsUiAction.CreateDescriptionShortChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_create_short_description_label)) },
        )
        OutlinedTextField(
            value = state.createTagNameInput,
            onValueChange = { onAction(OwnerProductsUiAction.CreateTagNameChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_create_tag_name_label)) },
        )
        OutlinedTextField(
            value = state.createTagPriceInput,
            onValueChange = { onAction(OwnerProductsUiAction.CreateTagPriceChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_create_tag_price_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        Button(
            onClick = {
                onAction(
                    OwnerProductsUiAction.CreateProduct(
                        titleInput = state.createTitleInput,
                        descriptionInput = state.createDescriptionInput,
                        descriptionShortInput = state.createDescriptionShortInput,
                        tagNameInput = state.createTagNameInput,
                        tagPriceInput = state.createTagPriceInput,
                    ),
                )
            },
            enabled = state.canCreateProduct && !state.isCreateLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.products_create_button))
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.products_create_back_button))
        }
        if (state.isCreateLoading) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
        ErrorText(state.createErrorMessage)
    }
}

@Composable
private fun ProductManageScreen(
    state: OwnerProductsUiState,
    backLabel: String,
    onBack: () -> Unit,
    onPreview: () -> Unit,
    onUploadGallery: () -> Unit,
    onUploadCard: () -> Unit,
    onAction: (OwnerProductsUiAction) -> Unit,
) {
    val createdProductId = state.lastCreatedProductId
    val isUploadLoading = state.isGalleryUploadLoading || state.isCardUploadLoading
    val canManage = state.canCreateProduct && !createdProductId.isNullOrBlank() && !state.isManageSaveLoading && !isUploadLoading
    val canUpload = state.canCreateProduct && !createdProductId.isNullOrBlank() && !isUploadLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.products_manage_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.products_manage_subtitle), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = createdProductId?.let {
                stringResource(R.string.products_created_product_format, it)
            } ?: stringResource(R.string.products_created_product_none),
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedTextField(
            value = state.manageTitleInput,
            onValueChange = { onAction(OwnerProductsUiAction.ManageTitleChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_manage_name_label)) },
        )
        OutlinedTextField(
            value = state.manageDescriptionInput,
            onValueChange = { onAction(OwnerProductsUiAction.ManageDescriptionChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_manage_description_label)) },
        )
        OutlinedTextField(
            value = state.manageDescriptionShortInput,
            onValueChange = { onAction(OwnerProductsUiAction.ManageDescriptionShortChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.products_manage_short_description_label)) },
        )
        Button(
            onClick = { onAction(OwnerProductsUiAction.SaveManagedProductDetails) },
            enabled = canManage,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.products_manage_save_button))
        }
        OutlinedButton(
            onClick = onPreview,
            enabled = canManage,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.products_manage_preview_button))
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(backLabel)
        }

        Text(stringResource(R.string.products_manage_gallery_label), style = MaterialTheme.typography.titleMedium)
        if (state.manageGalleryImages.isEmpty()) {
            Text(stringResource(R.string.products_manage_no_gallery_images), style = MaterialTheme.typography.bodySmall)
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.manageGalleryImages, key = { it.id }) { image ->
                    OwnerImageCard(
                        item = image,
                        showSetAsCard = state.manageCardImages.isEmpty(),
                        onDelete = { onAction(OwnerProductsUiAction.DeleteGalleryImage(image.id)) },
                        onSetAsCard = { onAction(OwnerProductsUiAction.SetCardImageFromGallery(image.id)) },
                    )
                }
            }
        }

        Text(stringResource(R.string.products_manage_card_label), style = MaterialTheme.typography.titleMedium)
        if (state.manageCardImages.isEmpty()) {
            Text(stringResource(R.string.products_manage_no_card_images), style = MaterialTheme.typography.bodySmall)
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.manageCardImages, key = { it.id }) { image ->
                    OwnerImageCard(
                        item = image,
                        showSetAsCard = false,
                        onDelete = { onAction(OwnerProductsUiAction.DeleteCardImage) },
                        onSetAsCard = null,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onUploadGallery,
                enabled = canUpload,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.products_upload_gallery_button))
            }
            Button(
                onClick = onUploadCard,
                enabled = canUpload,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.products_upload_card_button))
            }
        }

        if (state.isManageSaveLoading || isUploadLoading) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
        ErrorText(state.manageErrorMessage ?: state.uploadErrorMessage)
    }
}

@Composable
private fun ProductDetailScreen(
    state: ViewerProductsUiState,
    backLabel: String,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(backLabel)
        }
        if (state.isDetailLoading) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
        ErrorText(state.detailErrorMessage)
        val detail = state.detail ?: return@Column
        detail.title?.let { title ->
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        val shortDescription = detail.shortDescription
        if (!shortDescription.isNullOrBlank()) {
            Text(
                text = stringResource(R.string.product_detail_short_description_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = shortDescription,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        detail.authorId?.let { authorId ->
            Text(
                text = stringResource(R.string.product_detail_author_format, authorId),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        detail.priceLabel?.let { priceLabel ->
            Text(
                text = stringResource(R.string.product_detail_price_format, priceLabel),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        detail.tagsLabel?.let { tagsLabel ->
            Text(
                text = stringResource(R.string.product_detail_tags_format, tagsLabel),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        val description = detail.description
        if (!description.isNullOrBlank()) {
            Text(
                text = stringResource(R.string.product_detail_description_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (detail.imageUrls.isNotEmpty()) {
            Text(
                text = stringResource(R.string.product_detail_gallery_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(detail.imageUrls.size) { index ->
                    AsyncImage(
                        model = detail.imageUrls[index],
                        contentDescription = stringResource(
                            R.string.product_detail_image_content_description_format,
                            index + 1,
                        ),
                        modifier = Modifier
                            .width(260.dp)
                            .height(180.dp)
                            .background(Color.LightGray),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }
    }
}

@Composable
private fun UserProfileScreen(
    state: UserProfileUiState,
    onAction: (UserProfileUiAction) -> Unit,
    onOpenProfileDetail: () -> Unit,
) {
    val canLoadMine = !state.isLoading
    val searchQuery = state.sellerSearchQuery.trim()
    val filteredSellerUsers = state.sellerUsers.filter { seller ->
        searchQuery.isBlank() ||
            seller.title.contains(searchQuery, ignoreCase = true) ||
            seller.subtitle.contains(searchQuery, ignoreCase = true) ||
            seller.userId.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.user_profile_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (state.hasSession) {
            Button(
                onClick = {
                    onAction(UserProfileUiAction.LoadMine)
                    onOpenProfileDetail()
                },
                enabled = canLoadMine,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.user_profile_load_my_button))
            }
        }
        OutlinedTextField(
            value = state.sellerSearchQuery,
            onValueChange = { onAction(UserProfileUiAction.SellerSearchQueryChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.user_profile_search_label)) },
        )
        Text(
            text = stringResource(R.string.user_profile_sellers_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        if (state.isSellerUsersLoading) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
        ErrorText(state.sellerUsersErrorMessage)
        if (filteredSellerUsers.isEmpty() && !state.isSellerUsersLoading) {
            Text(
                text = stringResource(R.string.user_profile_no_sellers_found),
                style = MaterialTheme.typography.bodySmall,
            )
        } else if (filteredSellerUsers.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filteredSellerUsers.forEach { seller ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(seller.title, style = MaterialTheme.typography.titleMedium)
                        Text(seller.subtitle, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = stringResource(R.string.user_profile_user_id_format, seller.userId),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedButton(
                            onClick = {
                                onAction(UserProfileUiAction.OpenSellerProfile(seller.userId))
                                onOpenProfileDetail()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.user_profile_view_profile_button))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserProfileDetailScreen(
    state: UserProfileUiState,
    canCreateProduct: Boolean,
    onOpenSellerProductDetail: (String, String) -> Unit,
    onOpenOwnedProductManage: (String) -> Unit,
    onOpenProductCreate: () -> Unit,
    onAction: (UserProfileUiAction) -> Unit,
    onBack: () -> Unit,
) {
    val selectedSeller = state.selectedSeller
    val loadedProfile = state.loadedProfile
    val selectedSellerUserId = loadedProfile?.userId ?: selectedSeller?.userId
    val isViewingOwnProfile = selectedSellerUserId != null && selectedSellerUserId == state.sessionUserId
    val canEditProfile = isViewingOwnProfile && !state.isLoading
    val isManagingOwnProducts = isViewingOwnProfile && state.isManageProductsMode && !state.isEditMode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.user_profile_back_to_list_button))
        }

        if (selectedSellerUserId == null) {
            Text(
                text = stringResource(R.string.user_profile_summary_empty),
                style = MaterialTheme.typography.bodySmall,
            )
            return@Column
        }

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
        ErrorText(state.errorMessage)

        if (!state.isEditMode) {
            if (isViewingOwnProfile) {
                if (canCreateProduct) {
                    Button(
                        onClick = onOpenProductCreate,
                        enabled = canEditProfile,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.open_product_create_button))
                    }
                }
                Button(
                    onClick = { onAction(UserProfileUiAction.EnterEditMode) },
                    enabled = canEditProfile,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.user_profile_edit_button))
                }
                Button(
                    onClick = {
                        if (isManagingOwnProducts) {
                            onAction(UserProfileUiAction.ExitManageProductsMode)
                        } else {
                            onAction(UserProfileUiAction.EnterManageProductsMode)
                        }
                    },
                    enabled = canEditProfile,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(
                            if (isManagingOwnProducts) {
                                R.string.user_profile_manage_products_view_mode_button
                            } else {
                                R.string.open_my_products_manage_button
                            },
                        ),
                    )
                }
            }

            Text(
                text = stringResource(R.string.user_profile_profile_section_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.user_profile_user_id_format, selectedSellerUserId),
                style = MaterialTheme.typography.bodySmall,
            )
            if (loadedProfile == null) {
                if (!isViewingOwnProfile) {
                    Text(
                        text = stringResource(R.string.user_profile_profile_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            } else {
                UserProfileFieldText(
                    label = stringResource(R.string.user_profile_name_label),
                    value = loadedProfile.name,
                )
                UserProfileFieldText(
                    label = stringResource(R.string.user_profile_owner_label),
                    value = loadedProfile.owner,
                )
                UserProfileFieldText(
                    label = stringResource(R.string.user_profile_contact_label),
                    value = loadedProfile.contact,
                )
                UserProfileFieldText(
                    label = stringResource(R.string.user_profile_address_label),
                    value = loadedProfile.address,
                )
                UserProfileFieldText(
                    label = stringResource(R.string.user_profile_business_registration_label),
                    value = loadedProfile.businessRegistrationNumber,
                )
                UserProfileFieldText(
                    label = stringResource(R.string.user_profile_tax_id_label),
                    value = loadedProfile.taxId,
                )
                UserProfileFieldText(
                    label = stringResource(R.string.user_profile_vat_label),
                    value = loadedProfile.vatNumber,
                )
                UserProfileFieldText(
                    label = stringResource(R.string.user_profile_legal_address_label),
                    value = loadedProfile.legalAddress,
                )
            }

            Text(
                text = stringResource(R.string.user_profile_products_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            if (state.isSellerProductsLoading) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
            ErrorText(state.sellerProductsErrorMessage)
            if (state.sellerProducts.isEmpty() && !state.isSellerProductsLoading) {
                Text(
                    text = stringResource(R.string.user_profile_no_products_found),
                    style = MaterialTheme.typography.bodySmall,
                )
            } else {
                state.sellerProducts.forEach { product ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ProductListItemCard(
                            item = product,
                            onClick = {
                                if (isManagingOwnProducts) {
                                    onOpenOwnedProductManage(product.id)
                                } else {
                                    onOpenSellerProductDetail(selectedSellerUserId, product.id)
                                }
                            },
                        )
                        if (isManagingOwnProducts) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(24.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = stringResource(R.string.user_profile_manage_product_indicator_label),
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isViewingOwnProfile && state.isEditMode) {
            if (state.isDeleteConfirmationMode) {
                if (state.isDeleteFinalConfirmationMode) {
                    Text(
                        text = stringResource(R.string.user_profile_delete_final_confirm_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = stringResource(R.string.user_profile_delete_final_confirm_message),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = { onAction(UserProfileUiAction.DeleteMine) },
                        enabled = canEditProfile,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    ) {
                        Text(stringResource(R.string.user_profile_delete_confirm_button))
                    }
                    OutlinedButton(
                        onClick = { onAction(UserProfileUiAction.ExitDeleteFinalConfirmationMode) },
                        enabled = canEditProfile,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.user_profile_delete_back_button))
                    }
                    OutlinedButton(
                        onClick = { onAction(UserProfileUiAction.ExitDeleteConfirmationMode) },
                        enabled = canEditProfile,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.user_profile_delete_cancel_button))
                    }
                } else {
                    Text(
                        text = stringResource(R.string.user_profile_delete_confirm_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = stringResource(R.string.user_profile_delete_confirm_message),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = { onAction(UserProfileUiAction.EnterDeleteFinalConfirmationMode) },
                        enabled = canEditProfile,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    ) {
                        Text(stringResource(R.string.user_profile_delete_continue_button))
                    }
                    OutlinedButton(
                        onClick = { onAction(UserProfileUiAction.ExitDeleteConfirmationMode) },
                        enabled = canEditProfile,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.user_profile_delete_cancel_button))
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.user_profile_edit_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedTextField(
                    value = state.nameInput,
                    onValueChange = { onAction(UserProfileUiAction.NameChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.user_profile_name_label)) },
                )
                OutlinedTextField(
                    value = state.ownerInput,
                    onValueChange = { onAction(UserProfileUiAction.OwnerChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.user_profile_owner_label)) },
                )
                OutlinedTextField(
                    value = state.contactInput,
                    onValueChange = { onAction(UserProfileUiAction.ContactChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.user_profile_contact_label)) },
                )
                OutlinedTextField(
                    value = state.addressInput,
                    onValueChange = { onAction(UserProfileUiAction.AddressChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.user_profile_address_label)) },
                )
                OutlinedTextField(
                    value = state.businessRegistrationNumberInput,
                    onValueChange = { onAction(UserProfileUiAction.BusinessRegistrationNumberChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.user_profile_business_registration_label)) },
                )
                OutlinedTextField(
                    value = state.taxIdInput,
                    onValueChange = { onAction(UserProfileUiAction.TaxIdChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.user_profile_tax_id_label)) },
                )
                OutlinedTextField(
                    value = state.vatNumberInput,
                    onValueChange = { onAction(UserProfileUiAction.VatNumberChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.user_profile_vat_label)) },
                )
                OutlinedTextField(
                    value = state.legalAddressInput,
                    onValueChange = { onAction(UserProfileUiAction.LegalAddressChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.user_profile_legal_address_label)) },
                )

                Button(
                    onClick = {
                        if (loadedProfile == null) {
                            onAction(UserProfileUiAction.SaveMine)
                        } else {
                            onAction(UserProfileUiAction.UpdateMine)
                        }
                    },
                    enabled = canEditProfile,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(
                            if (loadedProfile == null) {
                                R.string.user_profile_save_button
                            } else {
                                R.string.user_profile_update_button
                            },
                        ),
                    )
                }
                OutlinedButton(
                    onClick = { onAction(UserProfileUiAction.CancelEditMode) },
                    enabled = canEditProfile,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.user_profile_cancel_edit_button))
                }
                if (loadedProfile != null) {
                    Button(
                        onClick = { onAction(UserProfileUiAction.EnterDeleteConfirmationMode) },
                        enabled = canEditProfile,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    ) {
                        Text(stringResource(R.string.user_profile_delete_button))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminScreen(
    state: AdminUiState,
    onAction: (AdminUiAction) -> Unit,
) {
    val isBusy = state.isLoading || state.promotingUserId != null

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.admin_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.admin_subtitle), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = stringResource(R.string.admin_current_role_format, state.currentRole.wireValue),
            style = MaterialTheme.typography.bodySmall,
        )

        if (!state.hasAdminAccess) {
            Text(
                text = stringResource(R.string.admin_access_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Button(
            onClick = { onAction(AdminUiAction.LoadUsers) },
            enabled = state.hasAdminAccess && !isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.admin_load_users_button))
        }

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
        ErrorText(state.errorMessage)

        if (
            !state.isLoading &&
            state.users.isEmpty() &&
            state.errorMessage.isNullOrBlank() &&
            state.hasAdminAccess
        ) {
            Text(stringResource(R.string.admin_no_users), style = MaterialTheme.typography.bodySmall)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.users, key = { it.id }) { user ->
                val item = user.toListItem(isPromoting = state.promotingUserId == user.id)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall)
                    Text(
                        stringResource(R.string.admin_user_role_format, item.roleLabel),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        stringResource(R.string.admin_user_verified_format, item.verifiedLabel),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Button(
                        onClick = { onAction(AdminUiAction.PromoteBuyerToSeller(user.id)) },
                        enabled = item.canPromoteToSeller && !item.isPromoting,
                    ) {
                        Text(
                            if (item.isPromoting) {
                                stringResource(R.string.admin_promoting_button)
                            } else {
                                stringResource(R.string.admin_promote_button)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerImageCard(
    item: OwnerManagedProductImage,
    showSetAsCard: Boolean,
    onDelete: () -> Unit,
    onSetAsCard: (() -> Unit)?,
) {
    Column(
        modifier = Modifier
            .width(220.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AsyncImage(
            model = item.url,
            contentDescription = stringResource(R.string.product_card_image_content_description),
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(Color.LightGray),
            contentScale = ContentScale.Crop,
        )
        Text(item.fileName, style = MaterialTheme.typography.bodySmall)
        Button(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.products_manage_delete_image_button))
        }
        if (showSetAsCard && onSetAsCard != null) {
            OutlinedButton(
                onClick = onSetAsCard,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.products_manage_set_as_card_button))
            }
        }
    }
}

@Composable
private fun ErrorText(message: String?) {
    if (!message.isNullOrBlank()) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun UserProfileFieldText(
    label: String,
    value: String,
) {
    if (value.isBlank()) {
        return
    }
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.bodySmall,
    )
}
