package com.farmeris.mobile.auth.api

import com.farmeris.mobile.auth.model.AuthResponseDto
import com.farmeris.mobile.auth.model.GoogleIdTokenAuthRequestDto
import com.farmeris.mobile.auth.model.LoginRequestDto
import com.farmeris.mobile.auth.model.RegisterRequestDto
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/oauth2/google/mobile")
    suspend fun loginWithGoogleIdToken(@Body payload: GoogleIdTokenAuthRequestDto): AuthResponseDto

    @POST("auth/login")
    suspend fun login(@Body payload: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body payload: RegisterRequestDto): AuthResponseDto

    @GET("auth/csrf-token")
    suspend fun getCsrfToken(): ResponseBody

    @POST("auth/logout")
    suspend fun logout(): ResponseBody
}
