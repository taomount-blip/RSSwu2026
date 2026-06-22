package com.rssee.domain.model

data class Article(
    val id: Long = 0,
    val feedId: Long,
    val title: String,
    val link: String = "",
    val author: String = "",
    val summary: String = "",
    val content: String = "",
    val publishAt: Long = 0L,
    val isRead: Boolean = false,
    val isFav: Boolean = false,
    val translatedContent: String = "",
    val feedTitle: String = ""
)
