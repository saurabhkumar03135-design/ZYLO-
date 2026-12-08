package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.ChatThreadEntity
import com.example.data.local.PostEntity
import com.example.ui.components.SharePostDialog
import com.example.ui.components.ZyloAvatar
import com.example.ui.components.filterColorMatrix
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.ZyloElectricViolet
import com.example.ui.theme.ZyloGoldCoin
import com.example.ui.theme.ZyloHotMagenta
import com.example.ui.theme.ZyloNeonOrchid
import kotlinx.coroutines.delay

enum class ReelsTvMode(val label: String) {
    REELS("Reels"),
    TRIAL_REELS("Trial Reels"),
    ZYLO_TV("ZYLO TV")
}

@Composable
fun ReelsAndTvScreen(
    posts: List<PostEntity>,
    threads: List<ChatThreadEntity>,
    onLike: (PostEntity) -> Unit,
    onComment: (PostEntity) -> Unit,
    onSave: (PostEntity) -> Unit,
    onFollow: (PostEntity) -> Unit,
    onRemix: (PostEntity) -> Unit,
    onSendShareToThread: (PostEntity, ChatThreadEntity) -> Unit,
    onOpenCreatorStudio: () -> Unit
) {
    var mode by remember { mutableStateOf(ReelsTvMode.REELS) }
    var shareTarget by remember { mutableStateOf<PostEntity?>(null) }

    val reelsList = remember(posts, mode) {
        when (mode) {
            ReelsTvMode.REELS -> posts.filter { !it.isArchived && (it.isReel || it.isVideo) && !it.isZyloTv }
            ReelsTvMode.TRIAL_REELS -> posts.filter { !it.isArchived && it.isTrialReel }
            ReelsTvMode.ZYLO_TV -> posts.filter { !it.isArchived && it.isZyloTv }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF07030F))) {
        when (mode) {
            ReelsTvMode.ZYLO_TV -> {
                ZyloTvFeed(
                    episodes = reelsList,
                    onLike = onLike,
                    onComment = onComment,
                    onSave = onSave,
                    onShare = { shareTarget = it },
                    onCreateEpisode = onOpenCreatorStudio
                )
            }
            else -> {
                if (reelsList.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("No ${mode.label} yet!", color = Color.White, fontWeight = FontWeight.Bold)
                            Button(onClick = onOpenCreatorStudio) {
                                Text("Create ${mode.label}")
                            }
                        }
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { reelsList.size })
                    VerticalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { index ->
                        val reel = reelsList[index]
                        ReelFullPageCard(
                            post = reel,
                            onLike = { onLike(reel) },
                            onComment = { onComment(reel) },
                            onShare = { shareTarget = reel },
                            onSave = { onSave(reel) },
                            onFollow = { onFollow(reel) },
                            onRemix = { onRemix(reel) }
                        )
                    }
                }
            }
        }

        // Top Mode Switcher Overlay (Reels / Trial Reels / ZYLO TV)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ReelsTvMode.entries.forEach { tab ->
                val selected = tab == mode
                Surface(
                    onClick = { mode = tab },
                    color = if (selected) ZyloElectricViolet else Color.Transparent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("reels_mode_${tab.name.lowercase()}")
                ) {
                    Text(
                        text = tab.label,
                        color = Color.White,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }

    shareTarget?.let { post ->
        SharePostDialog(
            post = post,
            threads = threads,
            onSendToThread = { thread -> onSendShareToThread(post, thread) },
            onDismiss = { shareTarget = null }
        )
    }
}

