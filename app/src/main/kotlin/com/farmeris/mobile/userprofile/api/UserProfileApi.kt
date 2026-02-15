package com.farmeris.mobile.userprofile.api

import com.farmeris.mobile.auth.model.ErrorResponseDto
import com.farmeris.mobile.userprofile.model.PublicUserInfoDto
import com.farmeris.mobile.userprofile.model.UpsertUserInfoRequestDto
import com.farmeris.mobile.userprofile.model.UserInfoDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.PUT

interface UserProfileApi {
    @GET("users/list_all_users_public")
    suspend fun listAllUsersPublic(): List<PublicUserInfoDto>

    @GET("user-info/{userId}")
    suspend fun getUserInfoByUserId(@Path("userId") userId: String): UserInfoDto

    @POST("user_info/")
    suspend fun createOrUpdateMyUserInfo(@Body payload: UpsertUserInfoRequestDto): UserInfoDto

    @PUT("user_info/")
    suspend fun updateMyUserInfo(@Body payload: UpsertUserInfoRequestDto): UserInfoDto

    @DELETE("user_info/")
    suspend fun deleteMyUserInfo(): ErrorResponseDto
}
