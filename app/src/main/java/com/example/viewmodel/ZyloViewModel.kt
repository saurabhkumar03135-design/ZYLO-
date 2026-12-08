package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiChatMessage
import com.example.ai.ZyloAiPersona
import com.example.ai.ZyloAiRepository
import com.example.data.ZyloRepository
import com.example.data.local.*
import com.example.data.preferences.ZyloPreferencesRepository
import com.example.data.preferences.ZyloSettingsState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private const val TAG = "ZyloViewModel"

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data object Streaming : AiUiState
    data class Error(val message: String) : AiUiState
}

data class ActiveCallState(
    val peerName: String,
    val peerHandle: String,
    val isVideoCall: Boolean,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = true,
    val isCameraOff: Boolean = false,
    val elapsedSeconds: Int = 0
)

data class LiveBroadcastState(
    val isLive: Boolean = false,
    val title: String = "Purple Night Q&A",
    val viewerCount: Int = 184,
    val heartCount: Int = 42,
    val comments: List<String> = listOf(
        "@neha.vibes: Purple theme looks fire!",
        "@rohan.beats: Drop the playlist link!"
    )
)

class ZyloViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ZyloDatabase.getInstance(application)
    private val repository = ZyloRepository(application, db)
    private val prefsRepo = ZyloPreferencesRepository(application)
    private val aiRepo = ZyloAiRepository()

    val settings: StateFlow<ZyloSettingsState> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ZyloSettingsState())

    val accounts: StateFlow<List<AccountEntity>> = repository.accounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentAccount: StateFlow<AccountEntity?> = repository.currentAccount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allPosts: StateFlow<List<PostEntity>> = repository.posts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stories: StateFlow<List<StoryEntity>> = repository.stories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatThreads: StateFlow<List<ChatThreadEntity>> = repository.threads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultItems: StateFlow<List<VaultItemEntity>> = repository.vaultItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val relations: StateFlow<List<UserRelationEntity>> = repository.relations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Dost (#17) & Meta AI (#47) State
    private val _aiDostMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                isFromUser = false,
                text = "Hey dost! Main hoon tera AI Dost on ZYLO. Study tips, reel ideas, ya bas chill chat — bata kya scene hai?"
            )
        )
    )
    val aiDostMessages: StateFlow<List<AiChatMessage>> = _aiDostMessages.asStateFlow()

    private val _metaAiMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                isFromUser = false,
                text = "Hi! I'm Meta AI on ZYLO. Ask me for trending #hashtags, Reel scripts, photo captions, or quick answers."
            )
        )
    )
    val metaAiMessages: StateFlow<List<AiChatMessage>> = _metaAiMessages.asStateFlow()

    private val _aiUiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiUiState: StateFlow<AiUiState> = _aiUiState.asStateFlow()

    private val _metaSearchAnswer = MutableStateFlow("")
    val metaSearchAnswer: StateFlow<String> = _metaSearchAnswer.asStateFlow()

    private val _isMetaSearchLoading = MutableStateFlow(false)
    val isMetaSearchLoading: StateFlow<Boolean> = _isMetaSearchLoading.asStateFlow()

    private val _metaSearchError = MutableStateFlow<String?>(null)
    val metaSearchError: StateFlow<String?> = _metaSearchError.asStateFlow()

    // Live Call (#31, #32) & Live Broadcast (#6) & Padhai Timer (#14)
    private val _activeCall = MutableStateFlow<ActiveCallState?>(null)
    val activeCall: StateFlow<ActiveCallState?> = _activeCall.asStateFlow()

    private val _liveState = MutableStateFlow(LiveBroadcastState())
    val liveState: StateFlow<LiveBroadcastState> = _liveState.asStateFlow()

    private val _padhaiSecondsRemaining = MutableStateFlow(25 * 60)
    val padhaiSecondsRemaining: StateFlow<Int> = _padhaiSecondsRemaining.asStateFlow()

    private val _isPadhaiTimerRunning = MutableStateFlow(false)
    val isPadhaiTimerRunning: StateFlow<Boolean> = _isPadhaiTimerRunning.asStateFlow()

    private val _toastBanner = MutableStateFlow<String?>(null)
    val toastBanner: StateFlow<String?> = _toastBanner.asStateFlow()

    private val _isOnlineState = MutableStateFlow(true)
    val isOnlineState: StateFlow<Boolean> = _isOnlineState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isOnlineState.value = repository.isOnline()
        }
        // Call timer ticker
        viewModelScope.launch {
            while (true) {
                delay(1000)
                _activeCall.update { current ->
                    current?.copy(elapsedSeconds = current.elapsedSeconds + 1)
                }
                if (_isPadhaiTimerRunning.value && _padhaiSecondsRemaining.value > 0) {
                    _padhaiSecondsRemaining.update { (it - 1).coerceAtLeast(0) }
                }
                if (_liveState.value.isLive) {
                    _liveState.update {
                        it.copy(
                            viewerCount = (it.viewerCount + (-2..5).random()).coerceAtLeast(12),
                            heartCount = it.heartCount + (1..3).random()
                        )
                    }
                }
            }
        }
    }

    fun showBanner(message: String) {
        _toastBanner.value = message
    }

    fun clearBanner() {
        _toastBanner.value = null
    }

    fun refreshConnectivity() {
        _isOnlineState.value = repository.isOnline()
    }

    fun observeComments(postId: Long): Flow<List<CommentEntity>> = repository.observeComments(postId)
    fun observeMessages(threadId: Long): Flow<List<ChatMessageEntity>> = repository.observeMessages(threadId)

    // Account Switching (#56) & Profile Creation (#24)
    fun switchAccount(accountId: Long) = viewModelScope.launch {
        repository.switchAccount(accountId)
        showBanner("Switched account")
    }

    fun saveProfile(
        existing: AccountEntity?,
        name: String,
        handle: String,
        bio: String,
        category: String,
        avatarUri: String?,
        isPrivate: Boolean
    ) = viewModelScope.launch {
        repository.createOrUpdateAccount(existing, name, handle, bio, category, avatarUri, isPrivate)
        showBanner(if (existing == null) "New profile created!" else "Profile updated!")
    }

    // Feed Interactions (#7 Like, #8 Comment, #9 Follow, #22 Save, #38 Repost, #41 Pin, #42 Archive)
    fun toggleLike(post: PostEntity) = viewModelScope.launch { repository.toggleLike(post) }
    fun toggleSave(post: PostEntity) = viewModelScope.launch {
        repository.toggleSave(post)
        showBanner(if (!post.isSaved) "Saved to collection" else "Removed from Saved")
    }
    fun togglePin(post: PostEntity) = viewModelScope.launch {
        repository.togglePin(post)
        showBanner(if (!post.isPinned) "Pinned to Profile" else "Unpinned from Profile")
    }
    fun toggleArchive(post: PostEntity) = viewModelScope.launch {
        repository.toggleArchive(post)
        showBanner(if (!post.isArchived) "Moved to Archive" else "Restored from Archive")
    }
    fun toggleFollow(post: PostEntity) = viewModelScope.launch { repository.toggleFollow(post) }

    fun addComment(post: PostEntity, text: String) = viewModelScope.launch {
        if (text.isBlank()) return@launch
        val handle = currentAccount.value?.handle ?: "@aarav.zylo"
        repository.addComment(post, handle, text.trim())
    }

    fun repostPost(post: PostEntity) = viewModelScope.launch {
        val account = currentAccount.value
        repository.repostPost(post, account?.handle ?: "@aarav.zylo", account?.name ?: "Aarav")
        showBanner("Reposted to your followers!")
    }

    fun publishPost(
        collabHandle: String?,
        imageUri: String?,
        drawableKey: String,
        isVideo: Boolean,
        isReel: Boolean,
        isTrialReel: Boolean,
        isZyloTv: Boolean,
        tvEpisodeTitle: String?,
        caption: String,
        hashtags: String,
        musicTitle: String,
        stickerText: String?,
        productTitle: String?,
        productPrice: String?,
        filterName: String,
        isCloseFriends: Boolean,
        isRemix: Boolean = false,
        remixFromHandle: String? = null
    ) = viewModelScope.launch {
        val account = currentAccount.value
        repository.createPost(
            authorName = account?.name ?: "Aarav Sharma",
            authorHandle = account?.handle ?: "@aarav.zylo",
            collabHandle = collabHandle,
            imageUri = imageUri,
            drawableKey = drawableKey,
            isVideo = isVideo,
            isReel = isReel,
            isTrialReel = isTrialReel,
            isZyloTv = isZyloTv,
            tvEpisodeTitle = tvEpisodeTitle,
            caption = caption.ifBlank { "Shared via ZYLO" },
            hashtags = hashtags,
            musicTitle = musicTitle,
            stickerText = stickerText,
            productTitle = productTitle,
            productPrice = productPrice,
            filterName = filterName,
            isCloseFriends = isCloseFriends,
            isRemix = isRemix,
            remixFromHandle = remixFromHandle
        )
        showBanner(
            when {
                isTrialReel -> "Published as Trial Reel!"
                isZyloTv -> "Published to ZYLO TV!"
                isReel -> "Reel published!"
                else -> "Posted to ZYLO Feed!"
            }
        )
    }

    fun publishStory(
        imageUri: String?,
        drawableKey: String,
        caption: String,
        musicTitle: String,
        stickerText: String?,
        addYoursPrompt: String?,
        isCloseFriends: Boolean,
        isStatus: Boolean,
        statusEmoji: String
    ) = viewModelScope.launch {
        val account = currentAccount.value
        repository.createStory(
            authorName = account?.name ?: "Aarav Sharma",
            authorHandle = account?.handle ?: "@aarav.zylo",
            imageUri = imageUri,
            drawableKey = drawableKey,
            caption = caption.ifBlank { "My ZYLO Story" },
            musicTitle = musicTitle.ifBlank { "Midnight Lavender" },
            stickerText = stickerText,
            addYoursPrompt = addYoursPrompt,
            isCloseFriends = isCloseFriends,
            isStatus = isStatus,
            statusEmoji = statusEmoji
        )
        showBanner(if (isStatus) "Status updated!" else "Story added!")
    }

    fun saveToHighlight(story: StoryEntity, title: String) = viewModelScope.launch {
        repository.saveStoryToHighlight(story, title.ifBlank { "Memories" })
        showBanner("Saved to Highlights!")
    }

    fun joinAddYours(story: StoryEntity) = viewModelScope.launch {
        val account = currentAccount.value
        repository.joinAddYours(
            story,
            account?.name ?: "Aarav Sharma",
            account?.handle ?: "@aarav.zylo"
        )
        showBanner("Added yours to prompt chain!")
    }

    // Notes (#33) & Messaging (#1, #2, #10, #11, #26, #39)
    fun postNote(text: String, musicTitle: String?) = viewModelScope.launch {
        if (text.isBlank()) return@launch
        val account = currentAccount.value
        repository.addNote(
            authorHandle = account?.handle ?: "@aarav.zylo",
            authorName = account?.name?.substringBefore(" ") ?: "Aarav",
            text = text.trim(),
            musicTitle = musicTitle
        )
        showBanner("Note shared for 24h")
    }

    fun sendChatMessage(
        thread: ChatThreadEntity,
        text: String,
        imageUri: String? = null,
        sticker: String? = null,
        simulateOffline: Boolean = false
    ) = viewModelScope.launch {
        val handle = currentAccount.value?.handle ?: "@aarav.zylo"
        repository.sendMessage(thread, handle, text, imageUri, sticker, simulateOffline)
    }

    fun syncOfflineMessages() = viewModelScope.launch {
        refreshConnectivity()
        repository.flushOfflineMessages()
        showBanner("Offline mesh messages synced!")
    }

    fun createNewThread(title: String, handle: String, type: String, memberCount: Int = 2) = viewModelScope.launch {
        repository.createChatThread(title, handle, type, memberCount)
        showBanner("Created $title")
    }

    // Moderation & Close Friends (#21, #49, #50, #51)
    fun toggleCloseFriend(handle: String, name: String) = viewModelScope.launch {
        repository.updateRelation(handle, name) { it.copy(isCloseFriend = !it.isCloseFriend) }
    }
    fun toggleRestrict(handle: String, name: String) = viewModelScope.launch {
        repository.updateRelation(handle, name) { it.copy(isRestricted = !it.isRestricted) }
    }
    fun toggleBlock(handle: String, name: String) = viewModelScope.launch {
        repository.updateRelation(handle, name) { it.copy(isBlocked = !it.isBlocked) }
    }
    fun toggleMute(handle: String, name: String) = viewModelScope.launch {
        repository.updateRelation(handle, name) { it.copy(isMuted = !it.isMuted) }
    }
    fun toggleFollowRelation(handle: String, name: String) = viewModelScope.launch {
        repository.updateRelation(handle, name) { it.copy(isFollowing = !it.isFollowing) }
    }

    // Modes & Preferences (#14 Padhai, #15 Mummy-Papa, #28 Dark, #29 Kids, #48 Privacy)
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    fun setPadhaiMode(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setPadhaiMode(enabled)
        _isPadhaiTimerRunning.value = enabled
        showBanner(if (enabled) "Padhai Mode ON: Distractions hidden!" else "Padhai Mode OFF")
    }
    fun togglePadhaiTimer() {
        _isPadhaiTimerRunning.value = !_isPadhaiTimerRunning.value
    }
    fun resetPadhaiTimer() {
        _padhaiSecondsRemaining.value = 25 * 60
        _isPadhaiTimerRunning.value = false
    }
    fun setMummyPapaMode(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setMummyPapaMode(enabled)
        showBanner(if (enabled) "Mummy-Papa Mode ON: Simple & safe view" else "Mummy-Papa Mode OFF")
    }
    fun setKidsMode(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setKidsMode(enabled)
        showBanner(if (enabled) "Kids Mode ON: Safe creative feed" else "Kids Mode OFF")
    }
    fun updatePrivacy(privateAccount: Boolean, allowDms: Boolean, activityStatus: Boolean, hideStory: Boolean) =
        viewModelScope.launch {
            prefsRepo.updatePrivacy(privateAccount, allowDms, activityStatus, hideStory)
            showBanner("Privacy settings saved")
        }

    // Secret Vault (#18)
    fun addVaultItem(title: String, note: String, imageUri: String?) = viewModelScope.launch {
        repository.addVaultItem(title.ifBlank { "Secret Item" }, note, imageUri)
        showBanner("Locked inside Secret Vault")
    }
    fun deleteVaultItem(id: Long) = viewModelScope.launch { repository.deleteVaultItem(id) }
    fun updateVaultPin(pin: String) = viewModelScope.launch {
        if (pin.length == 4) {
            prefsRepo.updateVaultPin(pin)
            showBanner("Vault PIN updated")
        }
    }

    // Paise wala Game (#16 - Virtual ZYLO Coins)
    fun awardCoins(amount: Int, reason: String) = viewModelScope.launch {
        prefsRepo.addCoins(amount)
        showBanner("+$amount ZYLO Coins: $reason")
    }
    fun spendCoins(amount: Int, item: String) = viewModelScope.launch {
        if (settings.value.zyloCoins >= amount) {
            prefsRepo.addCoins(-amount)
            showBanner("Unlocked $item!")
        } else {
            showBanner("Need $amount ZYLO Coins")
        }
    }

    // Notifications (#25)
    fun markAllNotificationsRead() = viewModelScope.launch { repository.markNotificationsRead() }

    // Calling (#31 Voice Call, #32 Video Call)
    fun startCall(peerName: String, peerHandle: String, isVideo: Boolean) {
        _activeCall.value = ActiveCallState(
            peerName = peerName,
            peerHandle = peerHandle,
            isVideoCall = isVideo
        )
    }
    fun toggleCallMute() { _activeCall.update { it?.copy(isMuted = !it.isMuted) } }
    fun toggleCallSpeaker() { _activeCall.update { it?.copy(isSpeakerOn = !it.isSpeakerOn) } }
    fun toggleCallCamera() { _activeCall.update { it?.copy(isCameraOff = !it.isCameraOff) } }
    fun endCall() { _activeCall.value = null }

    // Live Broadcast (#6)
    fun startLive(title: String) {
        _liveState.value = LiveBroadcastState(
            isLive = true,
            title = title.ifBlank { "Live on ZYLO!" },
            viewerCount = 128,
            heartCount = 24
        )
    }
    fun sendLiveComment(comment: String) {
        if (comment.isBlank()) return
        val handle = currentAccount.value?.handle ?: "@aarav.zylo"
        _liveState.update { it.copy(comments = it.comments + "$handle: $comment") }
    }
    fun sendLiveHeart() {
        _liveState.update { it.copy(heartCount = it.heartCount + 1) }
    }
    fun endLive() {
        val viewers = _liveState.value.viewerCount
        _liveState.value = LiveBroadcastState(isLive = false)
        viewModelScope.launch {
            repository.addNotification(
                "Live Ended",
                "Your ZYLO Live reached $viewers viewers!",
                "BROADCAST"
            )
        }
        showBanner("Live ended ($viewers peak viewers)")
    }

    // Firebase AI Logic: AI Dost (#17) & Meta AI (#47)
    fun sendAiMessage(persona: ZyloAiPersona, prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return

        val stateFlow = if (persona == ZyloAiPersona.AI_DOST) _aiDostMessages else _metaAiMessages
        val historySnapshot = stateFlow.value
        val userMsg = AiChatMessage(isFromUser = true, text = trimmed)
        val placeholderId = System.nanoTime()
        stateFlow.value = historySnapshot + userMsg + AiChatMessage(
            id = placeholderId,
            isFromUser = false,
            text = "",
            isStreaming = true
        )
        _aiUiState.value = AiUiState.Loading

        viewModelScope.launch {
            try {
                val fullReply = aiRepo.streamChatReply(
                    persona = persona,
                    history = historySnapshot,
                    userPrompt = trimmed
                ) { partial ->
                    _aiUiState.value = AiUiState.Streaming
                    stateFlow.update { list ->
                        list.map { msg ->
                            if (msg.id == placeholderId) {
                                msg.copy(text = partial, isStreaming = true)
                            } else msg
                        }
                    }
                }
                if (fullReply.isNotBlank()) {
                    stateFlow.update { list ->
                        list.map { msg ->
                            if (msg.id == placeholderId) {
                                msg.copy(text = fullReply, isStreaming = false)
                            } else msg
                        }
                    }
                    _aiUiState.value = AiUiState.Idle
                } else {
                    stateFlow.update { list -> list.filterNot { it.id == placeholderId } }
                    _aiUiState.value = AiUiState.Error("Empty response from AI.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI request timed out", e)
                stateFlow.update { list -> list.filterNot { it.id == placeholderId } }
                _aiUiState.value = AiUiState.Error("Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                stateFlow.update { list -> list.filterNot { it.id == placeholderId } }
                _aiUiState.value = AiUiState.Error(e.localizedMessage ?: "AI request failed.")
            }
        }
    }

    fun askMetaAiSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        _isMetaSearchLoading.value = true
        _metaSearchError.value = null
        _metaSearchAnswer.value = ""

        viewModelScope.launch {
            try {
                val reply = aiRepo.streamQuickAssist(
                    "Answer concisely for a ZYLO social user searching: \"$trimmed\". Suggest 3 relevant #hashtags at the end."
                ) { partial ->
                    _metaSearchAnswer.value = partial
                }
                if (reply.isBlank()) {
                    _metaSearchError.value = "No response from Meta AI."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Meta AI search timed out", e)
                _metaSearchError.value = "Meta AI search timed out. Try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Meta AI search failed", e)
                _metaSearchError.value = e.localizedMessage ?: "Meta AI unavailable."
            } finally {
                _isMetaSearchLoading.value = false
            }
        }
    }
}
