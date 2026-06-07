package com.preetanshu.postlyandroidcompose

import android.app.Application
import com.preetanshu.postlyandroidcompose.di.AppComponent
import com.preetanshu.postlyandroidcompose.di.DaggerAppComponent

class PostlyApplication: Application() {

    val appComponent: AppComponent by lazy {
        DaggerAppComponent.create()
    }
}