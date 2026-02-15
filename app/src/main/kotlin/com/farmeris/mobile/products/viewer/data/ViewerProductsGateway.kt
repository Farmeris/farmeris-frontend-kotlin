package com.farmeris.mobile.products.viewer.data

import com.farmeris.mobile.products.model.ProductDetail
import com.farmeris.mobile.products.model.ProductListItem

interface ViewerProductsGateway {
    suspend fun listAllProducts(): Result<List<ProductListItem>>

    suspend fun getDetail(productId: String): Result<ProductDetail>

    suspend fun listBySeller(userId: String): Result<List<ProductListItem>>
}
