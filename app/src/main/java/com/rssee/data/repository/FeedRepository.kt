package com.rssee.data.repository

import com.rssee.data.local.dao.ArticleDao
import com.rssee.data.local.dao.FeedDao
import com.rssee.data.local.entity.FeedEntity
import com.rssee.data.remote.RssApiService
import com.rssee.data.remote.RssXmlParser
import com.rssee.domain.model.Feed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

sealed class FeedResult {
    data class Success(val feed: Feed) : FeedResult()
    data class Error(val message: String) : FeedResult()
}

sealed class RefreshResult {
    data object Success : RefreshResult()
    data class Partial(val message: String) : RefreshResult()
    data class Error(val message: String) : RefreshResult()
}

@Singleton
class FeedRepository @Inject constructor(
    private val feedDao: FeedDao,
    private val articleDao: ArticleDao,
    private val rssApiService: RssApiService,
    private val rssXmlParser: RssXmlParser
) {

    fun getAllFeeds(): Flow<List<Feed>> {
        return feedDao.getAllFeeds().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getFeedCount(): Flow<Int> = feedDao.getFeedCount()

    suspend fun getFeedById(feedId: Long): Feed? {
        return feedDao.getFeedById(feedId)?.toDomain()
    }

    /**
     * 添加并抓取新的 RSS 订阅源
     */
    suspend fun addFeed(url: String): FeedResult = withContext(Dispatchers.IO) {
        try {
            // 检查是否已存在
            if (feedDao.getFeedCountByUrl(url) > 0) {
                return@withContext FeedResult.Error("该订阅源已存在")
            }

            // 抓取并解析 RSS
            val response = rssApiService.fetchRssFeed(url)
            val xmlContent = response.string()
            val parseResult = rssXmlParser.parse(xmlContent, url)

            // 先插入订阅源获取 ID
            val feedId = feedDao.insertFeed(parseResult.feed)

            // 为文章设置正确的 feedId 并插入
            val articlesWithFeedId = parseResult.articles.map { it.copy(feedId = feedId) }
            articleDao.insertArticles(articlesWithFeedId)

            // 更新未读数
            feedDao.updateUnreadCount(feedId)

            val savedFeed = feedDao.getFeedById(feedId)
            FeedResult.Success(
                savedFeed?.toDomain()
                    ?: return@withContext FeedResult.Error("保存失败")
            )
        } catch (e: SocketTimeoutException) {
            FeedResult.Error("请求超时，请检查链接是否正确")
        } catch (e: UnknownHostException) {
            FeedResult.Error("无法解析域名，请检查网络连接")
        } catch (e: ConnectException) {
            FeedResult.Error("无法连接到服务器，请检查网络")
        } catch (e: Exception) {
            val msg = e.message ?: ""
            when {
                msg.contains("com.rometools") || msg.contains("FeedException") ->
                    FeedResult.Error("RSS 格式解析失败，请确认链接是有效的 RSS/Atom 订阅源")
                else -> FeedResult.Error("添加失败：${e.localizedMessage ?: "未知错误"}")
            }
        }
    }

    /**
     * 刷新单个订阅源
     */
    suspend fun refreshFeed(feedId: Long): FeedResult = withContext(Dispatchers.IO) {
        try {
            val feedEntity = feedDao.getFeedById(feedId)
                ?: return@withContext FeedResult.Error("订阅源不存在")

            val response = rssApiService.fetchRssFeed(feedEntity.url)
            val xmlContent = response.string()
            val parseResult = rssXmlParser.parse(xmlContent, feedEntity.url, feedId)

            // 保存更新后的订阅源信息
            feedDao.updateFeed(parseResult.feed)

            // 只插入不重复的新文章（按 link 去重）
            val existingLinks = articleDao.getAllLinksByFeedId(feedId).toSet()
            val newArticles = parseResult.articles.filter { it.link !in existingLinks }
            if (newArticles.isNotEmpty()) {
                articleDao.insertArticles(newArticles)
            }

            // 更新未读数和最后抓取时间
            feedDao.updateUnreadCount(feedId)
            feedDao.updateLastFetch(feedId, System.currentTimeMillis())

            val updatedFeed = feedDao.getFeedById(feedId)
            FeedResult.Success(
                updatedFeed?.toDomain()
                    ?: return@withContext FeedResult.Error("刷新后获取数据失败")
            )
        } catch (e: Exception) {
            FeedResult.Error("刷新失败：${e.localizedMessage ?: "未知错误"}")
        }
    }

    /**
     * 刷新所有订阅源
     */
    suspend fun refreshAllFeeds(): RefreshResult = withContext(Dispatchers.IO) {
        val feeds = feedDao.getFeedsOnce()
        if (feeds.isEmpty()) return@withContext RefreshResult.Success

        var successCount = 0
        var failCount = 0
        var lastError = ""

        for (feed in feeds) {
            val result = refreshFeed(feed.id)
            when (result) {
                is FeedResult.Success -> successCount++
                is FeedResult.Error -> {
                    failCount++
                    lastError = result.message
                }
            }
        }

        when {
            failCount == 0 -> RefreshResult.Success
            successCount > 0 -> RefreshResult.Partial(
                "已刷新 $successCount 个，$failCount 个失败：$lastError"
            )
            else -> RefreshResult.Error("全部刷新失败：$lastError")
        }
    }

    /**
     * 删除订阅源及其文章
     */
    suspend fun deleteFeed(feedId: Long) {
        feedDao.deleteFeedById(feedId)
        // 文章通过外键 CASCADE 自动删除
    }

    /**
     * 批量删除订阅源
     */
    suspend fun deleteFeeds(feedIds: List<Long>) {
        feedIds.forEach { feedDao.deleteFeedById(it) }
    }

    /**
     * 标记订阅源下所有文章为已读
     */
    suspend fun markAllAsRead(feedId: Long) {
        articleDao.markAllAsReadByFeedId(feedId)
        feedDao.updateUnreadCount(feedId)
    }

    private fun FeedEntity.toDomain(): Feed {
        return Feed(
            id = id,
            title = title,
            url = url,
            description = description,
            iconUrl = iconUrl,
            category = category,
            lastFetch = lastFetch,
            unreadCount = unreadCount
        )
    }
}
