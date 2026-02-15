package com.farmeris.mobile.products.navigation

import com.farmeris.mobile.navigation.MainDestination

interface ProductFlowViewerPort {
    fun loadAllProducts()
    fun loadProductsBySeller(sellerId: String)
    fun openProductDetail(productId: String)
    fun clearProductDetail()
}

interface ProductFlowOwnerPort {
    fun loadManagedProduct(productId: String)
    fun lastManagedProductId(): String?
}

interface ProductFlowMenuPort {
    fun openProducts()
    fun openProductManage()
    fun openProductDetail()
    fun openUserProfileDetail()
}

class ProductFlowCoordinator(
    private val viewerPort: ProductFlowViewerPort,
    private val ownerPort: ProductFlowOwnerPort,
    private val menuPort: ProductFlowMenuPort,
    private val currentUserIdProvider: () -> String?,
    private val showNotice: (String) -> Unit,
) {
    private enum class ProductListMode {
        BROWSE_ALL,
        MANAGE_OWNED,
        VIEW_SELLER,
    }

    private enum class ProductDetailOrigin {
        PRODUCTS,
        MANAGE,
        PROFILE,
    }

    private enum class ProductManageOrigin {
        PRODUCTS,
        PROFILE,
    }

    private var productListMode: ProductListMode = ProductListMode.BROWSE_ALL
    private var selectedSellerId: String? = null
    private var productDetailOrigin: ProductDetailOrigin = ProductDetailOrigin.PRODUCTS
    private var productManageOrigin: ProductManageOrigin = ProductManageOrigin.PRODUCTS

    fun onProductsMenuOpened() {
        menuPort.openProducts()
        productListMode = ProductListMode.BROWSE_ALL
        selectedSellerId = null
        reloadProductListForCurrentMode()
    }

    fun onLoadAllProducts() {
        productListMode = ProductListMode.BROWSE_ALL
        selectedSellerId = null
        reloadProductListForCurrentMode()
    }

    fun onOpenMyProductsManage(loginRequiredMessage: String) {
        val sellerId = currentUserIdProvider()
        if (sellerId.isNullOrBlank()) {
            showNotice(loginRequiredMessage)
            return
        }

        menuPort.openProducts()
        productListMode = ProductListMode.MANAGE_OWNED
        selectedSellerId = sellerId
        viewerPort.loadProductsBySeller(sellerId)
    }

    fun onOpenSellerProducts(sellerId: String) {
        val normalizedSellerId = sellerId.trim()
        if (normalizedSellerId.isBlank()) {
            return
        }

        menuPort.openProducts()
        productListMode = ProductListMode.VIEW_SELLER
        selectedSellerId = normalizedSellerId
        reloadProductListForCurrentMode()
    }

    fun onOpenSellerProductDetail(
        sellerId: String,
        productId: String,
    ) {
        val normalizedSellerId = sellerId.trim()
        val normalizedProductId = productId.trim()
        if (normalizedSellerId.isBlank() || normalizedProductId.isBlank()) {
            return
        }

        productListMode = ProductListMode.VIEW_SELLER
        selectedSellerId = normalizedSellerId
        productDetailOrigin = ProductDetailOrigin.PROFILE
        viewerPort.openProductDetail(normalizedProductId)
        menuPort.openProductDetail()
    }

    fun onProductSelected(productId: String) {
        if (productListMode == ProductListMode.MANAGE_OWNED) {
            productManageOrigin = ProductManageOrigin.PRODUCTS
            ownerPort.loadManagedProduct(productId)
            menuPort.openProductManage()
            return
        }

        productDetailOrigin = ProductDetailOrigin.PRODUCTS
        viewerPort.openProductDetail(productId)
        menuPort.openProductDetail()
    }

    fun onCreateBack() {
        menuPort.openProducts()
        viewerPort.loadAllProducts()
    }

    fun onManagePreview(productRequiredMessage: String) {
        val productId = ownerPort.lastManagedProductId()
        if (productId.isNullOrBlank()) {
            showNotice(productRequiredMessage)
            return
        }

        productDetailOrigin = ProductDetailOrigin.MANAGE
        viewerPort.openProductDetail(productId)
        menuPort.openProductDetail()
    }

    fun onManageBack() {
        if (productManageOrigin == ProductManageOrigin.PROFILE) {
            menuPort.openUserProfileDetail()
        } else {
            menuPort.openProducts()
            reloadProductListForCurrentMode()
        }
    }

    fun onDetailBack() {
        viewerPort.clearProductDetail()
        when (productDetailOrigin) {
            ProductDetailOrigin.MANAGE -> {
                menuPort.openProductManage()
            }

            ProductDetailOrigin.PROFILE -> {
                menuPort.openUserProfileDetail()
            }

            ProductDetailOrigin.PRODUCTS -> {
                menuPort.openProducts()
            }
        }
    }

    fun onOwnerOpenProductManage(productId: String) {
        val normalizedProductId = productId.trim()
        if (normalizedProductId.isBlank()) {
            return
        }

        productManageOrigin = ProductManageOrigin.PRODUCTS
        ownerPort.loadManagedProduct(normalizedProductId)
        menuPort.openProductManage()
    }

    fun onOwnerOpenProductManageFromProfile(productId: String) {
        val normalizedProductId = productId.trim()
        if (normalizedProductId.isBlank()) {
            return
        }

        productManageOrigin = ProductManageOrigin.PROFILE
        ownerPort.loadManagedProduct(normalizedProductId)
        menuPort.openProductManage()
    }

    fun resolveProductDetailBackLabel(
        backToManageText: String,
        backToProfileText: String,
        backToProductsText: String,
    ): String {
        return when (productDetailOrigin) {
            ProductDetailOrigin.MANAGE -> backToManageText
            ProductDetailOrigin.PROFILE -> backToProfileText
            ProductDetailOrigin.PRODUCTS -> backToProductsText
        }
    }

    fun resolveProductManageBackLabel(
        backToProfileText: String,
        backToProductsText: String,
    ): String {
        return if (productManageOrigin == ProductManageOrigin.PROFILE) {
            backToProfileText
        } else {
            backToProductsText
        }
    }

    fun handleBackPressed(destination: MainDestination): Boolean {
        return when (destination) {
            MainDestination.PRODUCT_DETAIL -> {
                onDetailBack()
                true
            }

            MainDestination.PRODUCT_CREATE -> {
                menuPort.openProducts()
                true
            }

            MainDestination.PRODUCT_MANAGE -> {
                onManageBack()
                true
            }

            else -> false
        }
    }

    private fun reloadProductListForCurrentMode() {
        when (productListMode) {
            ProductListMode.BROWSE_ALL -> {
                viewerPort.loadAllProducts()
            }

            ProductListMode.MANAGE_OWNED -> {
                val sellerId = currentUserIdProvider()
                if (sellerId.isNullOrBlank()) {
                    productListMode = ProductListMode.BROWSE_ALL
                    selectedSellerId = null
                    viewerPort.loadAllProducts()
                } else {
                    selectedSellerId = sellerId
                    viewerPort.loadProductsBySeller(sellerId)
                }
            }

            ProductListMode.VIEW_SELLER -> {
                val sellerId = selectedSellerId
                if (sellerId.isNullOrBlank()) {
                    productListMode = ProductListMode.BROWSE_ALL
                    viewerPort.loadAllProducts()
                } else {
                    viewerPort.loadProductsBySeller(sellerId)
                }
            }
        }
    }
}
