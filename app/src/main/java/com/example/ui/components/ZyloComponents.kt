package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun resolveDrawableRes(key: String): Int = when (key) {
    "neon_city" -> R.drawable.img_feed_neon_city_1796629959978
    "studio_vibe" -> R.drawable.img_feed_studio_vibe_1796629961370
    "travel_sunset" -> R.drawable.img_feed_travel_sunset_1796629960964
    "dance_stage" -> R.drawable.img_reel_dance_stage_1796629959979
    else -> R.drawable.img_feed_neon_city_1796629959978
}

val zyloCameraFilters = listOf(
    "Original",
    "Royal Purple",
    "Neon Tokyo",
    "Lavender Glow",
    "Cyber Pink",
    "Golden Hour",
    "Noir"
)

fun filterColorMatrix(filterName: String): ColorFilter? {
    val matrix = when (filterName) {
        "Royal Purple" -> ColorMatrix(
            floatArrayOf(
                1.05f, 0f, 0.12f, 0f, 10f,
                0f, 0.85f, 0.05f, 0f, 0f,
                0.18f, 0.05f, 1.25f, 0f, 18f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        "Neon Tokyo" -> ColorMatrix().apply { setToSaturation(1.45f) }
        "Lavender Glow" -> ColorMatrix(
            floatArrayOf(
                1.1f, 0.05f, 0.1f, 0f, 18f,
                0.05f, 0.95f, 0.08f, 0f, 10f,
                0.12f, 0.08f, 1.2f, 0f, 24f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        "Cyber Pink" -> ColorMatrix(
            floatArrayOf(
                1.28f, 0f, 0.15f, 0f, 12f,
                0f, 0.82f, 0.05f, 0f, 0f,
                0.15f, 0f, 1.15f, 0f, 15f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        "Golden Hour" -> ColorMatrix(
            floatArrayOf(
                1.22f, 0.08f, 0f, 0f, 16f,
                0.04f, 1.08f, 0f, 0f, 8f,
                0f, 0f, 0.82f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        "Noir" -> ColorMatrix().apply { setToSaturation(0f) }
        else -> return null
    }
    return ColorFilter.colorMatrix(matrix)
}

@Composable
fun ZyloAvatar(
    name: String,
    size: Dp = 42.dp,
    imageUri: String? = null,
    hasStoryRing: Boolean = true,
    isCloseFriends: Boolean = false,
    accentColor: Color = ZyloElectricViolet,
    onClick: (() -> Unit)? = null
) {
    val ringColors = if (isCloseFriends) ZyloCloseFriendsGradient else ZyloStoryGradient
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "Z"

    Box(
        modifier = Modifier
            .size(size + if (hasStoryRing) 6.dp else 0.dp)
            .then(
                if (hasStoryRing) {
                    Modifier.border(
                        width = 2.5.dp,
                        brush = Brush.linearGradient(ringColors),
                        shape = CircleShape
                    )
                } else Modifier
            )
            .padding(if (hasStoryRing) 4.dp else 0.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(accentColor, ZyloNeonOrchid)
                )
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUri.isNullOrBlank()) {
            AsyncImage(
                model = imageUri,
                contentDescription = "$name avatar",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = initial,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.4f).sp
            )
        }
    }
}

@Composable
fun ZyloMediaCanvas(
    drawableKey: String,
    imageUri: String?,
    filterName: String,
    isVideo: Boolean,
    durationLabel: String,
    musicTitle: String,
    stickerText: String?,
    productTitle: String?,
    productPrice: String?,
    isCloseFriends: Boolean,
    isRemix: Boolean,
    remixFromHandle: String?,
    modifier: Modifier = Modifier,
    onDoubleTapLike: () -> Unit = {},
    onProductTagClick: () -> Unit = {}
) {
    var showHeartBurst by remember { mutableStateOf(false) }
    var isPlayingVideo by remember { mutableStateOf(false) }
    var isVideoMuted by remember { mutableStateOf(false) }
    val heartScale = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val colorFilter = remember(filterName) { filterColorMatrix(filterName) }

    // Video playback simulated progress bar when playing (#3 Video dekhna)
    var videoProgress by remember { mutableFloatStateOf(0.28f) }
    LaunchedEffect(isPlayingVideo) {
        while (isPlayingVideo) {
            delay(120)
            videoProgress = if (videoProgress >= 1f) 0f else videoProgress + 0.02f
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3.4f)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        onDoubleTapLike()
                        showHeartBurst = true
                        scope.launch {
                            heartScale.snapTo(0.3f)
                            heartScale.animateTo(1.25f, spring(dampingRatio = 0.5f))
                            delay(420)
                            showHeartBurst = false
                        }
                    },
                    onTap = {
                        if (isVideo) isPlayingVideo = !isPlayingVideo
                    }
                )
            }
    ) {
        if (!imageUri.isNullOrBlank()) {
            AsyncImage(
                model = imageUri,
                contentDescription = "Post media",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter
            )
        } else {
            Image(
                painter = painterResource(id = resolveDrawableRes(drawableKey)),
                contentDescription = "Post media",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter
            )
        }

        // Top badges row (Close Friends #21, Remix #54, Filter #20, Video badge #3)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isCloseFriends) {
                Surface(
                    color = ZyloCloseFriendGreen.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Star, null, tint = Color.White, modifier = Modifier.size(12.dp))
                        Text("Close Friends", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (isRemix && !remixFromHandle.isNullOrBlank()) {
                Surface(
                    color = ZyloElectricViolet.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        "Remix • $remixFromHandle",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (filterName != "Original") {
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        filterName,
                        color = ZyloSoftLavender,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Video player controls overlay (#3 Video dekhna)
        if (isVideo) {
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text(durationLabel, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (!isPlayingVideo) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(ZyloElectricViolet.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "Play video",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            } else {
                // Playing video bottom progress bar + mute toggle
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Playing • $durationLabel", color = Color.White, fontSize = 11.sp)
                        IconButton(
                            onClick = { isVideoMuted = !isVideoMuted },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                if (isVideoMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = "Toggle audio",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { videoProgress },
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(4.dp)),
                        color = ZyloNeonOrchid,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                }
            }
        }

        // Sticker badge (#36)
        if (!stickerText.isNullOrBlank()) {
            Surface(
                color = ZyloHotMagenta.copy(alpha = 0.92f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = if (isPlayingVideo) 48.dp else 10.dp)
            ) {
                Text(
                    text = "✨ $stickerText",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Product Tag pill (#45)
        if (!productTitle.isNullOrBlank()) {
            Surface(
                onClick = onProductTagClick,
                color = Color.Black.copy(alpha = 0.72f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 10.dp, bottom = if (isPlayingVideo) 48.dp else 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Default.ShoppingBag, null, tint = ZyloGoldCoin, modifier = Modifier.size(14.dp))
                    Text(
                        text = "$productTitle • ${productPrice ?: "Shop"}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Double-tap heart animation
        AnimatedVisibility(
            visible = showHeartBurst,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                Icons.Default.Favorite,
                contentDescription = null,
                tint = ZyloHotMagenta,
                modifier = Modifier
                    .size(92.dp)
                    .scale(heartScale.value)
            )
        }
    }
}

@Composable
fun ZyloTopAppBar(
    currentAccount: AccountEntity?,
    unreadNotifications: Int,
    activeModeLabel: String?,
    onLogoClick: () -> Unit,
    onVoiceCommandClick: () -> Unit,
    onCreateClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onMessengerClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onLogoClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("zylo_logo_switcher")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.zylo_user_logo),
                    contentDescription = "ZYLO logo",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "ZYLO",
                    style = TextStyle(
                        fontFamily = ZyloLogoFontFamily,
                        fontSize = 26.sp,
                        brush = Brush.linearGradient(
                            listOf(ZyloElectricViolet, ZyloNeonOrchid, ZyloHotMagenta)
                        )
                    )
                )
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = "Switch account",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                if (!activeModeLabel.isNullOrBlank()) {
                    Spacer(Modifier.width(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = activeModeLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onVoiceCommandClick,
                    modifier = Modifier.testTag("voice_command_btn")
                ) {
                    Icon(
                        Icons.Outlined.Mic,
                        contentDescription = "Voice App Control",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onCreateClick,
                    modifier = Modifier.testTag("create_menu_btn")
                ) {
                    Icon(
                        Icons.Outlined.AddBox,
                        contentDescription = "Create post, story, live",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box {
                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.testTag("notifications_btn")
                    ) {
                        Icon(
                            Icons.Outlined.FavoriteBorder,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (unreadNotifications > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 8.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(ZyloHotMagenta)
                        )
                    }
                }
                IconButton(
                    onClick = onMessengerClick,
                    modifier = Modifier.testTag("messenger_btn")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "DM & Chat",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun CommentsDialog(
    post: PostEntity,
    comments: List<CommentEntity>,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Comments (${comments.size})") },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(comments) { c ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(c.authorHandle, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                Text(c.text, fontSize = 13.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Write a comment...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (input.isNotBlank()) {
                    onAddComment(input)
                    input = ""
                }
            }) {
                Text("Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun SharePostDialog(
    post: PostEntity,
    threads: List<ChatThreadEntity>,
    onSendToThread: (ChatThreadEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share Post") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Send directly in ZYLO Chat or Offline Mesh:", fontSize = 13.sp)
                threads.take(4).forEach { thread ->
                    Surface(
                        onClick = {
                            onSendToThread(thread)
                            onDismiss()
                        },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(thread.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(thread.threadType, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            Icon(Icons.AutoMirrored.Filled.Send, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${post.authorName} on ZYLO: ${post.caption} ${post.hashtags}")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share Externally")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
fun QrCodeCanvas(handle: String, modifier: Modifier = Modifier) {
    val seed = remember(handle) { handle.hashCode() }
    Canvas(modifier = modifier.size(180.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(14.dp)) {
        val grid = 15
        val cell = size.width / grid
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val isCornerFinder = (r < 4 && c < 4) || (r < 4 && c >= grid - 4) || (r >= grid - 4 && c < 4)
                val fill = if (isCornerFinder) {
                    !((r == 1 || r == 2) && (c == 1 || c == 2 || c == grid - 3 || c == grid - 2)) &&
                        !((r == grid - 3 || r == grid - 2) && (c == 1 || c == 2))
                } else {
                    ((seed xor (r * 31 + c * 17)) and 1) == 0
                }
                if (fill) {
                    drawRect(
                        color = ZyloDeepPlum,
                        topLeft = Offset(c * cell, r * cell),
                        size = androidx.compose.ui.geometry.Size(cell * 0.92f, cell * 0.92f)
                    )
                }
            }
        }
    }
}
