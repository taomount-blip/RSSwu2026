package com.rssee.data.remote

import com.rometools.rome.feed.synd.SyndFeed
import com.rometools.rome.io.SyndFeedInput
import com.rometools.rome.io.XmlReader
import com.rssee.data.local.entity.ArticleEntity
import com.rssee.data.local.entity.FeedEntity
import java.io.StringReader
import javax.inject.Inject
import javax.inject.Singleton

data class ParseResult(
    val feed: FeedEntity,
    val articles: List<ArticleEntity>
)

@Singleton
class RssXmlParser @Inject constructor() {

    /**
     * 解析 RSS XML 字符串，返回订阅源信息和文章列表
     */
    fun parse(xmlContent: String, feedUrl: String, feedId: Long = 0): ParseResult {
        val input = SyndFeedInput()
        val reader = StringReader(xmlContent)
        val syndFeed: SyndFeed = input.build(XmlReader(reader))

        val now = System.currentTimeMillis()

        val feed = FeedEntity(
            id = feedId,
            title = syndFeed.title ?: feedUrl,
            url = feedUrl,
            description = syndFeed.description ?: "",
            iconUrl = extractFaviconUrl(feedUrl, syndFeed),
            category = "未分类",
            lastFetch = now,
            unreadCount = 0
        )

        val articles = syndFeed.entries.map { entry ->
            val content = entry.contents.firstOrNull()?.value
                ?: entry.description?.value
                ?: ""

            val cleanedContent = cleanHtmlContent(content)

            ArticleEntity(
                feedId = feedId,
                title = entry.title ?: "无标题",
                link = entry.link ?: "",
                author = entry.author ?: "",
                summary = stripHtmlTags(
                    entry.description?.value?.take(200) ?: ""
                ),
                content = cleanedContent,
                publishAt = entry.publishedDate?.time ?: now,
                isRead = false,
                isFav = false,
                translatedContent = ""
            )
        }

        return ParseResult(feed, articles)
    }

    private fun extractFaviconUrl(feedUrl: String, feed: SyndFeed): String {
        // Try to get icon from feed's image element first
        val imageUrl = feed.image?.url
        if (!imageUrl.isNullOrBlank()) return imageUrl

        // Fallback: use Google's favicon service
        try {
            val baseUrl = java.net.URI(feedUrl).let { uri ->
                "${uri.scheme}://${uri.host}"
            }
            return "https://www.google.com/s2/favicons?domain=$baseUrl&sz=64"
        } catch (_: Exception) {
            return ""
        }
    }

    private fun cleanHtmlContent(html: String): String {
        if (html.isBlank()) return ""

        // Remove excessive whitespace
        return html
            .replace(Regex("<script[^>]*>.*?</script>", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("<style[^>]*>.*?</style>", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
            .trim()
    }

    private fun stripHtmlTags(html: String): String {
        return html
            .replace(Regex("<[^>]*>"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
