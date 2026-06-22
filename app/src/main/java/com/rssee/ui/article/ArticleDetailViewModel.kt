package com.rssee.ui.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rssee.data.repository.ArticleRepository
import com.rssee.data.repository.TranslationConfig
import com.rssee.data.repository.TranslationRepository
import com.rssee.domain.model.Article
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ArticleDetailUiState(
    val article: Article? = null,
    val isLoading: Boolean = true,
    val isTranslating: Boolean = false,
    val translatedContent: String = "",
    val hasTranslation: Boolean = false,
    val errorMessage: String? = null,
    val isFavorite: Boolean = false,
    val fontSize: Float = 16f
)

@HiltViewModel
class ArticleDetailViewModel @Inject constructor(
    private val articleRepository: ArticleRepository,
    private val translationRepository: TranslationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArticleDetailUiState())
    val uiState: StateFlow<ArticleDetailUiState> = _uiState.asStateFlow()

    fun loadArticle(articleId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val article = articleRepository.getArticleById(articleId)
            if (article != null) {
                // Check for cached translation
                val cachedTranslation = translationRepository.getCachedTranslation(articleId)

                _uiState.value = _uiState.value.copy(
                    article = article,
                    isLoading = false,
                    isFavorite = article.isFav,
                    translatedContent = cachedTranslation ?: "",
                    hasTranslation = !cachedTranslation.isNullOrBlank()
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "文章不存在"
                )
            }
        }
    }

    fun toggleFavorite() {
        val article = _uiState.value.article ?: return
        viewModelScope.launch {
            articleRepository.toggleFavorite(article.id)
            _uiState.value = _uiState.value.copy(
                isFavorite = !_uiState.value.isFavorite
            )
        }
    }

    fun translateArticle(apiKey: String, modelName: String) {
        val article = _uiState.value.article ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isTranslating = true,
                errorMessage = null
            )

            val config = TranslationConfig(
                apiKey = apiKey,
                modelName = modelName
            )

            val result = translationRepository.translateArticle(
                articleId = article.id,
                content = article.content.ifBlank { article.summary },
                config = config
            )

            if (result.success) {
                _uiState.value = _uiState.value.copy(
                    isTranslating = false,
                    translatedContent = result.translatedText,
                    hasTranslation = true
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isTranslating = false,
                    errorMessage = result.errorMessage
                )
            }
        }
    }

    fun setFontSize(size: Float) {
        _uiState.value = _uiState.value.copy(fontSize = size)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
