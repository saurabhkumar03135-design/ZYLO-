package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.*
import kotlinx.coroutines.flow.Flow

class ZyloRepository(
    private val context: Context,
    private val db: ZyloDatabase
) {
    val accounts: Flow<List<AccountEntity>> = db.accountDao().observeAccounts()
    val currentAccount: Flow<AccountEntity?> = db.accountDao().observeCurrentAccount()
    val posts: Flow<List<PostEntity>> = db.postDao().observeAllPosts()
    val stories: Flow<List<StoryEntity>> = db.storyDao().observeStories()
    val notes: Flow<List<NoteEntity>> = db.noteDao().observeNotes()
    val threads: Flow<List<ChatThreadEntity>> = db.chatDao().observeThreads()
    val vaultItems: Flow<List<VaultItemEntity>> = db.vaultDao().observeVaultItems()
    val notifications: Flow<List<NotificationEntity>> = db.notificationDao().observeNotifications()
    val relations: Flow<List<UserRelationEntity>> = db.userRelationDao().observeRelations()

    fun observeComments(postId: Long): Flow<List<CommentEntity>> =
        db.commentDao().observeCommentsForPost(postId)

    fun observeMessages(threadId: Long): Flow<List<ChatMessageEntity>> =
        db.chatDao().observeMessages(threadId)

    fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun ensureSeeded() {
        if (db.accountDao().countAccounts() == 0) {
            db.accountDao().insertAccount(
                AccountEntity(
                    name = "Aarav Sharma",
                    handle = "@aarav.zylo",
                    bio = "Visual Storyteller | Purple Aesthetics & Reels | Mumbai",
                    category = "Digital Creator",
                    avatarColorHex = 0xFFA855F7,
                    followersCount = 14800,
                    followingCount = 412,
                    isVerified = true,
                    isCurrent = true
                )
            )
            db.accountDao().insertAccount(
                AccountEntity(
                    name = "Aarav Studio",
                    handle = "@aarav.lens",
                    bio = "Color Grading, Neon Nights & ZYLO TV Originals",
                    category = "Photography Studio",
                    avatarColorHex = 0xFFEC4899,
                    followersCount = 6200,
                    followingCount = 128,
                    isVerified = true,
                    isCurrent = false
                )
            )
            db.accountDao().insertAccount(
                AccountEntity(
                    name = "Aarav Study",
                    handle = "@aarav.padhai",
                    bio = "Padhai Mode Focus Notes | Kotlin & Physics",
                    category = "Education",
                    avatarColorHex = 0xFF7C3AED,
                    followersCount = 890,
                    followingCount = 64,
                    isVerified = false,
                    isCurrent = false
                )
            )
        }

        if (db.userRelationDao().countRelations() == 0) {
            listOf(
                UserRelationEntity("@neha.vibes", "Neha Kapoor", "Fashion & Reels", isFollowing = true, isFriend = true, isCloseFriend = true),
                UserRelationEntity("@rohan.beats", "Rohan Verma", "Music Producer", isFollowing = true, isFriend = true, isCloseFriend = true),
                UserRelationEntity("@kabir.tech", "Kabir Mehta", "Study & Tech", isFollowing = true, isFriend = true, isCloseFriend = false),
                UserRelationEntity("@zara.travels", "Zara Khan", "Travel Filmmaker", isFollowing = true, isFriend = false, isCloseFriend = false),
                UserRelationEntity("@pixel.club", "Pixel Art Club", "Design Community", isFollowing = false, isFriend = false, isCloseFriend = false)
            ).forEach { db.userRelationDao().upsertRelation(it) }
        }

        if (db.postDao().countPosts() == 0) {
            val p1 = db.postDao().insertPost(
                PostEntity(
                    authorName = "Neha Kapoor",
                    authorHandle = "@neha.vibes",
                    collabHandle = "@aarav.zylo",
                    drawableKey = "neon_city",
                    isVideo = false,
                    caption = "Rainy violet nights in Neo Tokyo. Shot on ZYLO Filter Cam with Neon Glow!",
                    hashtags = "#NeonNights #ZyloVibes #PurpleAesthetic #StreetShot",
                    musicTitle = "Midnight Lavender • Zylo Beats",
                    stickerText = "Night Vibes",
                    productTagTitle = "Violet Prism Jacket",
                    productTagPrice = "₹2,499",
                    filterName = "Neon Tokyo",
                    isPinned = true,
                    likesCount = 1420,
                    commentsCount = 2,
                    repostsCount = 34,
                    isFriendPost = true,
                    isFollowingAuthor = true,
                    isKidSafe = true,
                    isStudyRelated = false
                )
            )
            db.commentDao().insertComment(CommentEntity(postId = p1, authorHandle = "@rohan.beats", text = "Color grading is next level!"))
            db.commentDao().insertComment(CommentEntity(postId = p1, authorHandle = "@kabir.tech", text = "Pure purple aesthetic!"))

            val p2 = db.postDao().insertPost(
                PostEntity(
                    authorName = "Rohan Verma",
                    authorHandle = "@rohan.beats",
                    drawableKey = "studio_vibe",
                    isVideo = true,
                    durationLabel = "0:42",
                    caption = "Cooking a fresh LoFi beat for Padhai Mode & late night reels. Tap to listen!",
                    hashtags = "#LoFiBeats #StudyMusic #CreatorStudio #ZyloMusic",
                    musicTitle = "Aura Sounds • Original Mix",
                    stickerText = "Studio Session",
                    productTagTitle = "Aura Studio Headphones",
                    productTagPrice = "₹4,999",
                    filterName = "Royal Purple",
                    likesCount = 890,
                    commentsCount = 1,
                    repostsCount = 19,
                    isFriendPost = true,
                    isFollowingAuthor = true,
                    isKidSafe = true,
                    isStudyRelated = true
                )
            )
            db.commentDao().insertComment(CommentEntity(postId = p2, authorHandle = "@neha.vibes", text = "Using this audio in my next Reel!"))

            db.postDao().insertPost(
                PostEntity(
                    authorName = "Zara Khan",
                    authorHandle = "@zara.travels",
                    drawableKey = "travel_sunset",
                    isVideo = false,
                    caption = "Cliffside dusk & golden lanterns over the lavender sea. Save this spot for your bucket list!",
                    hashtags = "#TravelDiaries #SunsetGlow #ExploreZylo #Wanderlust",
                    musicTitle = "Ocean Dusk • Acoustic",
                    stickerText = "Bucket List",
                    isCloseFriends = true,
                    likesCount = 2310,
                    commentsCount = 18,
                    repostsCount = 52,
                    isFriendPost = false,
                    isFollowingAuthor = true,
                    isKidSafe = true,
                    isStudyRelated = false
                )
            )

            db.postDao().insertPost(
                PostEntity(
                    authorName = "Kabir Mehta",
                    authorHandle = "@kabir.tech",
                    drawableKey = "studio_vibe",
                    isVideo = true,
                    isReel = true,
                    isTrialReel = false,
                    durationLabel = "0:28",
                    caption = "3 Jetpack Compose animations every Android dev should know in 2026!",
                    hashtags = "#AndroidDev #PadhaiMode #CodingReels #TechTips",
                    musicTitle = "Cyber Synth • Focus",
                    stickerText = "Code Tip",
                    likesCount = 3150,
                    commentsCount = 41,
                    repostsCount = 96,
                    isFriendPost = true,
                    isFollowingAuthor = true,
                    isKidSafe = true,
                    isStudyRelated = true
                )
            )

            db.postDao().insertPost(
                PostEntity(
                    authorName = "Neha Kapoor",
                    authorHandle = "@neha.vibes",
                    drawableKey = "dance_stage",
                    isVideo = true,
                    isReel = true,
                    isTrialReel = true,
                    durationLabel = "0:19",
                    caption = "Testing this neon stage choreography as a Trial Reel first — what do you think?",
                    hashtags = "#TrialReel #DanceVibes #ZyloReels #StageLights",
                    musicTitle = "Electric Pulse • DJ Nova",
                    stickerText = "Trial Reel",
                    likesCount = 640,
                    commentsCount = 12,
                    repostsCount = 8,
                    isFriendPost = true,
                    isFollowingAuthor = true,
                    isKidSafe = true,
                    isStudyRelated = false
                )
            )

            db.postDao().insertPost(
                PostEntity(
                    authorName = "Aarav Studio",
                    authorHandle = "@aarav.lens",
                    drawableKey = "neon_city",
                    isVideo = true,
                    isZyloTv = true,
                    tvEpisodeTitle = "EP 04: Night Street Cinematography Masterclass",
                    durationLabel = "14:20",
                    caption = "Full ZYLO TV episode: How to shoot moody purple cityscapes on a mobile gimbal.",
                    hashtags = "#ZyloTV #Filmmaking #Cinematography #Masterclass",
                    musicTitle = "Cinema Ambience • Score",
                    likesCount = 4120,
                    commentsCount = 74,
                    repostsCount = 112,
                    isFriendPost = false,
                    isFollowingAuthor = true,
                    isKidSafe = true,
                    isStudyRelated = true
                )
            )
        }

        if (db.storyDao().countStories() == 0) {
            db.storyDao().insertStory(
                StoryEntity(
                    authorName = "Neha Kapoor",
                    authorHandle = "@neha.vibes",
                    drawableKey = "neon_city",
                    caption = "Late night chai & city lights!",
                    musicTitle = "Midnight Lavender",
                    stickerText = "Add Yours: Midnight View",
                    addYoursPrompt = "Show your midnight vibe",
                    addYoursCount = 42,
                    isCloseFriends = true,
                    isStatus = true,
                    statusEmoji = "🌙"
                )
            )
            db.storyDao().insertStory(
                StoryEntity(
                    authorName = "Rohan Verma",
                    authorHandle = "@rohan.beats",
                    drawableKey = "studio_vibe",
                    caption = "New track dropping at 9 PM!",
                    musicTitle = "Aura Sounds",
                    stickerText = "New Drop",
                    isStatus = true,
                    statusEmoji = "🎧"
                )
            )
            db.storyDao().insertStory(
                StoryEntity(
                    authorName = "Zara Khan",
                    authorHandle = "@zara.travels",
                    drawableKey = "travel_sunset",
                    caption = "Golden hour views",
                    musicTitle = "Ocean Dusk",
                    isHighlight = true,
                    highlightTitle = "Trips 2026"
                )
            )
            db.storyDao().insertStory(
                StoryEntity(
                    authorName = "Aarav Sharma",
                    authorHandle = "@aarav.zylo",
                    drawableKey = "dance_stage",
                    caption = "Concert memories",
                    musicTitle = "Electric Pulse",
                    isHighlight = true,
                    highlightTitle = "Stage"
                )
            )
        }

        if (db.noteDao().observeNotes().let { false }) {
            // Notes seeded below via thread check
        }

        if (db.chatDao().countThreads() == 0) {
            db.noteDao().insertNote(
                NoteEntity(
                    authorHandle = "@neha.vibes",
                    authorName = "Neha",
                    text = "Editing new Neon Reel",
                    musicTitle = "Midnight Lavender"
                )
            )
            db.noteDao().insertNote(
                NoteEntity(
                    authorHandle = "@rohan.beats",
                    authorName = "Rohan",
                    text = "Padhai + LoFi mode ON",
                    musicTitle = "Aura Focus"
                )
            )
            db.noteDao().insertNote(
                NoteEntity(
                    authorHandle = "@kabir.tech",
                    authorName = "Kabir",
                    text = "Coffee & Kotlin!",
                    musicTitle = null
                )
            )

            val dmId = db.chatDao().insertThread(
                ChatThreadEntity(
                    title = "Neha Kapoor",
                    handle = "@neha.vibes",
                    threadType = "DM",
                    lastMessage = "Loved our collab post! Check insights"
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = dmId,
                    senderHandle = "@neha.vibes",
                    text = "Hey! Loved our collab post! Check the reach insights!",
                    isFromMe = false
                )
            )

            val groupId = db.chatDao().insertThread(
                ChatThreadEntity(
                    title = "Purple Creators Squad",
                    handle = "#squad",
                    threadType = "GROUP",
                    memberCount = 8,
                    lastMessage = "Rohan: Dropping new reel audio tonight"
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = groupId,
                    senderHandle = "@rohan.beats",
                    text = "Dropping new reel audio tonight! Who wants early access?",
                    isFromMe = false
                )
            )

            val broadcastId = db.chatDao().insertThread(
                ChatThreadEntity(
                    title = "Aarav's Creator Channel",
                    handle = "@aarav.zylo",
                    threadType = "BROADCAST",
                    memberCount = 1480,
                    lastMessage = "Vote for the next ZYLO TV episode!"
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = broadcastId,
                    senderHandle = "@aarav.zylo",
                    text = "Welcome to my Broadcast Channel! Next ZYLO TV tutorial drops Friday!",
                    isFromMe = true
                )
            )

            val offlineId = db.chatDao().insertThread(
                ChatThreadEntity(
                    title = "Nearby Mesh: Kabir (Wi-Fi Direct)",
                    handle = "@kabir.tech",
                    threadType = "OFFLINE",
                    memberCount = 2,
                    lastMessage = "Bina internet local peer ready"
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    threadId = offlineId,
                    senderHandle = "@kabir.tech",
                    text = "Connected on local mesh! Messages queue offline & sync anytime.",
                    isFromMe = false
                )
            )
        }

        if (db.notificationDao().countNotifications() == 0) {
            db.notificationDao().insertNotification(
                NotificationEntity(
                    title = "Collab Accepted",
                    message = "@neha.vibes accepted your Collab Post on #NeonNights",
                    category = "COLLAB"
                )
            )
            db.notificationDao().insertNotification(
                NotificationEntity(
                    title = "Trial Reel Update",
                    message = "Your Trial Reel reached 640 non-followers (+32% engagement)",
                    category = "TRIAL"
                )
            )
            db.notificationDao().insertNotification(
                NotificationEntity(
                    title = "New Follower",
                    message = "@zara.travels started following you",
                    category = "FOLLOW"
                )
            )
        }
    }

    suspend fun switchAccount(accountId: Long) = db.accountDao().switchCurrentAccount(accountId)

    suspend fun createOrUpdateAccount(
        existing: AccountEntity?,
        name: String,
        handle: String,
        bio: String,
        category: String,
        avatarUri: String?,
        isPrivate: Boolean
    ) {
        val normalizedHandle = if (handle.startsWith("@")) handle else "@$handle"
        if (existing != null) {
            db.accountDao().updateAccount(
                existing.copy(
                    name = name,
                    handle = normalizedHandle,
                    bio = bio,
                    category = category,
                    avatarUri = avatarUri ?: existing.avatarUri,
                    isPrivateAccount = isPrivate
                )
            )
        } else {
            val newId = db.accountDao().insertAccount(
                AccountEntity(
                    name = name,
                    handle = normalizedHandle,
                    bio = bio,
                    category = category,
                    avatarUri = avatarUri,
                    isCurrent = false,
                    isPrivateAccount = isPrivate
                )
            )
            db.accountDao().switchCurrentAccount(newId)
        }
    }

    suspend fun toggleLike(post: PostEntity) {
        val nextLiked = !post.isLiked
        db.postDao().updatePost(
            post.copy(
                isLiked = nextLiked,
                likesCount = (post.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun toggleSave(post: PostEntity) {
        db.postDao().updatePost(post.copy(isSaved = !post.isSaved))
    }

    suspend fun togglePin(post: PostEntity) {
        db.postDao().updatePost(post.copy(isPinned = !post.isPinned))
    }

    suspend fun toggleArchive(post: PostEntity) {
        db.postDao().updatePost(post.copy(isArchived = !post.isArchived))
    }

    suspend fun toggleFollow(post: PostEntity) {
        val next = !post.isFollowingAuthor
        db.postDao().updatePost(post.copy(isFollowingAuthor = next))
        val rel = db.userRelationDao().getByHandle(post.authorHandle)
        if (rel != null) {
            db.userRelationDao().upsertRelation(rel.copy(isFollowing = next))
        } else {
            db.userRelationDao().upsertRelation(
                UserRelationEntity(
                    handle = post.authorHandle,
                    displayName = post.authorName,
                    isFollowing = next
                )
            )
        }
    }

    suspend fun addComment(post: PostEntity, authorHandle: String, text: String) {
        db.commentDao().insertComment(
            CommentEntity(
                postId = post.id,
                authorHandle = authorHandle,
                text = text
            )
        )
        db.postDao().updatePost(post.copy(commentsCount = post.commentsCount + 1))
        db.notificationDao().insertNotification(
            NotificationEntity(
                title = "New Comment",
                message = "$authorHandle commented: $text",
                category = "COMMENT"
            )
        )
    }

    suspend fun repostPost(post: PostEntity, currentHandle: String, currentName: String) {
        if (!post.isReposted) {
            db.postDao().updatePost(
                post.copy(isReposted = true, repostsCount = post.repostsCount + 1)
            )
            db.postDao().insertPost(
                post.copy(
                    id = 0,
                    authorName = "$currentName (Reposted)",
                    authorHandle = currentHandle,
                    collabHandle = post.authorHandle,
                    isReposted = true,
                    isPinned = false,
                    createdAt = System.currentTimeMillis()
                )
            )
            db.notificationDao().insertNotification(
                NotificationEntity(
                    title = "Repost Shared",
                    message = "You reposted ${post.authorHandle}'s post to your followers",
                    category = "LIKE"
                )
            )
        }
    }

    suspend fun createPost(
        authorName: String,
        authorHandle: String,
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
    ) {
        db.postDao().insertPost(
            PostEntity(
                authorName = authorName,
                authorHandle = authorHandle,
                collabHandle = collabHandle?.takeIf { it.isNotBlank() },
                drawableKey = drawableKey,
                imageUri = imageUri,
                isVideo = isVideo || isReel || isZyloTv,
                isReel = isReel,
                isTrialReel = isTrialReel,
                isZyloTv = isZyloTv,
                tvEpisodeTitle = tvEpisodeTitle,
                caption = caption,
                hashtags = hashtags.ifBlank { "#ZyloApp #PurpleVibes" },
                musicTitle = musicTitle.ifBlank { "Midnight Lavender • Zylo Beats" },
                stickerText = stickerText?.takeIf { it.isNotBlank() },
                productTagTitle = productTitle?.takeIf { it.isNotBlank() },
                productTagPrice = productPrice?.takeIf { it.isNotBlank() },
                filterName = filterName,
                isCloseFriends = isCloseFriends,
                isRemix = isRemix,
                remixFromHandle = remixFromHandle,
                isFriendPost = true,
                isFollowingAuthor = true
            )
        )
    }

    suspend fun createStory(
        authorName: String,
        authorHandle: String,
        imageUri: String?,
        drawableKey: String,
        caption: String,
        musicTitle: String,
        stickerText: String?,
        addYoursPrompt: String?,
        isCloseFriends: Boolean,
        isStatus: Boolean,
        statusEmoji: String,
        isHighlight: Boolean = false,
        highlightTitle: String? = null
    ) {
        db.storyDao().insertStory(
            StoryEntity(
                authorName = authorName,
                authorHandle = authorHandle,
                drawableKey = drawableKey,
                imageUri = imageUri,
                caption = caption,
                musicTitle = musicTitle,
                stickerText = stickerText,
                addYoursPrompt = addYoursPrompt,
                addYoursCount = if (!addYoursPrompt.isNullOrBlank()) 1 else 0,
                isCloseFriends = isCloseFriends,
                isHighlight = isHighlight,
                highlightTitle = highlightTitle,
                isStatus = isStatus,
                statusEmoji = statusEmoji
            )
        )
    }

    suspend fun saveStoryToHighlight(story: StoryEntity, title: String) {
        db.storyDao().updateStory(story.copy(isHighlight = true, highlightTitle = title))
    }

    suspend fun joinAddYours(story: StoryEntity, authorName: String, authorHandle: String) {
        db.storyDao().updateStory(story.copy(addYoursCount = story.addYoursCount + 1))
        db.storyDao().insertStory(
            StoryEntity(
                authorName = authorName,
                authorHandle = authorHandle,
                drawableKey = story.drawableKey,
                caption = "My take on: ${story.addYoursPrompt ?: story.caption}",
                musicTitle = story.musicTitle,
                stickerText = "Add Yours",
                addYoursPrompt = story.addYoursPrompt,
                addYoursCount = story.addYoursCount + 1
            )
        )
    }

    suspend fun addNote(authorHandle: String, authorName: String, text: String, musicTitle: String?) {
        db.noteDao().insertNote(
            NoteEntity(
                authorHandle = authorHandle,
                authorName = authorName,
                text = text,
                musicTitle = musicTitle?.takeIf { it.isNotBlank() }
            )
        )
    }

    suspend fun sendMessage(
        thread: ChatThreadEntity,
        senderHandle: String,
        text: String,
        imageUri: String? = null,
        sticker: String? = null,
        forceOfflineQueue: Boolean = false
    ) {
        val offline = forceOfflineQueue || (thread.threadType == "OFFLINE" && !isOnline())
        db.chatDao().insertMessage(
            ChatMessageEntity(
                threadId = thread.id,
                senderHandle = senderHandle,
                text = text,
                imageUri = imageUri,
                sticker = sticker,
                isOfflineQueued = offline,
                isFromMe = true
            )
        )
        val preview = when {
            imageUri != null -> "Sent a photo"
            sticker != null -> "Sticker: $sticker"
            else -> text
        }
        db.chatDao().updateThread(
            thread.copy(lastMessage = preview, updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun flushOfflineMessages() {
        db.chatDao().flushOfflineQueue()
    }

    suspend fun createChatThread(
        title: String,
        handle: String,
        type: String,
        memberCount: Int
    ): Long {
        return db.chatDao().insertThread(
            ChatThreadEntity(
                title = title,
                handle = handle,
                threadType = type,
                memberCount = memberCount,
                lastMessage = "Thread created"
            )
        )
    }

    suspend fun updateRelation(
        handle: String,
        displayName: String,
        transform: (UserRelationEntity) -> UserRelationEntity
    ) {
        val existing = db.userRelationDao().getByHandle(handle)
            ?: UserRelationEntity(handle = handle, displayName = displayName)
        db.userRelationDao().upsertRelation(transform(existing))
    }

    suspend fun addVaultItem(title: String, note: String, imageUri: String?) {
        db.vaultDao().insertVaultItem(
            VaultItemEntity(title = title, secretNote = note, imageUri = imageUri)
        )
    }

    suspend fun deleteVaultItem(id: Long) = db.vaultDao().deleteVaultItem(id)

    suspend fun markNotificationsRead() = db.notificationDao().markAllRead()

    suspend fun addNotification(title: String, message: String, category: String) {
        db.notificationDao().insertNotification(
            NotificationEntity(title = title, message = message, category = category)
        )
    }
}
