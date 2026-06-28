package com.preetanshumishra.postlyandroidcompose.screens.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.preetanshumishra.postlyandroidcompose.ui.theme.PostlyAndroidComposeTheme

sealed interface FeedItem {
    val id: Int

    data class TextPost(
        override val id: Int,
        val author: String,
        val body: String
    ) : FeedItem

    data class ImagePost(
        override val id: Int,
        val author: String,
        val caption: String,
        val imageUrl: String
    ) : FeedItem
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(items: List<FeedItem>) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Feed") })
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            items(items, key = { it.id }) { item ->
                when (item) {
                    is FeedItem.TextPost -> TextPostRow(item)
                    is FeedItem.ImagePost -> ImagePostRow(item)
                }
            }
        }
    }
}

@Composable
fun TextPostRow(item: FeedItem.TextPost) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = item.author,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.body,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun ImagePostRow(item: FeedItem.ImagePost) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.imageUrl, color = Color.White, fontSize = 12.sp)
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = item.author,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.caption,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

private val sampleItems = listOf(
    FeedItem.TextPost(id = 1, author = "Alice", body = "Hello world! This is my first post."),
    FeedItem.ImagePost(id = 2, author = "Bob", caption = "Beautiful sunset", imageUrl = "https://example.com/sunset.jpg"),
    FeedItem.TextPost(id = 3, author = "Charlie", body = "Clean Architecture is great for large projects."),
    FeedItem.ImagePost(id = 4, author = "Diana", caption = "My cat sleeping", imageUrl = "https://example.com/cat.jpg"),
    FeedItem.TextPost(id = 5, author = "Eve", body = "SOLID principles really help with maintainability."),
    FeedItem.ImagePost(id = 6, author = "Frank", caption = "Mountain hike", imageUrl = "https://example.com/mountain.jpg"),
    FeedItem.TextPost(id = 7, author = "Grace", body = "Just learned about Kotlin coroutines. Mind blown!"),
    FeedItem.ImagePost(id = 8, author = "Hank", caption = "New office setup", imageUrl = "https://example.com/desk.jpg")
)

@Preview(showBackground = true)
@Composable
private fun FeedScreenPreview() {
    PostlyAndroidComposeTheme {
        FeedScreen(items = sampleItems)
    }
}

@Preview(showBackground = true, name = "Text Post")
@Composable
private fun TextPostRowPreview() {
    PostlyAndroidComposeTheme {
        TextPostRow(item = sampleItems[0] as FeedItem.TextPost)
    }
}

@Preview(showBackground = true, name = "Image Post")
@Composable
private fun ImagePostRowPreview() {
    PostlyAndroidComposeTheme {
        ImagePostRow(item = sampleItems[1] as FeedItem.ImagePost)
    }
}
