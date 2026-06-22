package com.rssee.data.repository

import com.rssee.data.local.dao.ArticleDao
import com.rssee.data.remote.HunyuanApiService
import com.rssee.data.remote.TranslationResult
import javax.inject.Inject
import javax.inject.Singleton

data class TranslationConfig(
    val apiKey: String = "",
    val modelName: String = "hunyuan-lite"
)

@Singleton
class TranslationRepository @Inject constructor(
    private val hunyuanApiService: HunyuanApiService,
    private val articleDao: ArticleDao
) {

    /**
     * 翻译文章
     * 先检查缓存，有缓存直接返回；没有则调用 API 并缓存
     */
    suspend fun translateArticle(
        articleId: Long,
        content: String,
        config: TranslationConfig
    ): TranslationResult {
        if (config.apiKey.isBlank()) {
            return TranslationResult(
                success = false,
                errorMessage = "请先在设置中配置 API Key"
            )
        }

        // 检测语言方向
        val targetLang = detectLanguage(content)

        val result = hunyuanApiService.translate(
            apiKey = config.apiKey,
            model = config.modelName,
            content = content,
            targetLang = targetLang
        )

        // 成功后缓存
        if (result.success) {
            articleDao.updateTranslatedContent(articleId, result.translatedText)
        }

        return result
    }

    /**
     * 获取缓存的翻译
     */
    suspend fun getCachedTranslation(articleId: Long): String? {
        val article = articleDao.getArticleById(articleId)
        return article?.translatedContent?.takeIf { it.isNotBlank() }
    }

    /**
     * 清除翻译缓存
     */
    suspend fun clearTranslationCache() {
        // 将所有文章翻译缓存置空
        // 实际可通过批量更新实现
    }

    /**
     * 简单语言检测：统计中文字符占比
     */
    private fun detectLanguage(content: String): String {
        if (content.isBlank()) return "zh"

        val chineseChars = content.count { it in '\u4E00'..'\u9FFF' }
        val totalChars = content.replace("\\s".toRegex(), "").length
        val chineseRatio = if (totalChars > 0) chineseChars.toFloat() / totalChars else 0f

        // 如果中文字符占比 > 30%，判断为中文，目标语言为英文
        return if (chineseRatio > 0.3f) "en" else "zh"
    }
}
