package com.preetanshumishra.postlyandroidcompose.di

import com.preetanshumishra.postlyandroidcompose.services.ImageLoaderService
import com.preetanshumishra.postlyandroidcompose.services.ImageLoaderServiceImplementation
import com.preetanshumishra.postlyandroidcompose.services.NetworkService
import com.preetanshumishra.postlyandroidcompose.services.NetworkServiceImplementation
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class AppModule {

    @Provides
    @Singleton
    fun provideNetworkService(): NetworkService = NetworkServiceImplementation()

    @Provides
    @Singleton
    fun provideImageLoadingService(): ImageLoaderService = ImageLoaderServiceImplementation()
}