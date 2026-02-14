package com.farmeris.mobile.admin.api

import com.farmeris.mobile.admin.model.AdminErrorResponseDto
import com.farmeris.mobile.admin.model.AdminUserDto
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AdminApi {
    @GET("admin/list_all_users/")
    suspend fun listAllUsers(): List<AdminUserDto>

    @POST("admin/verify-seller/{userId}")
    suspend fun verifySeller(@Path("userId") userId: String): AdminErrorResponseDto
}
