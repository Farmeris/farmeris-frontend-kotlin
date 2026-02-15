package com.farmeris.mobile.products.ui

import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.farmeris.mobile.R
import com.farmeris.mobile.products.owner.ui.OwnerProductImagesAdapter
import com.farmeris.mobile.products.owner.ui.OwnerProductsUiState
import com.farmeris.mobile.products.viewer.ui.ViewerProductsAdapter
import com.farmeris.mobile.products.viewer.ui.ViewerProductsUiState

class ProductsSectionUi(
    activity: AppCompatActivity,
) {
    val productsSection: View = activity.findViewById(R.id.productsSection)
    val productsCreateSection: View = activity.findViewById(R.id.productsCreateSection)
    val productsManageSection: View = activity.findViewById(R.id.productsManageSection)
    val productDetailSection: View = activity.findViewById(R.id.productDetailSection)

    private val loadAllProductsButton: Button = activity.findViewById(R.id.loadAllProductsButton)
    private val openProductCreateButton: Button = activity.findViewById(R.id.openProductCreateButton)
    private val openMyProductsManageButton: Button = activity.findViewById(R.id.openMyProductsManageButton)
    private val productsLoadingBar: ProgressBar = activity.findViewById(R.id.productsLoadingBar)
    private val productsErrorText: TextView = activity.findViewById(R.id.productsErrorText)
    private val productsList: RecyclerView = activity.findViewById(R.id.productsList)
    private val productsCreateBackButton: Button = activity.findViewById(R.id.productsCreateBackButton)
    private val productsManageBackButton: Button = activity.findViewById(R.id.productsManageBackButton)
    private val productsCreateTitleInput: EditText = activity.findViewById(R.id.productsCreateTitleInput)
    private val productsCreateDescriptionInput: EditText = activity.findViewById(R.id.productsCreateDescriptionInput)
    private val productsCreateDescriptionShortInput: EditText =
        activity.findViewById(R.id.productsCreateDescriptionShortInput)
    private val productsCreateTagNameInput: EditText = activity.findViewById(R.id.productsCreateTagNameInput)
    private val productsCreateTagPriceInput: EditText = activity.findViewById(R.id.productsCreateTagPriceInput)
    private val productsCreateButton: Button = activity.findViewById(R.id.productsCreateButton)
    private val productsCreateLoadingBar: ProgressBar = activity.findViewById(R.id.productsCreateLoadingBar)
    private val productsCreateErrorText: TextView = activity.findViewById(R.id.productsCreateErrorText)
    private val productsManageTitleInput: EditText = activity.findViewById(R.id.productsManageTitleInput)
    private val productsManageDescriptionInput: EditText = activity.findViewById(R.id.productsManageDescriptionInput)
    private val productsManageDescriptionShortInput: EditText =
        activity.findViewById(R.id.productsManageDescriptionShortInput)
    private val productsManageSaveButton: Button = activity.findViewById(R.id.productsManageSaveButton)
    private val productsManagePreviewButton: Button = activity.findViewById(R.id.productsManagePreviewButton)
    private val productsManageSaveLoadingBar: ProgressBar =
        activity.findViewById(R.id.productsManageSaveLoadingBar)
    private val productsManageSaveErrorText: TextView = activity.findViewById(R.id.productsManageSaveErrorText)
    private val productsManageGalleryImagesList: RecyclerView =
        activity.findViewById(R.id.productsManageGalleryImagesList)
    private val productsManageCardImagesList: RecyclerView = activity.findViewById(R.id.productsManageCardImagesList)
    private val productsManageGalleryEmptyText: TextView = activity.findViewById(R.id.productsManageGalleryEmptyText)
    private val productsManageCardEmptyText: TextView = activity.findViewById(R.id.productsManageCardEmptyText)
    private val productsCreatedProductIdText: TextView = activity.findViewById(R.id.productsCreatedProductIdText)
    private val productsUploadGalleryButton: Button = activity.findViewById(R.id.productsUploadGalleryButton)
    private val productsUploadCardButton: Button = activity.findViewById(R.id.productsUploadCardButton)
    private val productsUploadLoadingBar: ProgressBar = activity.findViewById(R.id.productsUploadLoadingBar)
    private val productsUploadErrorText: TextView = activity.findViewById(R.id.productsUploadErrorText)
    private val productDetailBackButton: Button = activity.findViewById(R.id.productDetailBackButton)
    private val productDetailTitle: TextView = activity.findViewById(R.id.productDetailTitle)
    private val productDetailBody: TextView = activity.findViewById(R.id.productDetailBody)
    private val productDetailLoadingBar: ProgressBar = activity.findViewById(R.id.productDetailLoadingBar)
    private val productDetailErrorText: TextView = activity.findViewById(R.id.productDetailErrorText)

    private lateinit var productsAdapter: ViewerProductsAdapter
    private lateinit var manageGalleryImagesAdapter: OwnerProductImagesAdapter
    private lateinit var manageCardImagesAdapter: OwnerProductImagesAdapter

    fun setupLists(
        productsAdapter: ViewerProductsAdapter,
        manageGalleryImagesAdapter: OwnerProductImagesAdapter,
        manageCardImagesAdapter: OwnerProductImagesAdapter,
    ) {
        this.productsAdapter = productsAdapter
        this.manageGalleryImagesAdapter = manageGalleryImagesAdapter
        this.manageCardImagesAdapter = manageCardImagesAdapter

        productsList.layoutManager = LinearLayoutManager(productsList.context)
        productsList.adapter = productsAdapter

        productsManageGalleryImagesList.layoutManager = LinearLayoutManager(
            productsManageGalleryImagesList.context,
            LinearLayoutManager.HORIZONTAL,
            false,
        )
        productsManageGalleryImagesList.adapter = manageGalleryImagesAdapter

        productsManageCardImagesList.layoutManager = LinearLayoutManager(
            productsManageCardImagesList.context,
            LinearLayoutManager.HORIZONTAL,
            false,
        )
        productsManageCardImagesList.adapter = manageCardImagesAdapter
    }

    fun bindActions(
        onLoadAllProducts: () -> Unit,
        onOpenProductCreate: () -> Unit,
        onOpenMyProductsManage: () -> Unit,
        onCreateProduct: (CreateProductForm) -> Unit,
        onCreateTitleChanged: (String) -> Unit,
        onCreateDescriptionChanged: (String) -> Unit,
        onCreateDescriptionShortChanged: (String) -> Unit,
        onCreateTagNameChanged: (String) -> Unit,
        onCreateTagPriceChanged: (String) -> Unit,
        onCreateBack: () -> Unit,
        onManageTitleChanged: (String) -> Unit,
        onManageDescriptionChanged: (String) -> Unit,
        onManageDescriptionShortChanged: (String) -> Unit,
        onManageSave: () -> Unit,
        onManagePreview: () -> Unit,
        onManageBack: () -> Unit,
        onUploadGallery: () -> Unit,
        onUploadCard: () -> Unit,
        onDetailBack: () -> Unit,
    ) {
        loadAllProductsButton.setOnClickListener { onLoadAllProducts() }
        openProductCreateButton.setOnClickListener { onOpenProductCreate() }
        openMyProductsManageButton.setOnClickListener { onOpenMyProductsManage() }
        productsCreateButton.setOnClickListener {
            onCreateProduct(
                CreateProductForm(
                    title = productsCreateTitleInput.text.toString(),
                    description = productsCreateDescriptionInput.text.toString(),
                    descriptionShort = productsCreateDescriptionShortInput.text.toString(),
                    tagName = productsCreateTagNameInput.text.toString(),
                    tagPrice = productsCreateTagPriceInput.text.toString(),
                ),
            )
        }
        productsCreateTitleInput.doAfterTextChanged { onCreateTitleChanged(it?.toString().orEmpty()) }
        productsCreateDescriptionInput.doAfterTextChanged { onCreateDescriptionChanged(it?.toString().orEmpty()) }
        productsCreateDescriptionShortInput.doAfterTextChanged {
            onCreateDescriptionShortChanged(it?.toString().orEmpty())
        }
        productsCreateTagNameInput.doAfterTextChanged { onCreateTagNameChanged(it?.toString().orEmpty()) }
        productsCreateTagPriceInput.doAfterTextChanged { onCreateTagPriceChanged(it?.toString().orEmpty()) }
        productsCreateBackButton.setOnClickListener { onCreateBack() }

        productsManageTitleInput.doAfterTextChanged { onManageTitleChanged(it?.toString().orEmpty()) }
        productsManageDescriptionInput.doAfterTextChanged { onManageDescriptionChanged(it?.toString().orEmpty()) }
        productsManageDescriptionShortInput.doAfterTextChanged {
            onManageDescriptionShortChanged(it?.toString().orEmpty())
        }
        productsManageSaveButton.setOnClickListener { onManageSave() }
        productsManagePreviewButton.setOnClickListener { onManagePreview() }
        productsManageBackButton.setOnClickListener { onManageBack() }
        productsUploadGalleryButton.setOnClickListener { onUploadGallery() }
        productsUploadCardButton.setOnClickListener { onUploadCard() }
        productDetailBackButton.setOnClickListener { onDetailBack() }
    }

    fun renderViewerState(
        state: ViewerProductsUiState,
        detailTitlePlaceholder: String,
        detailBodyPlaceholder: String,
    ) {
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
        productDetailTitle.text = state.detail?.title ?: detailTitlePlaceholder
        productDetailBody.text = state.detail?.body ?: detailBodyPlaceholder
    }

    fun renderOwnerState(
        state: OwnerProductsUiState,
        createdProductFormat: String,
        createdProductNoneText: String,
    ) {
        productsCreateTitleInput.setTextIfChanged(state.createTitleInput)
        productsCreateDescriptionInput.setTextIfChanged(state.createDescriptionInput)
        productsCreateDescriptionShortInput.setTextIfChanged(state.createDescriptionShortInput)
        productsCreateTagNameInput.setTextIfChanged(state.createTagNameInput)
        productsCreateTagPriceInput.setTextIfChanged(state.createTagPriceInput)
        productsManageTitleInput.setTextIfChanged(state.manageTitleInput)
        productsManageDescriptionInput.setTextIfChanged(state.manageDescriptionInput)
        productsManageDescriptionShortInput.setTextIfChanged(state.manageDescriptionShortInput)

        manageGalleryImagesAdapter.setShowSetAsCardAction(value = state.manageCardImages.isEmpty())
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
        productsCreatedProductIdText.text = createdProductId?.let { createdProductFormat.format(it) }
            ?: createdProductNoneText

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

    fun setProductDetailBackButtonText(text: String) {
        productDetailBackButton.text = text
    }

    private fun EditText.setTextIfChanged(newValue: String) {
        if (text.toString() != newValue) {
            setText(newValue)
            setSelection(newValue.length)
        }
    }
}

data class CreateProductForm(
    val title: String,
    val description: String,
    val descriptionShort: String,
    val tagName: String,
    val tagPrice: String,
)
