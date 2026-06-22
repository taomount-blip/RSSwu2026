package com.rssee.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Url

interface RssApiService {

    @GET
    suspend fun fetchRssFeed(@Url url: String): ResponseBody
}
