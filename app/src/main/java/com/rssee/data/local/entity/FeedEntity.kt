package com.rssee.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "feeds",
    indices = [Index(value = ["url"], unique = true)]
)
data class FeedEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "url")
    val url: String,

    @ColumnInfo(name = "description")
    val description: String = "",

    @ColumnInfo(name = "icon_url")
    val iconUrl: String = "",

    @ColumnInfo(name = "category")
    val category: String = "未分类",

    @ColumnInfo(name = "last_fetch")
    val lastFetch: Long = 0L,

    @ColumnInfo(name = "unread_count")
    val unreadCount: Int = 0
)
