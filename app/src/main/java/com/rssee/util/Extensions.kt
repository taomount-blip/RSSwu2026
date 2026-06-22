package com.rssee.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 格式化时间戳为友好显示
 */
fun Long.formatTimestamp(): String {
    val now = System.currentTimeMillis()
    val diff = now - this

    return when {
        diff < 60_000 -> "刚刚"
        diff < 3_600_000 -> "${diff / 60_000} 分钟前"
        diff < 86_400_000 -> "${diff / 3_600_000} 小时前"
        diff < 604_800_000 -> "${diff / 86_400_000} 天前"
        else -> {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            sdf.format(Date(this))
        }
    }
}

/**
 * 格式化发布时间的完整格式
 */
fun Long.formatPublishDate(): String {
    val sdf = SimpleDateFormat("yyyy年M月d日 HH:mm", Locale.getDefault())
    return sdf.format(Date(this))
}

/**
 * 去掉 HTML 标签，保留纯文本
 */
fun String.stripHtml(): String {
    return this
        .replace(Regex("<[^>]*>"), "")
        .replace(Regex("\\s+"), " ")
        .trim()
}

/**
 * 截断文本，保留指定长度
 */
fun String.truncate(maxLength: Int): String {
    return if (length <= maxLength) this else "${take(maxLength)}…"
}

/**
 * 处理 URL，确保有 scheme
 */
fun String.normalizeUrl(): String {
    val trimmed = trim()
    return when {
        trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
        else -> "https://$trimmed"
    }
}