@Composable
private fun ReelFullPageCard(
    post: PostEntity,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onFollow: () -> Unit,
    onRemix: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.15f) }
    val infiniteTransition = rememberInfiniteTransition(label = "disc")
    val discAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart),
        label = "discRotation"
    )

    LaunchedEffect(isPlaying, post.id) {
        while (isPlaying) {
            delay(150)
            progress = if (progress >= 1f) 0f else progress + 0.015f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { isPlaying = !isPlaying }
    ) {
        if (!post.imageUri.isNullOrBlank()) {
            AsyncImage(
                model = post.imageUri,
                contentDescription = post.caption,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                colorFilter = filterColorMatrix(post.filterName)
            )
        } else {
            Image(
                painter = painterResource(resolveDrawableRes(post.drawableKey)),
                contentDescription = post.caption,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                colorFilter = filterColorMatrix(post.filterName)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        if (!isPlaying) {
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = "Paused",
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(72.dp).align(Alignment.Center)
            )
        }

        // Right Action Stack
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onLike) {
                    Icon(
                        if (post.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like Reel",
                        tint = if (post.isLiked) ZyloHotMagenta else Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text("${post.likesCount}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onComment) {
                    Icon(Icons.Outlined.ChatBubbleOutline, "Comment", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Text("${post.commentsCount}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            IconButton(onClick = onShare) {
                Icon(Icons.AutoMirrored.Filled.Send, "Share", tint = Color.White, modifier = Modifier.size(26.dp))
            }

            IconButton(onClick = onSave) {
                Icon(
                    if (post.isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    "Save",
                    tint = if (post.isSaved) ZyloElectricViolet else Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onRemix) {
                    Icon(Icons.Default.AutoFixHigh, "Remix Reel", tint = ZyloNeonOrchid, modifier = Modifier.size(26.dp))
                }
                Text("Remix", color = Color.White, fontSize = 11.sp)
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .rotate(if (isPlaying) discAngle else 0f)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ZyloElectricViolet, ZyloHotMagenta))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.MusicNote, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        // Bottom Left Info
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, end = 80.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (post.isTrialReel) {
                Surface(color = ZyloGoldCoin.copy(alpha = 0.9f), shape = RoundedCornerShape(50)) {
                    Text(
                        "TRIAL REEL • Testing with non-followers",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZyloAvatar(name = post.authorName, size = 38.dp)
                Text(post.authorHandle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedButton(
                    onClick = onFollow,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(if (post.isFollowingAuthor) "Following" else "Follow", color = Color.White, fontSize = 11.sp)
                }
            }

            Text(post.caption, color = Color.White, fontSize = 13.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.MusicNote, null, tint = ZyloNeonOrchid, modifier = Modifier.size(14.dp))
                Text(post.musicTitle, color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(2.5.dp),
                color = ZyloNeonOrchid,
                trackColor = Color.White.copy(alpha = 0.25f)
            )
        }
    }
}

@Composable
private fun ZyloTvFeed(
    episodes: List<PostEntity>,
    onLike: (PostEntity) -> Unit,
    onComment: (PostEntity) -> Unit,
    onSave: (PostEntity) -> Unit,
    onShare: (PostEntity) -> Unit,
    onCreateEpisode: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = 68.dp, start = 12.dp, end = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ZYLO TV Originals", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Long-form creator shows, podcasts & masterclasses", fontSize = 12.sp)
                    }
                    Button(onClick = onCreateEpisode) { Text("Upload TV") }
                }
            }
        }

        items(episodes, key = { it.id }) { ep ->
            var isWatching by remember { mutableStateOf(false) }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { isWatching = !isWatching }
                    ) {
                        Image(
                            painter = painterResource(resolveDrawableRes(ep.drawableKey)),
                            contentDescription = ep.tvEpisodeTitle ?: ep.caption,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = if (isWatching) 0.15f else 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isWatching) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                contentDescription = "Play TV Episode",
                                tint = Color.White,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        ) {
                            Text(ep.durationLabel, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }

                    Text(ep.tvEpisodeTitle ?: ep.caption, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${ep.authorName} (${ep.authorHandle}) • ${ep.likesCount} likes", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row {
                            IconButton(onClick = { onLike(ep) }) {
                                Icon(if (ep.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder, null, tint = if (ep.isLiked) ZyloHotMagenta else MaterialTheme.colorScheme.onSurface)
                            }
                            IconButton(onClick = { onComment(ep) }) {
                                Icon(Icons.Outlined.ChatBubbleOutline, null)
                            }
                            IconButton(onClick = { onShare(ep) }) {
                                Icon(Icons.AutoMirrored.Filled.Send, null)
                            }
                        }
                        IconButton(onClick = { onSave(ep) }) {
                            Icon(if (ep.isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder, null)
                        }
                    }
                }
            }
        }
    }
}
