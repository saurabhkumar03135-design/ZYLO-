package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        PostEntity::class,
        CommentEntity::class,
        StoryEntity::class,
        NoteEntity::class,
        ChatThreadEntity::class,
        ChatMessageEntity::class,
        VaultItemEntity::class,
        NotificationEntity::class,
        UserRelationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ZyloDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun postDao(): PostDao
    abstract fun commentDao(): CommentDao
    abstract fun storyDao(): StoryDao
    abstract fun noteDao(): NoteDao
    abstract fun chatDao(): ChatDao
    abstract fun vaultDao(): VaultDao
    abstract fun notificationDao(): NotificationDao
    abstract fun userRelationDao(): UserRelationDao

    companion object {
        @Volatile
        private var INSTANCE: ZyloDatabase? = null

        fun getInstance(context: Context): ZyloDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZyloDatabase::class.java,
                    "zylo_social.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
