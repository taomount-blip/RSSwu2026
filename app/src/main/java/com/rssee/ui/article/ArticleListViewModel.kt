package com.rssee.ui.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rssee.data.repository.ArticleRepository
import com.rssee.data.repository.FeedRepository
import com.rssee.domain.model.Article
import com.rssee.util.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ArticleFilter {
    ALL, UNREAD, FAVORITES
}

data class ArticleListUiState(
    val articles: List<Article> = emptyList(),
    val feedTitle: String = "",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val currentFilter: ArticleFilter = ArticleFilter.ALL,
    val errorMessage: String? = null
)

sealed class ArticleListEvent {
    data class NavigateToDetail(val articleId: Long) : ArticleListEvent()
    data class ShowSnackbar(val message: String) : ArticleListEvent()
}

@HiltViewModel
class ArticleListViewModel @Inject constructor(
    private val articleRepository: ArticleRepository,
    private val feedRepository: FeedRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArticleListUiState())
    val uiState: StateFlow<ArticleListUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ArticleListEvent>()
    val events: SharedFlow<ArticleListEvent> = _events.asSharedFlow()

    private var feedId: Long = 0L
    private var allFeedIds: List<Long> = emptyList()

    val isOnline = networkMonitor.isOnline

    fun initialize(feedId: Long, feedTitle: String) {
        this.feedId = feedId
        _uiState.value = _uiState.value.copy(feedTitle = feedTitle)
        loadArticles()
    }

    private fun loadArticles() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Load feed title
            if (feedId > 0) {
                val feed = feedRepository.getFeedById(feedId)
                _uiState.value = _uiState.value.copy(
                    feedTitle = feed?.title ?: _uiState.value.feedTitle
                )
            }

            // Observe articles based on current filter
            val articleFlow = when (_uiState.value.currentFilter) {
                ArticleFilter.ALL -> articleRepository.getArticlesByFeedId(feedId)
                ArticleFilter.UNREAD -> articleRepository.getUnreadArticlesByFeedId(feedId)
                ArticleFilter.FAVORITES -> articleRepository.getFavoriteArticlesByFeedId(feedId)
            }

            articleFlow.collect { articles ->
                _uiState.value = _uiState.value.copy(
                    articles = articles,
                    isLoading = false
                )
            }
        }
    }

    fun setFilter(filter: ArticleFilter) {
        if (_uiState.value.currentFilter != filter) {
            _uiState.value = _uiState.value.copy(currentFilter = filter)
            loadArticles()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)

            val result = feedRepository.refreshFeed(feedId)
            _uiState.value = _uiState.value.copy(isRefreshing = false)

            if (result is com.rssee.data.repository.FeedResult.Error) {
                _uiState.value = _uiState.value.copy(errorMessage = result.message)
            }
        }
    }

    fun onArticleClicked(articleId: Long) {
        viewModelScope.launch {
            articleRepository.markAsRead(articleId)
            _events.emit(ArticleListEvent.NavigateToDetail(articleId))
        }
    }

    fun toggleFavorite(articleId: Long) {
        viewModelScope.launch {
            articleRepository.toggleFavorite(articleId)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
