package com.preetanshumishra.postlyandroidcompose.screens.login

import androidx.lifecycle.ViewModelProvider
import com.preetanshumishra.postlyandroidcompose.services.NetworkService

class LoginViewModelFactory(
    private val networkService: NetworkService)
    : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST", "CAST_NEVER_SUCCEEDS")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(networkService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}