package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.local.PostEntity
import com.example.data.local.UserRelationEntity
import com.example.ui.components.ZyloAvatar
import com.example.ui.components.filterColorMatrix
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.ZyloElectricViolet
import com.example.ui.theme.ZyloHotMagenta
import com.example.ui.theme.ZyloNeonOrchid

@Composable
fun SearchExploreScreen(
    initialHashtag: String,
    posts: List<PostEntity>,
    relations: List<UserRelationEntity>,
    metaAnswer: String,
    isMetaLoading: Boolean,
    metaError: String?,
    onAskMetaAi: (String) -> Unit,
    onToggleFollowRelation: (String, String) -> Unit,
    onToggleCloseFriend: (String, String) -> Unit,
    onPostClick: (PostEntity) -> Unit
) {
    var query by remember(initialHashtag) { mutableStateOf(initialHashtag) }
    val hashtags = remember {
        listOf("#All", "#ZyloVibes", "#PurpleAesthetic", "#NeonNights", "#PadhaiMode", "#TrialReel", "#ZyloTV", "#LoFiBeats")
    }

    val filteredPosts = remember(posts, query) {
        val q = query.trim().lowercase()
        posts.filter { !it.isArchived }.filter { p ->
            q.isEmpty() || q == "#all" ||
                p.caption.lowercase().contains(q) ||
                p.hashtags.lowercase().contains(q) ||
                p.authorName.lowercase().contains(q) ||
                p.authorHandle.lowercase().contains(q)
        }
    }

    val filteredUsers = remember(relations, query) {
        val q = query.trim().lowercase()
        relations.filter { !it.isBlocked }.filter { r ->
            q.isEmpty() || q == "#all" ||
                r.displayName.lowercase().contains(q) ||
                r.handle.lowercase().contains(q) ||
                r.category.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search Bar + Ask Meta AI (#23 Search karna, #47 Meta AI)
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search people, #hashtags, or Ask Meta AI...") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Clear, "Clear")
                            }
                        }
                        IconButton(
                            onClick = {
                                val prompt = query.ifBlank { "Give me 3 trending purple reel ideas for ZYLO" }
                                onAskMetaAi(prompt)
                            },
                            modifier = Modifier.testTag("ask_meta_ai_search_btn")
                        ) {
                            Icon(Icons.Default.AutoAwesome, "Ask Meta AI", tint = ZyloNeonOrchid)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }

        // Meta AI Search Card (#47)
        if (isMetaLoading || metaAnswer.isNotBlank() || metaError != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.AutoAwesome, null, tint = ZyloNeonOrchid, modifier = Modifier.size(18.dp))
                            Text("Meta AI Answer", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        if (isMetaLoading && metaAnswer.isBlank()) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        if (metaError != null) {
                            Text(metaError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                        } else if (metaAnswer.isNotBlank()) {
                            Text(metaAnswer, fontSize = 13.5.sp, lineHeight = 19.sp)
                        }
                    }
                }
            }
        }

        // Hashtag Chips (#34 Hashtags)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(hashtags) { tag ->
                    val selected = (tag == "#All" && query.isBlank()) || query.equals(tag, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { query = if (tag == "#All") "" else tag },
                        label = { Text(tag, fontSize = 12.sp) }
                    )
                }
            }
        }

        // Creators / People Section (#9 Follow, #21 Close Friends)
        if (filteredUsers.isNotEmpty()) {
            item {
                Text("Creators & Friends", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredUsers, key = { it.handle }) { user ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier.width(156.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ZyloAvatar(
                                    name = user.displayName,
                                    size = 50.dp,
                                    isCloseFriends = user.isCloseFriend
                                )
                                Text(user.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(user.handle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    FilledTonalButton(
                                        onClick = { onToggleFollowRelation(user.handle, user.displayName) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text(if (user.isFollowing) "Following" else "Follow", fontSize = 11.sp)
                                    }
                                    IconButton(
                                        onClick = { onToggleCloseFriend(user.handle, user.displayName) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = "Close Friend",
                                            tint = if (user.isCloseFriend) Color(0xFF22C55E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Explore Grid (#19 Explore Page)
        item {
            Text("Explore ZYLO", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        val rows = filteredPosts.chunked(2)
        items(rows) { rowPosts ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowPosts.forEach { post ->
                    ExploreTileCard(
                        post = post,
                        onClick = { onPostClick(post) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowPosts.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ExploreTileCard(
    post: PostEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.85f)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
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
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                    )
                )
        )

        if (post.isVideo) {
            Icon(
                if (post.isReel) Icons.Default.Movie else Icons.Default.PlayCircle,
                contentDescription = "Video",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(22.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = post.authorHandle,
                color = ZyloNeonOrchid,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = post.caption,
                color = Color.White,
                fontSize = 11.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
