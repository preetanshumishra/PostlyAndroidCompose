package com.preetanshumishra.postlyandroidcompose.di

import com.preetanshumishra.postlyandroidcompose.root.MainActivity
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class])
interface AppComponent {
    fun inject(activity: MainActivity)
}