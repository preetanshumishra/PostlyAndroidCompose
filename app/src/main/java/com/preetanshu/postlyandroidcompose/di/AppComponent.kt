package com.preetanshu.postlyandroidcompose.di

import com.preetanshu.postlyandroidcompose.root.MainActivity
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class])
interface AppComponent {
    fun inject(activity: MainActivity)
}