package com.preetanshu.postlyandroidcompose.di

import com.preetanshu.postlyandroidcompose.services.ImageLoaderService
import com.preetanshu.postlyandroidcompose.services.ImageLoaderServiceImplementation
import com.preetanshu.postlyandroidcompose.services.NetworkService
import com.preetanshu.postlyandroidcompose.services.NetworkServiceImplementation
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