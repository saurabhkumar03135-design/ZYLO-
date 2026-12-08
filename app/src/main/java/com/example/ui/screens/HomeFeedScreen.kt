package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.data.preferences.ZyloSettingsState
import com.example.ui.components.*
import com.example.ui.theme.*

enum class HomeFeedTab(val label: String) {
    FOR_YOU("For You"),
    FOLLOWING("Following"),
    FRIENDS("Friends Tab")
}

@Composable
fun HomeFeedScreen(
    currentAccount: AccountEntity?,
    settings: ZyloSettingsState,
    posts: List<PostEntity>,
    stories: List<StoryEntity>,
    relations: List<UserRelationEntity>,
    threads: List<ChatThreadEntity>,
    padhaiSecondsRemaining: Int,
    isPadhaiTimerRunning: Boolean,
    onTogglePadhaiTimer: () -> Unit,
    onResetPadhaiTimer: () -> Unit,
    onAddStoryClick: () -> Unit,
    onOpenStory: (StoryEntity) -> Unit,
    onLikePost: (PostEntity) -> Unit,
    onToggleSave: (PostEntity) -> Unit,
    onToggleFollow: (PostEntity) -> Unit,
    onRepost: (PostEntity) -> Unit,
    onRemixPost: (PostEntity) -> Unit,
    onPinPost: (PostEntity) -> Unit,
    onArchivePost: (PostEntity) -> Unit,
    onRestrictUser: (String, String) -> Unit,
    onBlockUser: (String, String) -> Unit,
    onMuteUser: (String, String) -> Unit,
    onHashtagClick: (String) -> Unit,
    onOpenComments: (PostEntity) -> Unit,
    onSendShareToThread: (PostEntity, ChatThreadEntity) -> Unit,
    onOpenAiDost: () -> Unit,
    onOpenPaiseGame: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(HomeFeedTab.FOR_YOU) }
    var shareTargetPost by remember { mutableStateOf<PostEntity?>(null) }
    var productTagPost by remember { mutableStateOf<PostEntity?>(null) }

    val blockedHandles = remember(relations) {
        relations.filter { it.isBlocked || it.isMuted }.map { it.handle }.toSet()
    }

    val visiblePosts = remember(posts, selectedTab, settings, blockedHandles) {
        posts
            .filter { !it.isArchived && !it.isZyloTv }
            .filter { it.authorHandle !in blockedHandles }
            .filter { if (settings.isKidsMode) it.isKidSafe else true }
            .filter { if (settings.isPadhaiMode) it.isStudyRelated || it.isPinned else true }
            .filter {
                when (selectedTab) {
                    HomeFeedTab.FOR_YOU -> true
                    HomeFeedTab.FOLLOWING -> it.isFollowingAuthor
                    HomeFeedTab.FRIENDS -> it.isFriendPost
                }
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Padhai Mode Focus Banner (#14)
        if (settings.isPadhaiMode) {
            item {
                val mins = padhaiSecondsRemaining / 60
                val secs = padhaiSecondsRemaining % 60
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Padhai Mode Active", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                "Focus Timer: %02d:%02d • Study feed curated".format(mins, secs),
                                fontSize = 12.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(onClick = onTogglePadhaiTimer) {
                                Text(if (isPadhaiTimerRunning) "Pause" else "Start")
                            }
                            IconButton(onClick = onResetPadhaiTimer) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset timer")
                            }
                        }
                    }
                }
            }
        }

        // Mummy-Papa Mode / Kids Mode helpful banner (#15, #29)
        if (settings.isMummyPapaMode || settings.isKidsMode) {
            item {
                Surface(
                    color = if (settings.isKidsMode) ZyloCloseFriendGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            if (settings.isKidsMode) Icons.Default.ChildCare else Icons.Default.FamilyRestroom,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            if (settings.isKidsMode) "Kids Mode ON — Safe creative stories & learning posts"
                            else "Mummy-Papa Mode ON — Larger readable text & family-safe feed",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Top Stories Tray (#5 Story lagana, #21 Close Friends, #27 Status, #53 Add Yours)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clickable(onClick = onAddStoryClick)
                            .testTag("add_story_card")
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            ZyloAvatar(
                                name = currentAccount?.name ?: "You",
                                size = 60.dp,
                                imageUri = currentAccount?.avatarUri,
                                hasStoryRing = false
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(ZyloElectricViolet)
                                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Story", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Your Story", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                items(stories.filter { !it.isHighlight }) { story ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clickable { onOpenStory(story) }
                    ) {
                        Box {
                            ZyloAvatar(
                                name = story.authorName,
                                size = 58.dp,
                                imageUri = story.imageUri,
                                hasStoryRing = true,
                                isCloseFriends = story.isCloseFriends
                            )
                            if (story.isStatus) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = CircleShape,
                                    modifier = Modifier.align(Alignment.BottomEnd).size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(story.statusEmoji, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = story.authorName.substringBefore(" "),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Quick Action Strip: AI Dost (#17) & Paise wala Game (#16)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenAiDost,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("home_ai_dost_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, tint = ZyloNeonOrchid, modifier = Modifier.size(18.dp))
                        Text("AI Dost", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Surface(
                    onClick = onOpenPaiseGame,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("home_paise_game_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.MonetizationOn, null, tint = ZyloGoldCoin, modifier = Modifier.size(18.dp))
                        Text("Coins: ${settings.zyloCoins}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Feed Filter Tabs (#46 Friends Tab)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeFeedTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    FilterChip(
                        selected = selected,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label, fontSize = 12.sp) },
                        modifier = Modifier.testTag("feed_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        // Photos & Videos Feed (#3, #7, #8, #9, #22, #34, #35, #37, #38, #40, #45, #54)
        if (visiblePosts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No posts match this filter right now. Create a new post or switch tabs!",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(visiblePosts, key = { it.id }) { post ->
                ZyloFeedPostCard(
                    post = post,
                    onLike = { onLikePost(post) },
                    onComment = { onOpenComments(post) },
                    onShare = { shareTargetPost = post },
                    onSave = { onToggleSave(post) },
                    onFollow = { onToggleFollow(post) },
                    onRepost = { onRepost(post) },
                    onRemix = { onRemixPost(post) },
                    onPin = { onPinPost(post) },
                    onArchive = { onArchivePost(post) },
                    onRestrict = { onRestrictUser(post.authorHandle, post.authorName) },
                    onBlock = { onBlockUser(post.authorHandle, post.authorName) },
                    onMute = { onMuteUser(post.authorHandle, post.authorName) },
                    onHashtagClick = onHashtagClick,
                    onProductTagClick = { productTagPost = post }
                )
            }
        }
    }

    shareTargetPost?.let { post ->
        SharePostDialog(
            post = post,
            threads = threads,
            onSendToThread = { thread -> onSendShareToThread(post, thread) },
            onDismiss = { shareTargetPost = null }
        )
    }

    productTagPost?.let { post ->
        AlertDialog(
            onDismissRequest = { productTagPost = null },
            title = { Text("Tagged Product") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(post.productTagTitle ?: "Creator Item", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Price: ${post.productTagPrice ?: "₹999"}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Text("Tagged by ${post.authorHandle} using ZYLO Product Tags.")
                }
            },
            confirmButton = {
                Button(onClick = { productTagPost = null }) { Text("Got it") }
            }
        )
    }
}

@Composable
fun ZyloFeedPostCard(
    post: PostEntity,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onFollow: () -> Unit,
    onRepost: () -> Unit,
    onRemix: () -> Unit,
    onPin: () -> Unit,
    onArchive: () -> Unit,
    onRestrict: () -> Unit,
    onBlock: () -> Unit,
    onMute: () -> Unit,
    onHashtagClick: (String) -> Unit,
    onProductTagClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                RoundedCornerShape(22.dp)
            )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Post Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    ZyloAvatar(
                        name = post.authorName,
                        size = 40.dp,
                        hasStoryRing = true,
                        isCloseFriends = post.isCloseFriends
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (!post.collabHandle.isNullOrBlank()) {
                                    "${post.authorName} & ${post.collabHandle}"
                                } else post.authorName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (post.isPinned) {
                                Spacer(Modifier.width(5.dp))
                                Icon(Icons.Default.PushPin, "Pinned", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = post.musicTitle,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onFollow) {
                        Text(
                            text = if (post.isFollowingAuthor) "Following" else "Follow",
                            color = if (post.isFollowingAuthor) MaterialTheme.colorScheme.onSurfaceVariant else ZyloNeonOrchid,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Post options")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (post.isPinned) "Unpin Post" else "Pin Post") },
                                onClick = { menuExpanded = false; onPin() },
                                leadingIcon = { Icon(Icons.Default.PushPin, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Remix Post") },
                                onClick = { menuExpanded = false; onRemix() },
                                leadingIcon = { Icon(Icons.Default.AutoFixHigh, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Archive Post") },
                                onClick = { menuExpanded = false; onArchive() },
                                leadingIcon = { Icon(Icons.Default.Archive, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Mute ${post.authorHandle}") },
                                onClick = { menuExpanded = false; onMute() },
                                leadingIcon = { Icon(Icons.Default.VolumeOff, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Restrict ${post.authorHandle}") },
                                onClick = { menuExpanded = false; onRestrict() },
                                leadingIcon = { Icon(Icons.Default.Shield, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Block ${post.authorHandle}") },
                                onClick = { menuExpanded = false; onBlock() },
                                leadingIcon = { Icon(Icons.Default.Block, null) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Media Canvas
            ZyloMediaCanvas(
                drawableKey = post.drawableKey,
                imageUri = post.imageUri,
                filterName = post.filterName,
                isVideo = post.isVideo,
                durationLabel = post.durationLabel,
                musicTitle = post.musicTitle,
                stickerText = post.stickerText,
                productTitle = post.productTagTitle,
                productPrice = post.productTagPrice,
                isCloseFriends = post.isCloseFriends,
                isRemix = post.isRemix,
                remixFromHandle = post.remixFromHandle,
                onDoubleTapLike = onLike,
                onProductTagClick = onProductTagClick
            )

            Spacer(Modifier.height(8.dp))

            // Action Bar (#7 Like, #8 Comment, #38 Repost, #37 Share, #22 Save)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onLike) {
                        Icon(
                            if (post.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (post.isLiked) ZyloHotMagenta else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text("${post.likesCount}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                    IconButton(onClick = onComment) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment")
                    }
                    Text("${post.commentsCount}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                    IconButton(onClick = onRepost) {
                        Icon(
                            Icons.Default.Repeat,
                            contentDescription = "Repost",
                            tint = if (post.isReposted) ZyloElectricViolet else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text("${post.repostsCount}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                    IconButton(onClick = onShare) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Share")
                    }
                }

                IconButton(onClick = onSave) {
                    Icon(
                        if (post.isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (post.isSaved) ZyloElectricViolet else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Caption + Clickable Hashtags (#34)
            Text(
                text = "${post.authorHandle}  ${post.caption}",
                fontSize = 13.5.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                post.hashtags.split(" ").filter { it.startsWith("#") }.take(4).forEach { tag ->
                    Text(
                        text = tag,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onHashtagClick(tag) }
                    )
                }
            }
        }
    }
}
