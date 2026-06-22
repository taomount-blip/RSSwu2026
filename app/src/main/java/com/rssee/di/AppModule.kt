package com.rssee.di

import android.content.Context
import com.rssee.data.local.AppDatabase
import com.rssee.data.local.dao.ArticleDao
import com.rssee.data.local.dao.FeedDao
import com.rssee.data.remote.HunyuanApiService
import com.rssee.data.remote.RssApiService
import com.rssee.data.remote.RssXmlParser
import com.rssee.data.repository.ArticleRepository
import com.rssee.data.repository.FeedRepository
import com.rssee.data.repository.TranslationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return androidx.room.Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "rssee_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideFeedDao(database: AppDatabase): FeedDao = database.feedDao()

    @Provides
    fun provideArticleDao(database: AppDatabase): ArticleDao = database.articleDao()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("User-Agent", "RSSee/1.0 (Android RSS Reader)")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://example.com/") // 动态 URL 会覆盖
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideRssApiService(retrofit: Retrofit): RssApiService {
        return retrofit.create(RssApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideRssXmlParser(): RssXmlParser = RssXmlParser()

    @Provides
    @Singleton
    fun provideHunyuanApiService(): HunyuanApiService = HunyuanApiService()

    @Provides
    @Singleton
    fun provideFeedRepository(
        feedDao: FeedDao,
        articleDao: ArticleDao,
        rssApiService: RssApiService,
        rssXmlParser: RssXmlParser
    ): FeedRepository {
        return FeedRepository(feedDao, articleDao, rssApiService, rssXmlParser)
    }

    @Provides
    @Singleton
    fun provideArticleRepository(
        articleDao: ArticleDao,
        feedDao: FeedDao
    ): ArticleRepository {
        return ArticleRepository(articleDao, feedDao)
    }

    @Provides
    @Singleton
    fun provideTranslationRepository(
        hunyuanApiService: HunyuanApiService,
        articleDao: ArticleDao
    ): TranslationRepository {
        return TranslationRepository(hunyuanApiService, articleDao)
    }
}
