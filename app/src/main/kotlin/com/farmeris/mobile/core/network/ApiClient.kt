package com.farmeris.mobile.core.network

import android.util.Log
import com.farmeris.mobile.BuildConfig
import com.farmeris.mobile.admin.api.AdminApi
import com.farmeris.mobile.auth.api.AuthApi
import com.farmeris.mobile.products.owner.api.OwnerProductsApi
import com.farmeris.mobile.userprofile.api.UserProfileApi
import com.farmeris.mobile.products.viewer.api.ViewerProductsApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor { message ->
            Log.d("FarmerisApi", message)
        }.apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
            redactHeader("Cookie")
            redactHeader("X-CSRF-Token")
        }
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthHeadersInterceptor())
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val viewerProductsApi: ViewerProductsApi by lazy {
        retrofit.create(ViewerProductsApi::class.java)
    }

    val ownerProductsApi: OwnerProductsApi by lazy {
        retrofit.create(OwnerProductsApi::class.java)
    }

    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }

    val userProfileApi: UserProfileApi by lazy {
        retrofit.create(UserProfileApi::class.java)
    }

    val adminApi: AdminApi by lazy {
        retrofit.create(AdminApi::class.java)
    }
}
