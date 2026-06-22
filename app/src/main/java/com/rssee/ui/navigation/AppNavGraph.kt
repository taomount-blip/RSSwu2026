package com.rssee.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rssee.ui.article.ArticleDetailScreen
import com.rssee.ui.article.ArticleListScreen
import com.rssee.ui.feed.FeedListScreen
import com.rssee.ui.settings.SettingsScreen

object Routes {
    const val FEED_LIST = "feed_list"
    const val ARTICLE_LIST = "article_list/{feedId}/{feedTitle}"
    const val ARTICLE_DETAIL = "article_detail/{articleId}"
    const val SETTINGS = "settings"

    fun articleList(feedId: Long, feedTitle: String) =
        "article_list/$feedId/$feedTitle"

    fun articleDetail(articleId: Long) =
        "article_detail/$articleId"
}

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.FEED_LIST
    ) {
        composable(Routes.FEED_LIST) {
            FeedListScreen(
                onNavigateToArticles = { feedId, feedTitle ->
                    navController.navigate(Routes.articleList(feedId, feedTitle))
                },
                onNavigateToSettings = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        composable(
            route = Routes.ARTICLE_LIST,
            arguments = listOf(
                navArgument("feedId") { type = NavType.LongType },
                navArgument("feedTitle") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val feedId = backStackEntry.arguments?.getLong("feedId") ?: 0L
            val feedTitle = backStackEntry.arguments?.getString("feedTitle") ?: ""

            ArticleListScreen(
                feedId = feedId,
                feedTitle = feedTitle,
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { articleId ->
                    navController.navigate(Routes.articleDetail(articleId))
                }
            )
        }

        composable(
            route = Routes.ARTICLE_DETAIL,
            arguments = listOf(
                navArgument("articleId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getLong("articleId") ?: 0L

            ArticleDetailScreen(
                articleId = articleId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
