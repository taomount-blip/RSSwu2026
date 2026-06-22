package com.rssee.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rssee.data.local.dao.ArticleDao
import com.rssee.data.local.dao.FeedDao
import com.rssee.data.local.entity.ArticleEntity
import com.rssee.data.local.entity.FeedEntity

@Database(
    entities = [FeedEntity::class, ArticleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun feedDao(): FeedDao
    abstract fun articleDao(): ArticleDao
}
