package com.preetanshumishra.postlyandroidcompose.screens.postlist

data class PostListUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val displayItems: List<PostItem> = emptyList()
)

data class PostItem(
    val postId: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val username: String,
    val avatarUrl: String,
    val userEmail: String
)