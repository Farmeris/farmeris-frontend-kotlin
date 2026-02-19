package com.farmeris.mobile.di

import android.util.Log
import com.farmeris.mobile.BuildConfig
import com.farmeris.mobile.admin.api.AdminApi
import com.farmeris.mobile.auth.api.AuthApi
import com.farmeris.mobile.core.network.AuthHeadersInterceptor
import com.farmeris.mobile.core.serialization.JsonCodec
import com.farmeris.mobile.maps.api.MapsApi
import com.farmeris.mobile.products.owner.api.OwnerProductsApi
import com.farmeris.mobile.products.viewer.api.ViewerProductsApi
import com.farmeris.mobile.userprofile.api.UserProfileApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.logging.HttpLoggingInterceptor
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json {
        return JsonCodec.json
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor { message ->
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

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authHeadersInterceptor: AuthHeadersInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authHeadersInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json,
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideViewerProductsApi(retrofit: Retrofit): ViewerProductsApi {
        return retrofit.create(ViewerProductsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOwnerProductsApi(retrofit: Retrofit): OwnerProductsApi {
        return retrofit.create(OwnerProductsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUserProfileApi(retrofit: Retrofit): UserProfileApi {
        return retrofit.create(UserProfileApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMapsApi(retrofit: Retrofit): MapsApi {
        return retrofit.create(MapsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAdminApi(retrofit: Retrofit): AdminApi {
        return retrofit.create(AdminApi::class.java)
    }
}
