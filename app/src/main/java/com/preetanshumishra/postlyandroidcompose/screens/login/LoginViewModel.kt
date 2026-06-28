package com.preetanshumishra.postlyandroidcompose.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.preetanshumishra.postlyandroidcompose.services.NetworkException
import com.preetanshumishra.postlyandroidcompose.services.NetworkService
import kotlinx.coroutines.launch

class LoginViewModel(
    private val networkService: NetworkService)
    : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEvent(event: LoginEvent) {

        when(event) {
            is LoginEvent.UsernameChanged -> {
                uiState = uiState.copy(username = event.value)
            }
            is LoginEvent.PasswordChanged -> {
                uiState = uiState.copy(password = event.value)
            }
            is LoginEvent.LoginClicked -> {
                login(
                    username = uiState.username,
                    password = uiState.password,
                    isGuest = false
                )
            }
            is LoginEvent.ContinueAsGuestClicked -> {
                uiState = uiState.copy(
                    username = "",
                    password = "",
                    isGuest = true
                )
                login(
                    username = "",
                    password = "",
                    isGuest = true
                )
            }
        }
    }

    private fun login(username: String, password: String, isGuest: Boolean = false) {

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                isLoginSuccessful = false
            )

            try {
                val token = networkService.fetchUserToken(username, password)

                uiState = uiState.copy(
                    isLoading = false,
                    token = token,
                    isGuest = isGuest,
                    isLoginSuccessful = true
                )
            } catch (exception: NetworkException) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Network error occurred.",
                    isLoginSuccessful = false
                )
            } catch (exception: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Something went wrong.",
                    isLoginSuccessful = false
                )
            }
        }
    }
}