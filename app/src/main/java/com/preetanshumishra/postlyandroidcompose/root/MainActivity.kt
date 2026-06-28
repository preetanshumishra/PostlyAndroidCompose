package com.preetanshumishra.postlyandroidcompose.root

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.preetanshumishra.postlyandroidcompose.PostlyApplication
import com.preetanshumishra.postlyandroidcompose.screens.login.LoginScreen
import com.preetanshumishra.postlyandroidcompose.screens.login.LoginViewModel
import com.preetanshumishra.postlyandroidcompose.screens.login.LoginViewModelFactory
import com.preetanshumishra.postlyandroidcompose.screens.postlist.PostListScreen
import com.preetanshumishra.postlyandroidcompose.services.ImageLoaderService
import com.preetanshumishra.postlyandroidcompose.services.NetworkService
import com.preetanshumishra.postlyandroidcompose.ui.theme.PostlyAndroidComposeTheme
import javax.inject.Inject

class MainActivity : ComponentActivity() {

    companion object {
        private const val TOKEN_ARGUMENT = "token"
        private const val IS_GUEST_ARGUMENT = "is_guest"
        private const val LOGIN_ROUTE = "login"
        private const val POST_LIST_ROUTE = "post_list/{${TOKEN_ARGUMENT}}/{${IS_GUEST_ARGUMENT}}"
    }

    @Inject lateinit var networkService: NetworkService
    @Inject lateinit var imageLoaderService: ImageLoaderService

    override fun onCreate(savedInstanceState: Bundle?) {
        (application as PostlyApplication).appComponent.inject(this)
        super.onCreate(savedInstanceState)

        setContent {
            PostlyAndroidComposeTheme {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = LOGIN_ROUTE
                ) {
                    composable(route = LOGIN_ROUTE) {
                        val loginViewModel: LoginViewModel =
                            viewModel(factory = LoginViewModelFactory(networkService))

                        LaunchedEffect(
                            loginViewModel.uiState.isLoginSuccessful,
                            loginViewModel.uiState.token
                        ) {
                            val token = loginViewModel.uiState.token
                            val isGuest = loginViewModel.uiState.isGuest
                            if (loginViewModel.uiState.isLoginSuccessful && token != null) {
                                navController.navigate("post_list/${Uri.encode(token)}/$isGuest") {
                                    popUpTo(LOGIN_ROUTE) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }

                        LoginScreen(uiState = loginViewModel.uiState, onEvent = loginViewModel::onEvent)
                    }

                    composable(route = POST_LIST_ROUTE,
                        arguments = listOf(
                            navArgument(TOKEN_ARGUMENT) { type = NavType.StringType },
                            navArgument(IS_GUEST_ARGUMENT) { type = NavType.BoolType }
                        )) { backStackEntry ->
                        val token = backStackEntry.arguments?.getString(TOKEN_ARGUMENT)?.let(Uri::decode).orEmpty()
                        val isGuest = backStackEntry.arguments?.getBoolean(IS_GUEST_ARGUMENT) ?: false
                        PostListScreen(
                            token = token,
                            isGuest = isGuest,
                            networkService = networkService,
                            imageLoaderService = imageLoaderService,
                            onNavigateBack = {
                                navController.navigate(LOGIN_ROUTE) {
                                    popUpTo(POST_LIST_ROUTE) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}