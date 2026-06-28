package com.preetanshumishra.postlyandroidcompose.screens.postlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.preetanshumishra.postlyandroidcompose.services.NetworkException
import com.preetanshumishra.postlyandroidcompose.services.NetworkService
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class PostListViewModel(
    private val token: String,
    private val networkService: NetworkService,
    val isGuest: Boolean)
    : ViewModel() {

    var uiState by mutableStateOf(PostListUiState())
        private set

    fun onEvent(event: PostListEvent) {

        when (event) {
            PostListEvent.LoadPosts -> {
                loadPosts()
            }
            PostListEvent.RefreshPosts -> {
                loadPosts()
            }
        }
    }

    private fun loadPosts() {

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                supervisorScope {
                    val postsDeferred = async { networkService.fetchPosts(token) }
                    val usersDeferred = async { networkService.fetchUsers(token) }

                    val posts = postsDeferred.await()
                    val users = usersDeferred.await()

                    val userMap = users.associateBy { it.id }

                    val displayItems = posts.mapNotNull { post ->
                        val user = userMap[post.userId] ?: return@mapNotNull null
                        PostItem(
                            postId = post.id ?: return@mapNotNull null,
                            userId = post.userId ?: return@mapNotNull null,
                            title = post.title.orEmpty(),
                            body = post.body.orEmpty(),
                            username = user.username.orEmpty(),
                            avatarUrl = user.avatar.orEmpty(),
                            userEmail = user.email.orEmpty()
                        )
                    }

                    uiState = uiState.copy(
                        isLoading = false,
                        displayItems = displayItems,
                    )
                }
            } catch (exception: NetworkException) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Network error occurred."
                )
            } catch (exception: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Something went wrong"
                )
            }
        }
    }
}