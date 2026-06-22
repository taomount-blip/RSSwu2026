package com.rssee.domain.model

data class Feed(
    val id: Long = 0,
    val title: String,
    val url: String,
    val description: String = "",
    val iconUrl: String = "",
    val category: String = "未分类",
    val lastFetch: Long = 0L,
    val unreadCount: Int = 0
)
