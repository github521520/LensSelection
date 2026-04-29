package com.mindvision.lensapp.di

import com.mindvision.lensapp.data.repository.LensRepositoryImpl
import com.mindvision.lensapp.domain.repository.LensRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindLensRepository(impl: LensRepositoryImpl): LensRepository
}
