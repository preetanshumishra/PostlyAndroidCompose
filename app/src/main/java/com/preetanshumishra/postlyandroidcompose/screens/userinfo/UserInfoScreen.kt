package com.preetanshumishra.postlyandroidcompose.screens.userinfo

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.preetanshumishra.postlyandroidcompose.services.ImageLoaderService
import com.preetanshumishra.postlyandroidcompose.ui.theme.PostlyAndroidComposeTheme
import com.preetanshumishra.postlyandroidcompose.utilities.EmailValidator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserInfoSheet(
    username: String,
    avatarUrl: String,
    email: String,
    imageLoaderService: ImageLoaderService,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var bitmap by remember(avatarUrl) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(avatarUrl) {
        if (avatarUrl.isNotEmpty()) {
            bitmap = imageLoaderService.loadBitmap(avatarUrl)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        UserInfoContent(
            username = username,
            email = email,
            bitmap = bitmap
        )
    }
}

@Composable
fun UserInfoContent(
    username: String,
    email: String,
    bitmap: Bitmap?
) {
    val isValidEmail = EmailValidator.isValidDomain(email)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 32.dp, end = 32.dp, bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Avatar
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "$username avatar",
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Default avatar",
                modifier = Modifier.size(100.dp),
                tint = Color.LightGray
            )
        }

        // Username
        Text(
            text = username,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )

        // Email with warning icon
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = email,
                fontSize = 16.sp,
                color = Color.Gray
            )

            if (!isValidEmail) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Invalid email domain",
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFFFFCC00)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun UserInfoContentPreview() {
    PostlyAndroidComposeTheme {
        UserInfoContent(
            username = "Bret",
            email = "sincere@april.com",
            bitmap = null
        )
    }
}

@Preview(showBackground = true, name = "Invalid Email")
@Composable
private fun UserInfoContentInvalidEmailPreview() {
    PostlyAndroidComposeTheme {
        UserInfoContent(
            username = "Antonette",
            email = "shanna@melissa.tv",
            bitmap = null
        )
    }
}