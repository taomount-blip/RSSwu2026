package com.rssee.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.rssee.data.local.entity.FeedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedDao {

    @Query("SELECT * FROM feeds ORDER BY category ASC, title ASC")
    fun getAllFeeds(): Flow<List<FeedEntity>>

    @Query("SELECT * FROM feeds ORDER BY title ASC")
    suspend fun getFeedsOnce(): List<FeedEntity>

    @Query("SELECT * FROM feeds WHERE id = :feedId")
    suspend fun getFeedById(feedId: Long): FeedEntity?

    @Query("SELECT * FROM feeds WHERE id = :feedId")
    fun getFeedByIdFlow(feedId: Long): Flow<FeedEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeed(feed: FeedEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeds(feeds: List<FeedEntity>): List<Long>

    @Update
    suspend fun updateFeed(feed: FeedEntity)

    @Delete
    suspend fun deleteFeed(feed: FeedEntity)

    @Query("DELETE FROM feeds WHERE id = :feedId")
    suspend fun deleteFeedById(feedId: Long)

    @Query("DELETE FROM feeds")
    suspend fun deleteAllFeeds()

    @Query("SELECT COUNT(*) FROM feeds")
    fun getFeedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM feeds WHERE url = :url")
    suspend fun getFeedCountByUrl(url: String): Int

    @Query("UPDATE feeds SET unread_count = (SELECT COUNT(*) FROM articles WHERE feed_id = :feedId AND is_read = 0)")
    suspend fun updateUnreadCount(feedId: Long)

    @Query("UPDATE feeds SET last_fetch = :timestamp WHERE id = :feedId")
    suspend fun updateLastFetch(feedId: Long, timestamp: Long)
}
