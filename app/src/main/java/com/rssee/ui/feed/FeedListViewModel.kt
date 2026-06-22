package com.rssee.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rssee.data.repository.FeedRepository
import com.rssee.data.repository.FeedResult
import com.rssee.data.repository.RefreshResult
import com.rssee.domain.model.Feed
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

data class FeedListUiState(
    val feeds: List<Feed> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSelectionMode: Boolean = false,
    val selectedFeedIds: Set<Long> = emptySet(),
    val errorMessage: String? = null
)

sealed class FeedListEvent {
    data class ShowSnackbar(val message: String) : FeedListEvent()
    data class NavigateToArticles(val feedId: Long, val feedTitle: String) : FeedListEvent()
}

@HiltViewModel
class FeedListViewModel @Inject constructor(
    private val feedRepository: FeedRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedListUiState())
    val uiState: StateFlow<FeedListUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<FeedListEvent>()
    val events: SharedFlow<FeedListEvent> = _events.asSharedFlow()

    val isOnline = networkMonitor.isOnline

    init {
        loadFeeds()
    }

    private fun loadFeeds() {
        viewModelScope.launch {
            feedRepository.getAllFeeds().collect { feeds ->
                _uiState.value = _uiState.value.copy(
                    feeds = feeds,
                    isLoading = false
                )
            }
        }
    }

    fun addFeed(url: String) {
        if (url.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            when (val result = feedRepository.addFeed(url)) {
                is FeedResult.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    _events.emit(FeedListEvent.ShowSnackbar("添加成功：${result.feed.title}"))
                }
                is FeedResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true, errorMessage = null)

            when (val result = feedRepository.refreshAllFeeds()) {
                is RefreshResult.Success -> {
                    _events.emit(FeedListEvent.ShowSnackbar("刷新完成"))
                }
                is RefreshResult.Partial -> {
                    _events.emit(FeedListEvent.ShowSnackbar(result.message))
                }
                is RefreshResult.Error -> {
                    _uiState.value = _uiState.value.copy(errorMessage = result.message)
                }
            }

            _uiState.value = _uiState.value.copy(isRefreshing = false)
        }
    }

    fun deleteFeed(feedId: Long) {
        viewModelScope.launch {
            feedRepository.deleteFeed(feedId)
            _events.emit(FeedListEvent.ShowSnackbar("订阅源已删除"))
        }
    }

    fun deleteSelectedFeeds() {
        viewModelScope.launch {
            val ids = _uiState.value.selectedFeedIds.toList()
            feedRepository.deleteFeeds(ids)
            _uiState.value = _uiState.value.copy(
                isSelectionMode = false,
                selectedFeedIds = emptySet()
            )
            _events.emit(FeedListEvent.ShowSnackbar("已删除 ${ids.size} 个订阅源"))
        }
    }

    fun markAllAsRead(feedId: Long) {
        viewModelScope.launch {
            feedRepository.markAllAsRead(feedId)
            _events.emit(FeedListEvent.ShowSnackbar("已全部标记为已读"))
        }
    }

    fun toggleSelectionMode() {
        val current = _uiState.value
        _uiState.value = current.copy(
            isSelectionMode = !current.isSelectionMode,
            selectedFeedIds = emptySet()
        )
    }

    fun toggleFeedSelection(feedId: Long) {
        val current = _uiState.value
        val newSelection = current.selectedFeedIds.toMutableSet()
        if (newSelection.contains(feedId)) {
            newSelection.remove(feedId)
        } else {
            newSelection.add(feedId)
        }
        _uiState.value = current.copy(selectedFeedIds = newSelection)
    }

    fun selectAllFeeds() {
        val current = _uiState.value
        val allIds = current.feeds.map { it.id }.toSet()
        _uiState.value = current.copy(selectedFeedIds = allIds)
    }

    fun onFeedClicked(feedId: Long, feedTitle: String) {
        viewModelScope.launch {
            if (_uiState.value.isSelectionMode) {
                toggleFeedSelection(feedId)
            } else {
                _events.emit(FeedListEvent.NavigateToArticles(feedId, feedTitle))
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
