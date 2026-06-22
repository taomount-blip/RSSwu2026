package com.rssee.ui.article

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInBrowser
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.rssee.ui.component.ErrorBanner
import com.rssee.ui.component.ErrorSeverity
import com.rssee.ui.component.TranslationPanel
import com.rssee.util.formatPublishDate
import com.rssee.util.stripHtml

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    articleId: Long,
    onBack: () -> Unit,
    viewModel: ArticleDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showFontMenu by remember { mutableStateOf(false) }

    // Load article on first composition
    LaunchedEffect(articleId) {
        viewModel.loadArticle(articleId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("阅读", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    // Font size
                    Box {
                        IconButton(onClick = { showFontMenu = true }) {
                            Icon(Icons.Filled.FontDownload, contentDescription = "字体")
                        }
                        DropdownMenu(
                            expanded = showFontMenu,
                            onDismissRequest = { showFontMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("小") },
                                onClick = {
                                    viewModel.setFontSize(14f)
                                    showFontMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("中") },
                                onClick = {
                                    viewModel.setFontSize(16f)
                                    showFontMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("大") },
                                onClick = {
                                    viewModel.setFontSize(18f)
                                    showFontMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("超大") },
                                onClick = {
                                    viewModel.setFontSize(20f)
                                    showFontMenu = false
                                }
                            )
                        }
                    }

                    // Favorite
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Icon(
                            imageVector = if (uiState.isFavorite)
                                Icons.Filled.Bookmark
                            else
                                Icons.Outlined.BookmarkBorder,
                            contentDescription = "收藏",
                            tint = if (uiState.isFavorite)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Share
                    IconButton(onClick = {
                        uiState.article?.link?.let { url ->
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${uiState.article?.title}\n$url")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "分享文章"))
                        }
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "分享")
                    }

                    // Open in browser
                    IconButton(onClick = {
                        uiState.article?.link?.let { url ->
                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(browserIntent)
                        }
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInBrowser,
                            contentDescription = "浏览器打开"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            // Loading
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.article == null) {
            // Error
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.errorMessage ?: "文章加载失败",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            val article = uiState.article!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // Error banner
                AnimatedVisibility(visible = uiState.errorMessage != null) {
                    ErrorBanner(
                        message = uiState.errorMessage ?: "",
                        severity = ErrorSeverity.ERROR,
                        onDismiss = { viewModel.clearError() }
                    )
                }

                // Article header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // Title
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Meta
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (article.feedTitle.isNotBlank()) {
                            Text(
                                text = article.feedTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (article.author.isNotBlank()) {
                            Text(
                                text = article.author,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (article.publishAt > 0) {
                            Text(
                                text = article.publishAt.formatPublishDate(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Article content (WebView for HTML rendering)
                if (article.content.isNotBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                webViewClient = WebViewClient()
                                settings.apply {
                                    javaScriptEnabled = false
                                    loadWithOverviewMode = true
                                    useWideViewPort = true
                                    builtInZoomControls = false
                                    displayZoomControls = false
                                    setSupportZoom(false)
                                    defaultFontSize = (uiState.fontSize * 0.8f).toInt()
                                }
                                setBackgroundColor(
                                    if (isInDarkTheme(
                                            MaterialTheme.colorScheme
                                        )
                                    ) 0xFF1E1E1E.toInt() else 0xFFFFFFFF.toInt()
                                )
                                loadDataWithBaseURL(
                                    null,
                                    wrapHtmlContent(
                                        article.content,
                                        uiState.fontSize,
                                        MaterialTheme.colorScheme.onSurface.hashCode(),
                                        MaterialTheme.colorScheme.surface.hashCode()
                                    ),
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        },
                        update = { webView ->
                            webView.settings.defaultFontSize =
                                (uiState.fontSize * 0.8f).toInt()
                            webView.loadDataWithBaseURL(
                                null,
                                wrapHtmlContent(
                                    article.content,
                                    uiState.fontSize,
                                    MaterialTheme.colorScheme.onSurface.hashCode(),
                                    MaterialTheme.colorScheme.surface.hashCode()
                                ),
                                "text/html",
                                "UTF-8",
                                null
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp)
                            .padding(horizontal = 12.dp)
                    )
                } else {
                    // Plain text fallback
                    Text(
                        text = article.summary,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = uiState.fontSize.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Translation panel
                TranslationPanel(
                    translatedContent = uiState.translatedContent,
                    isTranslating = uiState.isTranslating,
                    hasTranslation = uiState.hasTranslation,
                    onTranslate = {
                        // Get API key from settings (via DataStore)
                        // For now, trigger translation with placeholder
                        // The actual API key will be retrieved from SettingsDataStore
                        viewModel.translateArticle("", "hunyuan-lite")
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

/**
 * Wrap article HTML content with styling
 */
private fun wrapHtmlContent(
    content: String,
    fontSize: Float,
    textColor: Int,
    bgColor: Int
): String {
    val colorHex = String.format("#%06X", 0xFFFFFF and textColor)
    val bgHex = String.format("#%06X", 0xFFFFFF and bgColor)

    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>
            body {
                font-family: -apple-system, BlinkMacSystemFont, sans-serif;
                font-size: ${fontSize}px;
                line-height: 1.7;
                color: $colorHex;
                background-color: $bgHex;
                padding: 0;
                margin: 0;
                word-wrap: break-word;
            }
            img {
                max-width: 100%;
                height: auto;
                border-radius: 8px;
            }
            a { color: #1976D2; }
            pre {
                background-color: ${bgHex}22;
                padding: 12px;
                border-radius: 8px;
                overflow-x: auto;
                font-size: ${fontSize * 0.85f}px;
            }
            blockquote {
                border-left: 4px solid #1976D2;
                margin: 12px 0;
                padding: 8px 16px;
                opacity: 0.85;
            }
            table {
                width: 100%;
                border-collapse: collapse;
            }
            td, th {
                border: 1px solid ${colorHex}44;
                padding: 8px;
            }
        </style>
    </head>
    <body>$content</body>
    </html>
    """.trimIndent()
}

/**
 * Helper to check if theme is dark
 */
@Composable
private fun isInDarkTheme(colorScheme: androidx.compose.material3.ColorScheme): Boolean {
    return colorScheme.background.luminance() < 0.5f
}

/**
 * Extension to get luminance from color
 */
private fun androidx.compose.ui.graphics.Color.luminance(): Float {
    return (0.299f * red + 0.587f * green + 0.114f * blue)
}
