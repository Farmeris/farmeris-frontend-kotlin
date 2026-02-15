package com.farmeris.mobile.products.navigation

import com.farmeris.mobile.navigation.MainDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductFlowCoordinatorTest {
    @Test
    fun onProductsMenuOpened_opensProductsAndLoadsAll() {
        val viewer = FakeViewerPort()
        val owner = FakeOwnerPort()
        val menu = FakeMenuPort()
        val notices = mutableListOf<String>()
        val coordinator = ProductFlowCoordinator(
            viewerPort = viewer,
            ownerPort = owner,
            menuPort = menu,
            currentUserIdProvider = { null },
            showNotice = notices::add,
        )

        coordinator.onProductsMenuOpened()

        assertEquals(listOf("openProducts"), menu.calls)
        assertEquals(listOf("loadAllProducts"), viewer.calls)
        assertTrue(notices.isEmpty())
    }

    @Test
    fun openMyProductsManage_withoutSession_showsNoticeAndDoesNotLoadSellerProducts() {
        val viewer = FakeViewerPort()
        val owner = FakeOwnerPort()
        val menu = FakeMenuPort()
        val notices = mutableListOf<String>()
        val coordinator = ProductFlowCoordinator(
            viewerPort = viewer,
            ownerPort = owner,
            menuPort = menu,
            currentUserIdProvider = { null },
            showNotice = notices::add,
        )

        coordinator.onOpenMyProductsManage(loginRequiredMessage = "Login required")

        assertEquals(listOf("Login required"), notices)
        assertTrue(viewer.calls.isEmpty())
        assertTrue(owner.calls.isEmpty())
        assertTrue(menu.calls.isEmpty())
    }

    @Test
    fun openMyProductsManage_thenSelectProduct_opensManageFlow() {
        val viewer = FakeViewerPort()
        val owner = FakeOwnerPort()
        val menu = FakeMenuPort()
        val coordinator = ProductFlowCoordinator(
            viewerPort = viewer,
            ownerPort = owner,
            menuPort = menu,
            currentUserIdProvider = { "seller-1" },
            showNotice = {},
        )

        coordinator.onOpenMyProductsManage(loginRequiredMessage = "Login required")
        coordinator.onProductSelected(productId = "product-1")

        assertEquals(
            listOf("loadProductsBySeller:seller-1"),
            viewer.calls,
        )
        assertEquals(listOf("loadManagedProduct:product-1"), owner.calls)
        assertEquals(listOf("openProducts", "openProductManage"), menu.calls)
    }

    @Test
    fun managePreview_withoutManagedProduct_showsNotice() {
        val viewer = FakeViewerPort()
        val owner = FakeOwnerPort()
        val menu = FakeMenuPort()
        val notices = mutableListOf<String>()
        val coordinator = ProductFlowCoordinator(
            viewerPort = viewer,
            ownerPort = owner,
            menuPort = menu,
            currentUserIdProvider = { "seller-1" },
            showNotice = notices::add,
        )

        owner.lastManagedProductId = null
        coordinator.onManagePreview(productRequiredMessage = "Create or load first")

        assertEquals(listOf("Create or load first"), notices)
        assertTrue(viewer.calls.isEmpty())
        assertTrue(menu.calls.isEmpty())
    }

    @Test
    fun detailBack_afterManagePreview_returnsToManageAndSetsManageBackLabel() {
        val viewer = FakeViewerPort()
        val owner = FakeOwnerPort()
        val menu = FakeMenuPort()
        val coordinator = ProductFlowCoordinator(
            viewerPort = viewer,
            ownerPort = owner,
            menuPort = menu,
            currentUserIdProvider = { "seller-1" },
            showNotice = {},
        )

        owner.lastManagedProductId = "product-1"
        coordinator.onManagePreview(productRequiredMessage = "ignored")
        coordinator.onDetailBack()

        assertEquals(
            "Back To Manage",
            coordinator.resolveProductDetailBackLabel(
                backToManageText = "Back To Manage",
                backToProfileText = "Back To Profile",
                backToProductsText = "Back To Products",
            ),
        )
        assertEquals(
            listOf("openProductDetail:product-1", "clearProductDetail"),
            viewer.calls,
        )
        assertEquals(
            listOf("openProductDetail", "openProductManage"),
            menu.calls,
        )
    }

    @Test
    fun handleBackPressed_forNonProductDestination_returnsFalse() {
        val coordinator = ProductFlowCoordinator(
            viewerPort = FakeViewerPort(),
            ownerPort = FakeOwnerPort(),
            menuPort = FakeMenuPort(),
            currentUserIdProvider = { null },
            showNotice = {},
        )

        val handled = coordinator.handleBackPressed(MainDestination.AUTH)

        assertFalse(handled)
    }

    @Test
    fun handleBackPressed_forProductCreate_returnsTrueAndOpensProducts() {
        val menu = FakeMenuPort()
        val coordinator = ProductFlowCoordinator(
            viewerPort = FakeViewerPort(),
            ownerPort = FakeOwnerPort(),
            menuPort = menu,
            currentUserIdProvider = { null },
            showNotice = {},
        )

        val handled = coordinator.handleBackPressed(MainDestination.PRODUCT_CREATE)

        assertTrue(handled)
        assertEquals(listOf("openProducts"), menu.calls)
    }

    @Test
    fun openSellerProducts_loadsSellerProductsAndSelectionOpensPublicDetail() {
        val viewer = FakeViewerPort()
        val owner = FakeOwnerPort()
        val menu = FakeMenuPort()
        val coordinator = ProductFlowCoordinator(
            viewerPort = viewer,
            ownerPort = owner,
            menuPort = menu,
            currentUserIdProvider = { null },
            showNotice = {},
        )

        coordinator.onOpenSellerProducts("seller-2")
        coordinator.onProductSelected("product-7")

        assertEquals(
            listOf("loadProductsBySeller:seller-2", "openProductDetail:product-7"),
            viewer.calls,
        )
        assertTrue(owner.calls.isEmpty())
        assertEquals(listOf("openProducts", "openProductDetail"), menu.calls)
    }

    @Test
    fun ownerOpenProductManage_opensManageEvenInManageMode() {
        val viewer = FakeViewerPort()
        val owner = FakeOwnerPort()
        val menu = FakeMenuPort()
        val coordinator = ProductFlowCoordinator(
            viewerPort = viewer,
            ownerPort = owner,
            menuPort = menu,
            currentUserIdProvider = { "seller-1" },
            showNotice = {},
        )

        coordinator.onOpenMyProductsManage(loginRequiredMessage = "ignored")
        coordinator.onOwnerOpenProductManage("product-11")

        assertEquals(
            listOf("loadProductsBySeller:seller-1"),
            viewer.calls,
        )
        assertEquals(listOf("loadManagedProduct:product-11"), owner.calls)
        assertEquals(listOf("openProducts", "openProductManage"), menu.calls)
    }

    @Test
    fun ownerOpenProductManageFromProfile_setsProfileBackLabelAndBackTarget() {
        val viewer = FakeViewerPort()
        val owner = FakeOwnerPort()
        val menu = FakeMenuPort()
        val coordinator = ProductFlowCoordinator(
            viewerPort = viewer,
            ownerPort = owner,
            menuPort = menu,
            currentUserIdProvider = { "seller-1" },
            showNotice = {},
        )

        coordinator.onOwnerOpenProductManageFromProfile("product-11")

        assertEquals(listOf("loadManagedProduct:product-11"), owner.calls)
        assertEquals(listOf("openProductManage"), menu.calls)
        assertEquals(
            "Back To Profile",
            coordinator.resolveProductManageBackLabel(
                backToProfileText = "Back To Profile",
                backToProductsText = "Back To Products",
            ),
        )

        coordinator.onManageBack()
        assertTrue(viewer.calls.isEmpty())
        assertEquals(listOf("openProductManage", "openUserProfileDetail"), menu.calls)
    }

    @Test
    fun openSellerProductDetail_opensDetailDirectlyAndBackReturnsToProfileDetail() {
        val viewer = FakeViewerPort()
        val owner = FakeOwnerPort()
        val menu = FakeMenuPort()
        val coordinator = ProductFlowCoordinator(
            viewerPort = viewer,
            ownerPort = owner,
            menuPort = menu,
            currentUserIdProvider = { null },
            showNotice = {},
        )

        coordinator.onOpenSellerProductDetail(
            sellerId = "seller-2",
            productId = "product-7",
        )

        assertEquals(
            "Back To Seller Profile",
            coordinator.resolveProductDetailBackLabel(
                backToManageText = "Back To Manage Product",
                backToProfileText = "Back To Seller Profile",
                backToProductsText = "Back To Products",
            ),
        )

        coordinator.onDetailBack()

        assertEquals(
            listOf("openProductDetail:product-7", "clearProductDetail"),
            viewer.calls,
        )
        assertEquals(listOf("openProductDetail", "openUserProfileDetail"), menu.calls)
    }

    private class FakeViewerPort : ProductFlowViewerPort {
        val calls = mutableListOf<String>()

        override fun loadAllProducts() {
            calls += "loadAllProducts"
        }

        override fun loadProductsBySeller(sellerId: String) {
            calls += "loadProductsBySeller:$sellerId"
        }

        override fun openProductDetail(productId: String) {
            calls += "openProductDetail:$productId"
        }

        override fun clearProductDetail() {
            calls += "clearProductDetail"
        }
    }

    private class FakeOwnerPort : ProductFlowOwnerPort {
        val calls = mutableListOf<String>()
        var lastManagedProductId: String? = null

        override fun loadManagedProduct(productId: String) {
            calls += "loadManagedProduct:$productId"
        }

        override fun lastManagedProductId(): String? = lastManagedProductId
    }

    private class FakeMenuPort : ProductFlowMenuPort {
        val calls = mutableListOf<String>()

        override fun openProducts() {
            calls += "openProducts"
        }

        override fun openProductManage() {
            calls += "openProductManage"
        }

        override fun openProductDetail() {
            calls += "openProductDetail"
        }

        override fun openUserProfileDetail() {
            calls += "openUserProfileDetail"
        }
    }
}
