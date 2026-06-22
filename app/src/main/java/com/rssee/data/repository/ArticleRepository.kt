package com.rssee.data.repository

import com.rssee.data.local.dao.ArticleDao
import com.rssee.data.local.dao.FeedDao
import com.rssee.data.local.entity.ArticleEntity
import com.rssee.domain.model.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArticleRepository @Inject constructor(
    private val articleDao: ArticleDao,
    private val feedDao: FeedDao
) {

    /**
     * 获取指定订阅源的文章
     */
    fun getArticlesByFeedId(feedId: Long): Flow<List<Article>> {
        return articleDao.getArticlesByFeedId(feedId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * 获取多个订阅源的文章（首页全局视图）
     */
    fun getAllArticles(feedIds: List<Long>): Flow<List<Article>> {
        if (feedIds.isEmpty()) {
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }
        return articleDao.getArticlesByFeedIds(feedIds).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * 获取指定订阅源的未读文章
     */
    fun getUnreadArticlesByFeedId(feedId: Long): Flow<List<Article>> {
        return articleDao.getUnreadArticlesByFeedId(feedId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * 获取指定订阅源的收藏文章
     */
    fun getFavoriteArticlesByFeedId(feedId: Long): Flow<List<Article>> {
        return articleDao.getFavoriteArticlesByFeedId(feedId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * 获取文章详情
     */
    suspend fun getArticleById(articleId: Long): Article? {
        val entity = articleDao.getArticleById(articleId) ?: return null
        val feed = feedDao.getFeedById(entity.feedId)
        return entity.toDomain(feed?.title ?: "")
    }

    /**
     * 获取文章详情的 Flow
     */
    fun getArticleByIdFlow(articleId: Long): Flow<Article?> {
        return articleDao.getArticleByIdFlow(articleId).map { entity ->
            entity?.toDomain()
        }
    }

    /**
     * 标记为已读
     */
    suspend fun markAsRead(articleId: Long) {
        articleDao.markAsRead(articleId)
        // 更新对应订阅源的未读数
        val article = articleDao.getArticleById(articleId)
        article?.let { feedDao.updateUnreadCount(it.feedId) }
    }

    /**
     * 切换收藏状态
     */
    suspend fun toggleFavorite(articleId: Long) {
        articleDao.toggleFavorite(articleId)
    }

    /**
     * 保存翻译内容
     */
    suspend fun saveTranslation(articleId: Long, translatedContent: String) {
        articleDao.updateTranslatedContent(articleId, translatedContent)
    }

    /**
     * 获取未读数
     */
    fun getUnreadCountByFeedId(feedId: Long): Flow<Int> {
        return articleDao.getUnreadCountByFeedId(feedId)
    }

    suspend fun getLatestArticle(): Article? {
        return articleDao.getLatestArticle()?.toDomain()
    }

    private suspend fun ArticleEntity.toDomain(feedTitleOverride: String? = null): Article {
        val feedTitle = feedTitleOverride ?: run {
            feedDao.getFeedById(feedId)?.title ?: ""
        }
        return Article(
            id = id,
            feedId = feedId,
            title = title,
            link = link,
            author = author,
            summary = summary,
            content = content,
            publishAt = publishAt,
            isRead = isRead,
            isFav = isFav,
            translatedContent = translatedContent,
            feedTitle = feedTitle
        )
    }

    private suspend fun ArticleEntity.toDomain(): Article {
        return toDomain(null)
    }
}
