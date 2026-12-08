package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PostEntity
import com.example.data.local.StoryEntity
import com.example.security.configureAppCheck
import com.example.ui.components.CommentsDialog
import com.example.ui.components.ZyloAvatar
import com.example.ui.components.ZyloTopAppBar
import com.example.ui.screens.*
import com.example.ui.theme.ZyloElectricViolet
import com.example.ui.theme.ZyloTheme
import com.example.viewmodel.ZyloViewModel

enum class ZyloBottomTab(val label: String) {
    HOME("Home"),
    SEARCH("Search"),
    REELS("Reels"),
    PROFILE("Profile")
}

sealed interface ZyloOverlayScreen {
    data object None : ZyloOverlayScreen
    data class Messenger(val section: MessengerSection = MessengerSection.DM) : ZyloOverlayScreen
    data class Creator(val mode: CreatorMode = CreatorMode.POST, val remixHandle: String? = null) : ZyloOverlayScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val vm: ZyloViewModel = viewModel()
            ZyloAppRoot(vm = vm)
        }
    }
}

@Composable
fun ZyloAppRoot(vm: ZyloViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    val currentAccount by vm.currentAccount.collectAsStateWithLifecycle()
    val posts by vm.allPosts.collectAsStateWithLifecycle()
    val stories by vm.stories.collectAsStateWithLifecycle()
    val notes by vm.notes.collectAsStateWithLifecycle()
    val threads by vm.chatThreads.collectAsStateWithLifecycle()
    val vaultItems by vm.vaultItems.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val relations by vm.relations.collectAsStateWithLifecycle()
    val aiDostMessages by vm.aiDostMessages.collectAsStateWithLifecycle()
    val metaAiMessages by vm.metaAiMessages.collectAsStateWithLifecycle()
    val aiUiState by vm.aiUiState.collectAsStateWithLifecycle()
    val metaSearchAnswer by vm.metaSearchAnswer.collectAsStateWithLifecycle()
    val isMetaSearchLoading by vm.isMetaSearchLoading.collectAsStateWithLifecycle()
    val metaSearchError by vm.metaSearchError.collectAsStateWithLifecycle()
    val activeCall by vm.activeCall.collectAsStateWithLifecycle()
    val liveState by vm.liveState.collectAsStateWithLifecycle()
    val padhaiSeconds by vm.padhaiSecondsRemaining.collectAsStateWithLifecycle()
    val isPadhaiRunning by vm.isPadhaiTimerRunning.collectAsStateWithLifecycle()
    val bannerMessage by vm.toastBanner.collectAsStateWithLifecycle()
    val isOnline by vm.isOnlineState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(ZyloBottomTab.HOME) }
    var overlay by remember { mutableStateOf<ZyloOverlayScreen>(ZyloOverlayScreen.None) }
    var searchHashtag by remember { mutableStateOf("") }

    var activeStory by remember { mutableStateOf<StoryEntity?>(null) }
    var commentsPost by remember { mutableStateOf<PostEntity?>(null) }
    var showNotifications by remember { mutableStateOf(false) }
    var showAccountSwitcher by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var showCreateMenu by remember { mutableStateOf(false) }
    var openVaultInProfile by remember { mutableStateOf(false) }
    var openGameInProfile by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        bannerMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearBanner()
        }
    }

    val activeModeLabel = when {
        settings.isKidsMode -> "Kids"
        settings.isMummyPapaMode -> "Family"
        settings.isPadhaiMode -> "Padhai"
        else -> null
    }

    ZyloTheme(
        darkTheme = settings.isDarkMode,
        largeParentText = settings.isMummyPapaMode
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (val currentOverlay = overlay) {
                is ZyloOverlayScreen.Messenger -> {
                    MessengerHubScreen(
                        initialSection = currentOverlay.section,
                        currentAccount = currentAccount,
                        notes = notes,
                        threads = threads,
                        isOnline = isOnline,
                        aiDostMessages = aiDostMessages,
                        metaAiMessages = metaAiMessages,
                        aiUiState = aiUiState,
                        observeMessages = { vm.observeMessages(it) },
                        onPostNote = { text, music -> vm.postNote(text, music) },
                        onSendMessage = { thread, text, img, sticker, offlineQueue ->
                            vm.sendChatMessage(thread, text, img, sticker, offlineQueue)
                        },
                        onSyncOffline = { vm.syncOfflineMessages() },
                        onCreateThread = { title, handle, type, count ->
                            vm.createNewThread(title, handle, type, count)
                        },
                        onStartCall = { name, handle, isVideo -> vm.startCall(name, handle, isVideo) },
                        onSendAiMessage = { persona, prompt -> vm.sendAiMessage(persona, prompt) },
                        onBack = { overlay = ZyloOverlayScreen.None }
                    )
                }

                is ZyloOverlayScreen.Creator -> {
                    CameraAndCreatorScreen(
                        initialMode = currentOverlay.mode,
                        remixHandle = currentOverlay.remixHandle,
                        liveState = liveState,
                        onPublishPost = { collab, uri, key, isVid, isReel, isTrial, isTv, tvTitle, cap, tags, music, sticker, prodTitle, prodPrice, filter, cf, isRemix, remixFrom ->
                            vm.publishPost(
                                collab, uri, key, isVid, isReel, isTrial, isTv, tvTitle,
                                cap, tags, music, sticker, prodTitle, prodPrice, filter, cf, isRemix, remixFrom
                            )
                        },
                        onPublishStory = { uri, key, cap, music, sticker, addYours, cf, isStatus, emoji ->
                            vm.publishStory(uri, key, cap, music, sticker, addYours, cf, isStatus, emoji)
                        },
                        onStartLive = { vm.startLive(it) },
                        onSendLiveComment = { vm.sendLiveComment(it) },
                        onSendLiveHeart = { vm.sendLiveHeart() },
                        onEndLive = { vm.endLive() },
                        onBack = { overlay = ZyloOverlayScreen.None }
                    )
                }

                ZyloOverlayScreen.None -> {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            if (currentTab == ZyloBottomTab.HOME) {
                                ZyloTopAppBar(
                                    currentAccount = currentAccount,
                                    unreadNotifications = notifications.count { !it.isRead },
                                    activeModeLabel = activeModeLabel,
                                    onLogoClick = { showAccountSwitcher = true },
                                    onVoiceCommandClick = { showVoiceDialog = true },
                                    onCreateClick = { showCreateMenu = true },
                                    onNotificationsClick = {
                                        showNotifications = true
                                        vm.markAllNotificationsRead()
                                    },
                                    onMessengerClick = {
                                        vm.refreshConnectivity()
                                        overlay = ZyloOverlayScreen.Messenger(MessengerSection.DM)
                                    }
                                )
                            }
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                ZyloBottomTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    val icon = when (tab) {
                                        ZyloBottomTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                        ZyloBottomTab.SEARCH -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
                                        ZyloBottomTab.REELS -> if (selected) Icons.Filled.Movie else Icons.Outlined.Movie
                                        ZyloBottomTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(icon, contentDescription = tab.label) },
                                        label = { Text(tab.label, fontSize = 11.sp) },
                                        modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            when (currentTab) {
                                ZyloBottomTab.HOME -> {
                                    HomeFeedScreen(
                                        currentAccount = currentAccount,
                                        settings = settings,
                                        posts = posts,
                                        stories = stories,
                                        relations = relations,
                                        threads = threads,
                                        padhaiSecondsRemaining = padhaiSeconds,
                                        isPadhaiTimerRunning = isPadhaiRunning,
                                        onTogglePadhaiTimer = { vm.togglePadhaiTimer() },
                                        onResetPadhaiTimer = { vm.resetPadhaiTimer() },
                                        onAddStoryClick = {
                                            overlay = ZyloOverlayScreen.Creator(CreatorMode.STORY)
                                        },
                                        onOpenStory = { activeStory = it },
                                        onLikePost = { vm.toggleLike(it) },
                                        onToggleSave = { vm.toggleSave(it) },
                                        onToggleFollow = { vm.toggleFollow(it) },
                                        onRepost = { vm.repostPost(it) },
                                        onRemixPost = { post ->
                                            overlay = ZyloOverlayScreen.Creator(CreatorMode.REEL, post.authorHandle)
                                        },
                                        onPinPost = { vm.togglePin(it) },
                                        onArchivePost = { vm.toggleArchive(it) },
                                        onRestrictUser = { h, n ->
                                            vm.toggleRestrict(h, n)
                                            vm.showBanner("Updated Restrict status for $h")
                                        },
                                        onBlockUser = { h, n ->
                                            vm.toggleBlock(h, n)
                                            vm.showBanner("Blocked $h")
                                        },
                                        onMuteUser = { h, n ->
                                            vm.toggleMute(h, n)
                                            vm.showBanner("Muted $h")
                                        },
                                        onHashtagClick = { tag ->
                                            searchHashtag = tag
                                            currentTab = ZyloBottomTab.SEARCH
                                        },
                                        onOpenComments = { commentsPost = it },
                                        onSendShareToThread = { post, thread ->
                                            vm.sendChatMessage(thread, "Shared post by ${post.authorHandle}: ${post.caption}")
                                            vm.showBanner("Sent to ${thread.title}")
                                        },
                                        onOpenAiDost = {
                                            overlay = ZyloOverlayScreen.Messenger(MessengerSection.AI_DOST)
                                        },
                                        onOpenPaiseGame = {
                                            openGameInProfile = true
                                            currentTab = ZyloBottomTab.PROFILE
                                        }
                                    )
                                }

                                ZyloBottomTab.SEARCH -> {
                                    SearchExploreScreen(
                                        initialHashtag = searchHashtag,
                                        posts = posts,
                                        relations = relations,
                                        metaAnswer = metaSearchAnswer,
                                        isMetaLoading = isMetaSearchLoading,
                                        metaError = metaSearchError,
                                        onAskMetaAi = { vm.askMetaAiSearch(it) },
                                        onToggleFollowRelation = { h, n -> vm.toggleFollowRelation(h, n) },
                                        onToggleCloseFriend = { h, n -> vm.toggleCloseFriend(h, n) },
                                        onPostClick = { post ->
                                            if (post.isReel || post.isVideo) {
                                                currentTab = ZyloBottomTab.REELS
                                            } else {
                                                commentsPost = post
                                            }
                                        }
                                    )
                                }

                                ZyloBottomTab.REELS -> {
                                    ReelsAndTvScreen(
                                        posts = posts,
                                        threads = threads,
                                        onLike = { vm.toggleLike(it) },
                                        onComment = { commentsPost = it },
                                        onSave = { vm.toggleSave(it) },
                                        onFollow = { vm.toggleFollow(it) },
                                        onRemix = { post ->
                                            overlay = ZyloOverlayScreen.Creator(CreatorMode.REEL, post.authorHandle)
                                        },
                                        onSendShareToThread = { post, thread ->
                                            vm.sendChatMessage(thread, "Check out this Reel by ${post.authorHandle}: ${post.caption}")
                                            vm.showBanner("Shared Reel to ${thread.title}")
                                        },
                                        onOpenCreatorStudio = {
                                            overlay = ZyloOverlayScreen.Creator(CreatorMode.ZYLO_TV)
                                        }
                                    )
                                }

                                ZyloBottomTab.PROFILE -> {
                                    ProfileAndHubScreen(
                                        currentAccount = currentAccount,
                                        allAccounts = accounts,
                                        settings = settings,
                                        posts = posts,
                                        stories = stories,
                                        vaultItems = vaultItems,
                                        relations = relations,
                                        onSwitchAccount = { vm.switchAccount(it) },
                                        onSaveProfile = { existing, name, handle, bio, cat, uri, priv ->
                                            vm.saveProfile(existing, name, handle, bio, cat, uri, priv)
                                        },
                                        onToggleDarkMode = { vm.setDarkMode(it) },
                                        onTogglePadhaiMode = { vm.setPadhaiMode(it) },
                                        onToggleMummyPapaMode = { vm.setMummyPapaMode(it) },
                                        onToggleKidsMode = { vm.setKidsMode(it) },
                                        onSavePrivacy = { priv, dms, act, hide -> vm.updatePrivacy(priv, dms, act, hide) },
                                        onToggleRestrict = { h, n -> vm.toggleRestrict(h, n) },
                                        onToggleBlock = { h, n -> vm.toggleBlock(h, n) },
                                        onToggleMute = { h, n -> vm.toggleMute(h, n) },
                                        onToggleCloseFriend = { h, n -> vm.toggleCloseFriend(h, n) },
                                        onAddVaultItem = { title, note, uri -> vm.addVaultItem(title, note, uri) },
                                        onDeleteVaultItem = { vm.deleteVaultItem(it) },
                                        onAwardCoins = { amt, reason -> vm.awardCoins(amt, reason) },
                                        onSpendCoins = { amt, item -> vm.spendCoins(amt, item) },
                                        onTogglePin = { vm.togglePin(it) },
                                        onToggleArchive = { vm.toggleArchive(it) },
                                        onOpenStory = { activeStory = it },
                                        openInitialVault = openVaultInProfile,
                                        openInitialGame = openGameInProfile,
                                        onConsumedInitialTrigger = {
                                            openVaultInProfile = false
                                            openGameInProfile = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Voice / Video Call Fullscreen Overlay (#31, #32)
            activeCall?.let { call ->
                ActiveCallOverlay(
                    call = call,
                    onToggleMute = { vm.toggleCallMute() },
                    onToggleSpeaker = { vm.toggleCallSpeaker() },
                    onToggleCamera = { vm.toggleCallCamera() },
                    onEndCall = { vm.endCall() }
                )
            }
        }

        // Story Viewer Dialog (#5, #21, #27, #30, #53)
        activeStory?.let { story ->
            StoryViewerDialog(
                story = story,
                onDismiss = { activeStory = null },
                onSaveHighlight = { title -> vm.saveToHighlight(story, title) },
                onJoinAddYours = { vm.joinAddYours(story) }
            )
        }

        // Comments Dialog (#8)
        commentsPost?.let { post ->
            val comments by vm.observeComments(post.id).collectAsStateWithLifecycle(initialValue = emptyList())
            CommentsDialog(
                post = post,
                comments = comments,
                onDismiss = { commentsPost = null },
                onAddComment = { vm.addComment(post, it) }
            )
        }

        // Notifications Dialog (#25)
        if (showNotifications) {
            AlertDialog(
                onDismissRequest = { showNotifications = false },
                title = { Text("Notifications") },
                text = {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(notifications, key = { it.id }) { notif ->
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                    Text(notif.message, fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = { Button(onClick = { showNotifications = false }) { Text("Done") } }
            )
        }

        // Top Logo Account Switcher (#56)
        if (showAccountSwitcher) {
            AlertDialog(
                onDismissRequest = { showAccountSwitcher = false },
                title = { Text("Switch Account") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        accounts.forEach { acc ->
                            Surface(
                                onClick = {
                                    vm.switchAccount(acc.id)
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
                                        ZyloAvatar(name = acc.name, size = 36.dp, hasStoryRing = false)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(acc.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(acc.handle, fontSize = 12.sp)
                                        }
                                    }
                                    if (acc.isCurrent) Icon(Icons.Default.CheckCircle, null, tint = ZyloElectricViolet)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showAccountSwitcher = false }) { Text("Close") } }
            )
        }

        // Create Menu Dialog (#2, #5, #6, #12, #20, #55)
        if (showCreateMenu) {
            AlertDialog(
                onDismissRequest = { showCreateMenu = false },
                title = { Text("Create on ZYLO") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CreatorMode.entries.forEach { m ->
                            Surface(
                                onClick = {
                                    showCreateMenu = false
                                    overlay = ZyloOverlayScreen.Creator(m)
                                },
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(m.label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Icon(Icons.Default.ChevronRight, null)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showCreateMenu = false }) { Text("Cancel") } }
            )
        }

        // Voice Command Dialog (#13 Voice se App chalana)
        if (showVoiceDialog) {
            VoiceCommandDialog(
                onVoiceCommand = { spoken ->
                    val cmd = spoken.lowercase()
                    when {
                        "reel" in cmd -> currentTab = ZyloBottomTab.REELS
                        "search" in cmd || "explore" in cmd -> currentTab = ZyloBottomTab.SEARCH
                        "profile" in cmd -> currentTab = ZyloBottomTab.PROFILE
                        "home" in cmd || "feed" in cmd -> currentTab = ZyloBottomTab.HOME
                        "dost" in cmd -> overlay = ZyloOverlayScreen.Messenger(MessengerSection.AI_DOST)
                        "meta" in cmd -> overlay = ZyloOverlayScreen.Messenger(MessengerSection.META_AI)
                        "chat" in cmd || "dm" in cmd -> overlay = ZyloOverlayScreen.Messenger(MessengerSection.DM)
                        "offline" in cmd || "internet" in cmd -> overlay = ZyloOverlayScreen.Messenger(MessengerSection.OFFLINE)
                        "padhai" in cmd || "study" in cmd -> vm.setPadhaiMode(!settings.isPadhaiMode)
                        "dark" in cmd -> vm.setDarkMode(!settings.isDarkMode)
                        "vault" in cmd -> {
                            openVaultInProfile = true
                            currentTab = ZyloBottomTab.PROFILE
                        }
                        "game" in cmd || "coin" in cmd || "paise" in cmd -> {
                            openGameInProfile = true
                            currentTab = ZyloBottomTab.PROFILE
                        }
                        "live" in cmd -> overlay = ZyloOverlayScreen.Creator(CreatorMode.LIVE)
                        "camera" in cmd || "filter" in cmd -> overlay = ZyloOverlayScreen.Creator(CreatorMode.POST)
                        else -> vm.showBanner("Voice heard: \"$spoken\"")
                    }
                },
                onDismiss = { showVoiceDialog = false }
            )
        }
    }
}
