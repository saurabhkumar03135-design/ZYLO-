package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.*
import com.example.data.preferences.ZyloSettingsState
import com.example.ui.components.ZyloAvatar
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.*

enum class ProfileGridTab(val label: String) {
    POSTS("Posts"),
    REPOSTS("Reposts"),
    SAVED("Saved"),
    ARCHIVE("Archive")
}

@Composable
fun ProfileAndHubScreen(
    currentAccount: AccountEntity?,
    allAccounts: List<AccountEntity>,
    settings: ZyloSettingsState,
    posts: List<PostEntity>,
    stories: List<StoryEntity>,
    vaultItems: List<VaultItemEntity>,
    relations: List<UserRelationEntity>,
    onSwitchAccount: (Long) -> Unit,
    onSaveProfile: (AccountEntity?, String, String, String, String, String?, Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onTogglePadhaiMode: (Boolean) -> Unit,
    onToggleMummyPapaMode: (Boolean) -> Unit,
    onToggleKidsMode: (Boolean) -> Unit,
    onSavePrivacy: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onToggleRestrict: (String, String) -> Unit,
    onToggleBlock: (String, String) -> Unit,
    onToggleMute: (String, String) -> Unit,
    onToggleCloseFriend: (String, String) -> Unit,
    onAddVaultItem: (String, String, String?) -> Unit,
    onDeleteVaultItem: (Long) -> Unit,
    onAwardCoins: (Int, String) -> Unit,
    onSpendCoins: (Int, String) -> Unit,
    onTogglePin: (PostEntity) -> Unit,
    onToggleArchive: (PostEntity) -> Unit,
    onOpenStory: (StoryEntity) -> Unit,
    openInitialVault: Boolean = false,
    openInitialGame: Boolean = false,
    onConsumedInitialTrigger: () -> Unit = {}
) {
    var gridTab by remember { mutableStateOf(ProfileGridTab.POSTS) }
    var showEditProfile by remember { mutableStateOf<Pair<Boolean, AccountEntity?>>(false to null) }
    var showAccountSwitcher by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showDashboard by remember { mutableStateOf(false) }
    var showVault by remember { mutableStateOf(openInitialVault) }
    var showPaiseGame by remember { mutableStateOf(openInitialGame) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(openInitialVault, openInitialGame) {
        if (openInitialVault) showVault = true
        if (openInitialGame) showPaiseGame = true
        if (openInitialVault || openInitialGame) onConsumedInitialTrigger()
    }

    val highlights = remember(stories) { stories.filter { it.isHighlight } }
    val filteredGridPosts = remember(posts, gridTab) {
        when (gridTab) {
            ProfileGridTab.POSTS -> posts.filter { !it.isArchived }
            ProfileGridTab.REPOSTS -> posts.filter { it.isReposted && !it.isArchived }
            ProfileGridTab.SAVED -> posts.filter { it.isSaved }
            ProfileGridTab.ARCHIVE -> posts.filter { it.isArchived }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Header (#24 Profile banana, #56 Account Switching)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showAccountSwitcher = true }.testTag("profile_account_switcher")
                ) {
                    Text(currentAccount?.handle ?: "@aarav.zylo", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Icon(Icons.Default.KeyboardArrowDown, "Switch Account")
                }
                Row {
                    IconButton(onClick = { showQrDialog = true }, modifier = Modifier.testTag("profile_qr_btn")) {
                        Icon(Icons.Default.QrCode2, "QR Code")
                    }
                    IconButton(onClick = { showPrivacyDialog = true }, modifier = Modifier.testTag("profile_privacy_btn")) {
                        Icon(Icons.Default.Security, "Privacy & Safety")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ZyloAvatar(
                    name = currentAccount?.name ?: "Aarav",
                    size = 78.dp,
                    imageUri = currentAccount?.avatarUri,
                    hasStoryRing = true
                )
                StatBlock("${posts.count { !it.isArchived }}", "Posts")
                StatBlock("${currentAccount?.followersCount ?: 14800}", "Followers")
                StatBlock("${currentAccount?.followingCount ?: 412}", "Following")
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(currentAccount?.name ?: "Aarav Sharma", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (currentAccount?.isVerified == true) {
                        Icon(Icons.Default.Verified, null, tint = ZyloElectricViolet, modifier = Modifier.size(16.dp))
                    }
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
                        Text(
                            currentAccount?.category ?: "Creator",
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(currentAccount?.bio ?: "Visual Storyteller on ZYLO", fontSize = 13.sp)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                    onClick = { showEditProfile = true to currentAccount },
                    modifier = Modifier.weight(1f).testTag("edit_profile_btn")
                ) {
                    Text("Edit Profile", fontSize = 12.5.sp)
                }
                OutlinedButton(
                    onClick = { showEditProfile = true to null },
                    modifier = Modifier.weight(1f).testTag("create_profile_btn")
                ) {
                    Text("+ New Profile", fontSize = 12.5.sp)
                }
            }
        }

        // Highlights (#30)
        if (highlights.isNotEmpty()) {
            item {
                Text("Highlights", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(highlights, key = { it.id }) { hl ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onOpenStory(hl) }
                        ) {
                            ZyloAvatar(name = hl.highlightTitle ?: "H", size = 54.dp, hasStoryRing = true)
                            Spacer(Modifier.height(3.dp))
                            Text(hl.highlightTitle ?: "Highlight", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }
        }

        // ZYLO Modes & Creator Hub Cards (#14, #15, #16, #18, #28, #29, #43, #44, #48)
        item {
            Text("ZYLO Hub & Modes", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "Dashboard",
                        subtitle = "Insights & Reach",
                        icon = Icons.Default.BarChart,
                        onClick = { showDashboard = true },
                        modifier = Modifier.weight(1f)
                    )
                    HubActionTile(
                        title = "Secret Vault",
                        subtitle = "${vaultItems.size} locked items",
                        icon = Icons.Default.Lock,
                        onClick = { showVault = true },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "Paise Game",
                        subtitle = "${settings.zyloCoins} Coins",
                        icon = Icons.Default.MonetizationOn,
                        onClick = { showPaiseGame = true },
                        modifier = Modifier.weight(1f)
                    )
                    HubActionTile(
                        title = "Privacy & Block",
                        subtitle = "Restrict / Mute",
                        icon = Icons.Default.AdminPanelSettings,
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Mode Toggles (#28 Dark Mode, #14 Padhai Mode, #15 Mummy-Papa Mode, #29 Kids Mode)
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp), tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ModeToggleRow("Dark Mode", settings.isDarkMode, onToggleDarkMode)
                        ModeToggleRow("Padhai Mode (Study Focus)", settings.isPadhaiMode, onTogglePadhaiMode)
                        ModeToggleRow("Mummy-Papa Mode (Simple UI)", settings.isMummyPapaMode, onToggleMummyPapaMode)
                        ModeToggleRow("Kids Mode (Safe Feed)", settings.isKidsMode, onToggleKidsMode)
                    }
                }
            }
        }

        // Grid Tabs: Posts / Reposts / Saved / Archive
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProfileGridTab.entries) { tab ->
                    FilterChip(
                        selected = tab == gridTab,
                        onClick = { gridTab = tab },
                        label = { Text(tab.label, fontSize = 12.sp) }
                    )
                }
            }
        }

        val rows = filteredGridPosts.chunked(3)
        items(rows) { rowPosts ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowPosts.forEach { post ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (gridTab == ProfileGridTab.ARCHIVE) onToggleArchive(post) else onTogglePin(post)
                            }
                    ) {
                        if (!post.imageUri.isNullOrBlank()) {
                            AsyncImage(
                                model = post.imageUri,
                                contentDescription = post.caption,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(resolveDrawableRes(post.drawableKey)),
                                contentDescription = post.caption,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        if (post.isPinned) {
                            Icon(
                                Icons.Default.PushPin,
                                "Pinned",
                                tint = ZyloNeonOrchid,
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(16.dp)
                            )
                        }
                    }
                }
                repeat(3 - rowPosts.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }

    if (showEditProfile.first) {
        EditOrCreateProfileDialog(
            existing = showEditProfile.second,
            onSave = { name, handle, bio, cat, uri, priv ->
                onSaveProfile(showEditProfile.second, name, handle, bio, cat, uri, priv)
                showEditProfile = false to null
            },
            onDismiss = { showEditProfile = false to null }
        )
    }

    if (showAccountSwitcher) {
        AlertDialog(
            onDismissRequest = { showAccountSwitcher = false },
            title = { Text("Switch ZYLO Account") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    allAccounts.forEach { acc ->
                        Surface(
                            onClick = {
                                onSwitchAccount(acc.id)
                                showAccountSwitcher = false
                            },
                            color = if (acc.isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ZyloAvatar(name = acc.name, size = 38.dp, hasStoryRing = false)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(acc.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(acc.handle, fontSize = 12.sp)
                                    }
                                }
                                if (acc.isCurrent) Icon(Icons.Default.CheckCircle, "Active", tint = ZyloElectricViolet)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAccountSwitcher = false }) { Text("Close") } }
        )
    }

    if (showQrDialog) QrCodeDialog(account = currentAccount, onDismiss = { showQrDialog = false })
    if (showDashboard) DashboardInsightsDialog(account = currentAccount, posts = posts, onDismiss = { showDashboard = false })
    if (showVault) {
        SecretVaultDialog(
            correctPin = settings.vaultPin,
            items = vaultItems,
            onAddVaultItem = onAddVaultItem,
            onDeleteItem = onDeleteVaultItem,
            onDismiss = { showVault = false }
        )
    }
    if (showPaiseGame) {
        PaiseGameDialog(
            coins = settings.zyloCoins,
            onAwardCoins = onAwardCoins,
            onSpendCoins = onSpendCoins,
            onDismiss = { showPaiseGame = false }
        )
    }
    if (showPrivacyDialog) {
        PrivacyModerationDialog(
            settings = settings,
            relations = relations,
            onSavePrivacy = onSavePrivacy,
            onToggleRestrict = onToggleRestrict,
            onToggleBlock = onToggleBlock,
            onToggleMute = onToggleMute,
            onToggleCloseFriend = onToggleCloseFriend,
            onDismiss = { showPrivacyDialog = false }
        )
    }
}

@Composable
private fun StatBlock(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HubActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, null, tint = ZyloNeonOrchid, modifier = Modifier.size(24.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ModeToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun EditOrCreateProfileDialog(
    existing: AccountEntity?,
    onSave: (String, String, String, String, String?, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var handle by remember { mutableStateOf(existing?.handle ?: "@") }
    var bio by remember { mutableStateOf(existing?.bio ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Creator") }
    var avatarUri by remember { mutableStateOf(existing?.avatarUri) }
    var isPrivate by remember { mutableStateOf(existing?.isPrivateAccount ?: false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { avatarUri = it.toString() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Profile Banana (Create Account)" else "Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text(if (avatarUri == null) "Pick Profile Photo" else "Photo Selected") }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("@handle") }, singleLine = true)
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Private Profile", fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank() && handle.isNotBlank()) {
                    onSave(name, handle, bio, category, avatarUri, isPrivate)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
