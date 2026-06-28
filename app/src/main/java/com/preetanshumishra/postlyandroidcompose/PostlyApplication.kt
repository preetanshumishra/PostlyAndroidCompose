package com.preetanshumishra.postlyandroidcompose

import android.app.Application
import com.preetanshumishra.postlyandroidcompose.di.AppComponent
import com.preetanshumishra.postlyandroidcompose.di.DaggerAppComponent

class PostlyApplication: Application() {

    val appComponent: AppComponent by lazy {
        DaggerAppComponent.create()
    }
}