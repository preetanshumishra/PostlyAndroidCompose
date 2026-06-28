package com.preetanshumishra.postlyandroidcompose.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = PostlyBlue,
    secondary = PostlyGold,
    surface = PostlySurface
)

private val DarkColors = darkColorScheme(
    primary = PostlyGold,
    secondary = PostlyBlue
)

@Composable
fun PostlyAndroidComposeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}