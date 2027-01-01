package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.UserProfile
import com.example.ui.theme.calligraphicArabicStyle
import java.io.File

@Composable
fun ProfileAvatar(
    profile: UserProfile,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val avatarFile = remember(profile.avatarPath, profile.avatarVersion) {
        if (profile.avatarPath.isNotBlank()) {
            File(profile.avatarPath).takeIf { it.isFile && it.length() > 0L }
        } else {
            null
        }
    }
    val imageRequest = remember(context, avatarFile, profile.avatarVersion) {
        avatarFile?.let { file ->
            val cacheKey = "profile_avatar_${file.absolutePath}_${profile.avatarVersion}_${file.lastModified()}"
            ImageRequest.Builder(context)
                .data(file)
                .memoryCacheKey(cacheKey)
                .diskCacheKey(cacheKey)
                .crossfade(180)
                .build()
        }
    }

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = modifier.size(size)
    ) {
        if (imageRequest != null) {
            SubcomposeAsyncImage(
                model = imageRequest,
                contentDescription = stringResource(R.string.cd_profile_avatar),
                contentScale = ContentScale.Crop,
                loading = { AvatarFallbackInitial(profile = profile, size = size) },
                error = { AvatarFallbackInitial(profile = profile, size = size) },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            AvatarFallbackInitial(profile = profile, size = size)
        }
    }
}

@Composable
private fun AvatarFallbackInitial(
    profile: UserProfile,
    size: Dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        val initial = profile.name.trim().firstOrNull()?.uppercaseChar()?.toString()
        if (initial != null) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            Text(
                text = "ب",
                style = calligraphicArabicStyle(sizeSp = size.value * 0.62f),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun TopCornerProfileButton(
    profile: UserProfile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.testTag("top_corner_profile_button")
    ) {
        ProfileAvatar(profile = profile, size = 36.dp)
    }
}
