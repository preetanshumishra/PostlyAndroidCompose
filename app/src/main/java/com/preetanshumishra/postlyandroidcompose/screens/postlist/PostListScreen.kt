package com.preetanshumishra.postlyandroidcompose.screens.postlist

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.preetanshumishra.postlyandroidcompose.screens.userinfo.UserInfoSheet
import com.preetanshumishra.postlyandroidcompose.services.ImageLoaderService
import com.preetanshumishra.postlyandroidcompose.services.NetworkService
import com.preetanshumishra.postlyandroidcompose.ui.theme.PostlyAndroidComposeTheme
import com.preetanshumishra.postlyandroidcompose.ui.theme.PostlyBlue

@Composable
fun PostListScreen(
    token: String,
    isGuest: Boolean,
    networkService: NetworkService,
    imageLoaderService: ImageLoaderService,
    onNavigateBack: () -> Unit
) {
    val postListViewModel: PostListViewModel = viewModel(
        factory = PostListViewModelFactory(
            token = token,
            networkService = networkService,
            isGuest = isGuest
        )
    )

    LaunchedEffect(Unit) {
        postListViewModel.onEvent(PostListEvent.LoadPosts)
    }

    PostListContent(
        uiState = postListViewModel.uiState,
        isGuest = postListViewModel.isGuest,
        imageLoaderService = imageLoaderService,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostListContent(
    uiState: PostListUiState,
    isGuest: Boolean,
    imageLoaderService: ImageLoaderService,
    onNavigateBack: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }
    var pendingNavigateBack by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<PostItem?>(null) }

    selectedItem?.let { item ->
        UserInfoSheet(
            username = item.username,
            avatarUrl = item.avatarUrl,
            email = item.userEmail,
            imageLoaderService = imageLoaderService,
            onDismiss = { selectedItem = null }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            text = { Text("Thank you for trialing this app") },
            confirmButton = {
                TextButton(onClick = { pendingNavigateBack = true }) {
                    Text("OK")
                }
            }
        )
    }

    if (pendingNavigateBack) {
        LaunchedEffect(Unit) {
            showExitDialog = false
            kotlinx.coroutines.delay(300)
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Posts") },
                actions = {
                    TextButton(onClick = {
                        if (isGuest) {
                            showExitDialog = true
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Text(if (isGuest) "Exit" else "Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = uiState.errorMessage)
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    items(uiState.displayItems, key = { it.postId }) { postItem ->
                        PostItemRow(
                            item = postItem,
                            imageLoaderService = imageLoaderService,
                            onClick = { selectedItem = postItem }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun PostItemRow(
    item: PostItem,
    imageLoaderService: ImageLoaderService,
    onClick: () -> Unit
) {
    var bitmap by remember(item.avatarUrl) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.avatarUrl) {
        if (item.avatarUrl.isNotEmpty()) {
            bitmap = imageLoaderService.loadBitmap(item.avatarUrl)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "${item.username} avatar",
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .clickable { onClick() },
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Default avatar",
                modifier = Modifier
                    .size(60.dp)
                    .clickable { onClick() },
                tint = Color.LightGray
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.username,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = PostlyBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { onClick() }
            )

            Text(
                text = item.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = item.body,
                fontSize = 14.sp,
                color = Color.Gray,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private val sampleItems = listOf(
    PostItem(
        postId = 1,
        userId = 1,
        title = "Getting started with Jetpack Compose",
        body = "Jetpack Compose is a modern toolkit for building native Android UI. It simplifies and accelerates UI development on Android.",
        username = "Bret",
        avatarUrl = "",
        userEmail = "sincere@april.biz"
    ),
    PostItem(
        postId = 2,
        userId = 2,
        title = "Understanding Kotlin coroutines",
        body = "Coroutines are a great way to handle asynchronous programming in Kotlin. They make your code cleaner and easier to read.",
        username = "Antonette",
        avatarUrl = "",
        userEmail = "shanna@melissa.tv"
    ),
    PostItem(
        postId = 3,
        userId = 1,
        title = "Best practices for MVVM architecture",
        body = "The Model-View-ViewModel pattern helps separate concerns in your Android app, making it more testable and maintainable.",
        username = "Bret",
        avatarUrl = "",
        userEmail = "sincere@april.biz"
    )
)

private val noOpImageLoader = object : ImageLoaderService {
    override suspend fun loadBitmap(url: String): Bitmap? = null
}

@Preview(showBackground = true)
@Composable
private fun PostListScreenPreview() {
    PostlyAndroidComposeTheme {
        PostListContent(
            uiState = PostListUiState(displayItems = sampleItems),
            isGuest = false,
            imageLoaderService = noOpImageLoader,
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Guest")
@Composable
private fun PostListScreenGuestPreview() {
    PostlyAndroidComposeTheme {
        PostListContent(
            uiState = PostListUiState(displayItems = sampleItems),
            isGuest = true,
            imageLoaderService = noOpImageLoader,
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun PostListScreenLoadingPreview() {
    PostlyAndroidComposeTheme {
        PostListContent(
            uiState = PostListUiState(isLoading = true),
            isGuest = false,
            imageLoaderService = noOpImageLoader,
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun PostListScreenErrorPreview() {
    PostlyAndroidComposeTheme {
        PostListContent(
            uiState = PostListUiState(errorMessage = "The request failed with status code 401."),
            isGuest = false,
            imageLoaderService = noOpImageLoader,
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Post Item Row")
@Composable
private fun PostItemRowPreview() {
    PostlyAndroidComposeTheme {
        PostItemRow(
            item = sampleItems.first(),
            imageLoaderService = noOpImageLoader,
            onClick = {}
        )
    }
}