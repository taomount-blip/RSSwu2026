package com.rssee.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rssee.data.local.entity.ArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query("""
        SELECT * FROM articles 
        WHERE feed_id IN (:feedIds) 
        ORDER BY publish_at DESC
    """)
    fun getArticlesByFeedIds(feedIds: List<Long>): Flow<List<ArticleEntity>>

    @Query("""
        SELECT * FROM articles 
        WHERE feed_id = :feedId 
        ORDER BY publish_at DESC
    """)
    fun getArticlesByFeedId(feedId: Long): Flow<List<ArticleEntity>>

    @Query("""
        SELECT * FROM articles 
        WHERE feed_id = :feedId AND is_read = 0 
        ORDER BY publish_at DESC
    """)
    fun getUnreadArticlesByFeedId(feedId: Long): Flow<List<ArticleEntity>>

    @Query("""
        SELECT * FROM articles 
        WHERE feed_id = :feedId AND is_fav = 1 
        ORDER BY publish_at DESC
    """)
    fun getFavoriteArticlesByFeedId(feedId: Long): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles ORDER BY publish_at DESC LIMIT 1")
    suspend fun getLatestArticle(): ArticleEntity?

    @Query("SELECT * FROM articles WHERE id = :articleId")
    suspend fun getArticleById(articleId: Long): ArticleEntity?

    @Query("SELECT * FROM articles WHERE id = :articleId")
    fun getArticleByIdFlow(articleId: Long): Flow<ArticleEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: ArticleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<ArticleEntity>)

    @Update
    suspend fun updateArticle(article: ArticleEntity)

    @Delete
    suspend fun deleteArticle(article: ArticleEntity)

    @Query("DELETE FROM articles WHERE feed_id = :feedId")
    suspend fun deleteArticlesByFeedId(feedId: Long)

    @Query("DELETE FROM articles")
    suspend fun deleteAllArticles()

    @Query("UPDATE articles SET is_read = 1 WHERE id = :articleId")
    suspend fun markAsRead(articleId: Long)

    @Query("UPDATE articles SET is_read = 0 WHERE id = :articleId")
    suspend fun markAsUnread(articleId: Long)

    @Query("UPDATE articles SET is_read = 1 WHERE feed_id = :feedId")
    suspend fun markAllAsReadByFeedId(feedId: Long)

    @Query("UPDATE articles SET is_fav = CASE WHEN is_fav = 0 THEN 1 ELSE 0 END WHERE id = :articleId")
    suspend fun toggleFavorite(articleId: Long)

    @Query("UPDATE articles SET translated_content = :translatedContent WHERE id = :articleId")
    suspend fun updateTranslatedContent(articleId: Long, translatedContent: String)

    @Query("SELECT COUNT(*) FROM articles WHERE feed_id = :feedId AND is_read = 0")
    fun getUnreadCountByFeedId(feedId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM articles")
    fun getTotalArticleCount(): Flow<Int>

    @Query("SELECT link FROM articles WHERE feed_id = :feedId")
    suspend fun getAllLinksByFeedId(feedId: Long): List<String>
}
