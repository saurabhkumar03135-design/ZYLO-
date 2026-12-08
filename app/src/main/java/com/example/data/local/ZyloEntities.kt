package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val handle: String,
    val bio: String,
    val category: String = "Digital Creator",
    val avatarColorHex: Long = 0xFFA855F7,
    val avatarUri: String? = null,
    val followersCount: Int = 1240,
    val followingCount: Int = 385,
    val isVerified: Boolean = true,
    val isCurrent: Boolean = false,
    val isPrivateAccount: Boolean = false
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val authorHandle: String,
    val collabHandle: String? = null,
    val drawableKey: String,
    val imageUri: String? = null,
    val isVideo: Boolean = false,
    val isReel: Boolean = false,
    val isTrialReel: Boolean = false,
    val isZyloTv: Boolean = false,
    val tvEpisodeTitle: String? = null,
    val durationLabel: String = "0:24",
    val caption: String,
    val hashtags: String = "#ZyloVibes #PurpleAesthetic",
    val musicTitle: String = "Midnight Lavender • Zylo Beats",
    val stickerText: String? = null,
    val productTagTitle: String? = null,
    val productTagPrice: String? = null,
    val filterName: String = "Original",
    val isCloseFriends: Boolean = false,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isSaved: Boolean = false,
    val isLiked: Boolean = false,
    val likesCount: Int = 128,
    val commentsCount: Int = 14,
    val repostsCount: Int = 6,
    val isReposted: Boolean = false,
    val isRemix: Boolean = false,
    val remixFromHandle: String? = null,
    val isFriendPost: Boolean = false,
    val isFollowingAuthor: Boolean = true,
    val isKidSafe: Boolean = true,
    val isStudyRelated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val authorHandle: String,
    val text: String,
    val isFromRestrictedUser: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val authorHandle: String,
    val drawableKey: String,
    val imageUri: String? = null,
    val caption: String,
    val musicTitle: String = "Violet Sky • LoFi",
    val stickerText: String? = null,
    val addYoursPrompt: String? = null,
    val addYoursCount: Int = 0,
    val isCloseFriends: Boolean = false,
    val isHighlight: Boolean = false,
    val highlightTitle: String? = null,
    val isStatus: Boolean = false,
    val statusEmoji: String = "✨",
    val isViewed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorHandle: String,
    val authorName: String,
    val text: String,
    val musicTitle: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_threads")
data class ChatThreadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val handle: String,
    val threadType: String, // "DM", "GROUP", "BROADCAST", "OFFLINE"
    val memberCount: Int = 2,
    val lastMessage: String,
    val isMuted: Boolean = false,
    val isRestricted: Boolean = false,
    val isBlocked: Boolean = false,
    val unreadCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threadId: Long,
    val senderHandle: String,
    val text: String,
    val imageUri: String? = null,
    val sticker: String? = null,
    val isOfflineQueued: Boolean = false,
    val isFromMe: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault_items")
data class VaultItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val secretNote: String,
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val category: String, // "LIKE", "COMMENT", "FOLLOW", "COLLAB", "TRIAL", "BROADCAST"
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_relations")
data class UserRelationEntity(
    @PrimaryKey val handle: String,
    val displayName: String,
    val category: String = "Creator",
    val isFollowing: Boolean = true,
    val isFriend: Boolean = false,
    val isCloseFriend: Boolean = false,
    val isRestricted: Boolean = false,
    val isBlocked: Boolean = false,
    val isMuted: Boolean = false
)
