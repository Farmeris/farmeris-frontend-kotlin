package com.farmeris.mobile.di

import com.farmeris.mobile.auth.data.AuthGateway
import com.farmeris.mobile.auth.data.AuthRepository
import com.farmeris.mobile.core.session.DataStoreSessionRepository
import com.farmeris.mobile.core.session.SessionRepository
import com.farmeris.mobile.maps.data.MapsGateway
import com.farmeris.mobile.maps.data.MapsRepository
import com.farmeris.mobile.products.owner.data.OwnerProductsGateway
import com.farmeris.mobile.products.owner.data.OwnerProductsRepository
import com.farmeris.mobile.products.viewer.data.ViewerProductsGateway
import com.farmeris.mobile.products.viewer.data.ViewerProductsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingsModule {
    @Binds
    @Singleton
    abstract fun bindAuthGateway(repository: AuthRepository): AuthGateway

    @Binds
    @Singleton
    abstract fun bindViewerProductsGateway(repository: ViewerProductsRepository): ViewerProductsGateway

    @Binds
    @Singleton
    abstract fun bindOwnerProductsGateway(repository: OwnerProductsRepository): OwnerProductsGateway

    @Binds
    @Singleton
    abstract fun bindMapsGateway(repository: MapsRepository): MapsGateway

    @Binds
    @Singleton
    abstract fun bindSessionRepository(repository: DataStoreSessionRepository): SessionRepository
}
