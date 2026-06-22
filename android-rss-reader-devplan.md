# 安卓 RSS 阅读器应用 — 开发计划

## 一、项目概览

| 项目 | 说明 |
|------|------|
| **应用名称** | RSSee（暂定） |
| **目标设备** | 华为 Nova 13（HarmonyOS / Android 兼容） |
| **最低 SDK** | API 24 (Android 7.0) |
| **目标 SDK** | API 34 (Android 14) |
| **架构** | MVVM + Repository Pattern |
| **语言** | Kotlin |
| **UI 框架** | Jetpack Compose (Material 3) |
| **DI 框架** | Hilt |
| **网络** | Retrofit + OkHttp + Kotlin Coroutines |
| **RSS 解析** | Rome / SAX 解析器 |
| **AI 翻译** | 混元大模型（Hunyuan Lite）REST API |
| **本地存储** | Room 数据库 |
| **图片加载** | Coil |
| **构建方式** | GitHub Actions 云端编译（详见 `.github/workflows/build-android-apk.yml`） |

---

## 二、阶段划分（共 4 个阶段，约 4-6 周）

```
Phase 1 ── 项目脚手架 + 基础架构          → Week 1
Phase 2 ── 订阅管理与文章列表         → Week 2-3
Phase 3 ── AI 翻译 + 阅读体验          → Week 4-5
Phase 4 ── 主题换肤 + 发布准备        → Week 6
```

---

## 三、Phase 1：项目脚手架与基础架构（Week 1）

### 1.1 创建项目骨架

```bash
# 依赖清单 (build.gradle.kts)
```
| 依赖 | 用途 |
|------|------|
| `androidx.compose.material3` | Material 3 UI 组件 |
| `androidx.compose.material3:material3-dynamic-adaptive` | 自适应布局 |
| `androidx.navigation:navigation-compose` | 页面导航 |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | ViewModel |
| `androidx.room:room-runtime` + `room-ktx` | 本地数据库 |
| `com.google.dagger:hilt-android` | 依赖注入 |
| `com.squareup.retrofit2:retrofit` | HTTP 网络请求 |
| `com.squareup.okhttp3:okhttp` | OkHttp 网络层 |
| `com.squareup.okhttp3:logging-interceptor` | 网络日志 |
| `org.jetbrains.kotlinx:kotlinx-coroutines` | 协程 |
| `io.coil-kt:coil-compose` | 图片加载 |
| `com.rometools:rome-opml` | RSS/OPML 解析 |
| `com.google.code.gson:gson` | JSON 解析 |
| `androidx.swiperefreshlayout:swiperefreshlayout` | 下拉刷新 |
| `androidx.paging:paging-compose` | 分页加载 |

### 1.2 目录结构

```
app/src/main/java/com/rssee/
├── RseeApplication.kt              # Application 入口
├── MainActivity.kt                  # 主 Activity
│
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt           # Room 数据库定义
│   │   ├── dao/
│   │   │   ├── FeedDao.kt           # 订阅源 DAO
│   │   │   └── ArticleDao.kt        # 文章 DAO
│   │   └── entity/
│   │       ├── FeedEntity.kt        # 订阅源实体
│   │       └── ArticleEntity.kt     # 文章实体
│   ├── remote/
│   │   ├── RssApiService.kt         # Retrofit 接口定义
│   │   ├── RssXmlParser.kt          # RSS/Atom XML 解析器
│   │   └── HunyuanApiService.kt     # 混元大模型 API
│   └── repository/
│       ├── FeedRepository.kt        # 订阅源仓库
│       ├── ArticleRepository.kt     # 文章仓库
│       └── TranslationRepository.kt # 翻译仓库
│
├── domain/
│   ├── model/
│   │   ├── Feed.kt                  # 订阅源领域模型
│   │   ├── Article.kt               # 文章领域模型
│   │   └── TranslationResult.kt     # 翻译结果模型
│   └── usecase/
│       ├── AddFeedUseCase.kt        # 添加订阅源
│       ├── RefreshAllFeedsUseCase.kt# 一键刷新
│       └── TranslateArticleUseCase.kt # 翻译文章
│
├── ui/
│   ├── navigation/
│   │   └── AppNavGraph.kt           # 导航图
│   ├── theme/
│   │   ├── Theme.kt                 # Material 3 主题（含深色/浅色）
│   │   ├── Color.kt                 # 颜色定义
│   │   └── Type.kt                  # 字体排版
│   ├── component/
│   │   ├── FeedCard.kt              # 订阅源卡片
│   │   ├── ArticleItem.kt           # 文章列表项
│   │   ├── TranslationPanel.kt      # 翻译对照面板
│   │   └── ErrorBanner.kt           # 错误提示横幅
│   ├── feed/
│   │   ├── FeedListScreen.kt        # 订阅源列表页
│   │   ├── FeedListViewModel.kt     # 订阅源 ViewModel
│   │   └── AddFeedDialog.kt         # 添加订阅源弹窗
│   ├── article/
│   │   ├── ArticleListScreen.kt     # 文章列表页
│   │   ├── ArticleListViewModel.kt  # 文章列表 ViewModel
│   │   ├── ArticleDetailScreen.kt   # 文章阅读页
│   │   └── ArticleDetailViewModel.kt# 文章阅读 ViewModel
│   └── settings/
│       ├── SettingsScreen.kt        # 设置页面
│       └── SettingsViewModel.kt     # 设置 ViewModel
│
├── di/
│   ├── AppModule.kt                 # Hilt 全局模块
│   ├── DatabaseModule.kt            # Room 数据库模块
│   └── NetworkModule.kt             # 网络模块
│
└── util/
    ├── NetworkMonitor.kt            # 网络状态监听
    ├── ErrorHandler.kt              # 统一错误处理
    └── Extensions.kt                # Kotlin 扩展函数
```

### 1.3 交付标准

- [ ] 项目可通过 `./gradlew assembleDebug` 无错误编译
- [ ] 空壳应用可在 Android 模拟器 / 真机启动
- [ ] Hilt 依赖注入图正确初始化
- [ ] Room 数据库建表成功

---

## 四、Phase 2：订阅管理与文章列表（Week 2-3）

### 2.1 数据层实现

**Room 数据库表设计：**

```sql
-- feeds 订阅源表
CREATE TABLE feeds (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    title       TEXT NOT NULL,          -- 订阅源标题
    url         TEXT NOT NULL UNIQUE,   -- RSS/Atom URL
    description TEXT,                   -- 订阅源描述
    icon_url    TEXT,                   -- 图标 URL
    category    TEXT DEFAULT '未分类',   -- 分类标签
    last_fetch  INTEGER,               -- 最后更新时间戳
    unread_count INTEGER DEFAULT 0     -- 未读数
);

-- articles 文章表
CREATE TABLE articles (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    feed_id     INTEGER NOT NULL,
    title       TEXT NOT NULL,          -- 文章标题
    link        TEXT,                   -- 原文链接
    author      TEXT,                   -- 作者
    summary     TEXT,                   -- 摘要
    content     TEXT,                   -- 全文 HTML 内容
    publish_at  INTEGER,               -- 发布时间
    is_read     INTEGER DEFAULT 0,     -- 是否已读
    is_fav      INTEGER DEFAULT 0,     -- 是否收藏
    translated_content TEXT,            -- 翻译缓存
    FOREIGN KEY (feed_id) REFERENCES feeds(id) ON DELETE CASCADE
);

-- 索引：按订阅源查询文章
CREATE INDEX idx_articles_feed_id ON articles(feed_id);
-- 索引：按时间倒序查询
CREATE INDEX idx_articles_publish_at ON articles(publish_at DESC);
```

**RSS 网络抓取流程：**

```
用户点击"添加订阅"
    ↓
输入 URL 或 OPML 导入
    ↓
Retrofit GET 请求 → 获取 XML
    ↓
RssXmlParser 解析 (支持 RSS 2.0 / Atom 1.0)
    ├─ 提取 <channel>/<feed> 元信息 → 存入 feeds 表
    └─ 提取 <item>/<entry> 列表  → 批量插入 articles 表
    ↓
返回结果 → UI 刷新
```

> **网络异常处理**：每个网络请求包裹在 `runCatching` + `Result<T>` 中，超时设 15s，失败统一弹 ErrorBanner。

### 2.2 订阅源列表页面（FeedListScreen）

```
┌────────────────────────────────┐
│  🔍 [搜索订阅源...]   [+ 添加] │  ← TopAppBar
├────────────────────────────────┤
│  □ [全选]  [刷新]  [删除选中]  │  ← 批量操作栏（多选模式）
├────────────────────────────────┤
│  ┌─────────────────────────┐   │
│  │ 📡 开发者技术            ├─ │  ← 分组标题 + 角标未读数
│  │    阮一峰的网络日志  12条  │   │
│  │    InfoQ 中文       8条  │   │
│  │    Android Weekly  5条   │   │  ← FeedCard（点击进入文章列表）
│  └─────────────────────────┘   │
│  ┌─────────────────────────┐   │
│  │ 📡 新闻资讯              │   │
│  │    36氪            20条  │   │
│  └─────────────────────────┘   │
├────────────────────────────────┤
│  [全部已读]    [设置]          │  ← BottomBar
└────────────────────────────────┘
```

**交互逻辑：**
- 长按 FeedCard → 进入多选模式（勾选框 + 批量操作栏）
- 点击 FeedCard → 进入该订阅源的文章列表
- 右滑 FeedCard → 删除订阅源（带确认 Dialog）
- 下拉 → 一键刷新所有订阅源
- 点击「+」→ 弹出 AddFeedDialog，支持手动输入 URL 或导入 OPML 文件

### 2.3 文章列表页面（ArticleListScreen）

```
┌────────────────────────────────┐
│  ← 订阅源标题    [筛选 ▼]      │  ← 可筛选所有/未读/收藏
├────────────────────────────────┤
│  ┌─────────────────────────┐   │
│  │ ● 今日   14:30           │   │  ← ● 未读 / ○ 已读
│  │ Kotlin 2.1 正式发布...    │   │
│  │ ────────────────         │   │
│  │ 阮一峰 · 15分钟前         │   │  ← 来源+时间
│  └─────────────────────────┘   │
│  ┌─────────────────────────┐   │
│  │ ○ 昨日   22:15           │   │
│  │ Jetpack Compose 最佳实践   │   │
│  │ ────────────────         │   │
│  │ InfoQ · 3小时前           │   │
│  └─────────────────────────┘   │
├────────────────────────────────┤
│     加载更多... [上拉分页]       │
└────────────────────────────────┘
```

**交互逻辑：**
- 点击文章项 → 进入 ArticleDetailScreen 阅读
- 右滑 → 标记已读 / 未读
- 顶栏筛选器：全部 | 未读 | 收藏
- 支持 Paging 3 分页，每页 20 条

### 2.4 交付标准

- [ ] 添加订阅源（URL 输入 + OPML 导入）功能可用
- [ ] 删除订阅源（含级联删除文章）功能可用
- [ ] 一键刷新所有订阅源成功
- [ ] 文章列表按时间倒序展示
- [ ] 按订阅源筛选、按已读/未读筛选
- [ ] 网络错误时显示错误提示横幅
- [ ] 离线时显示缓存文章

---

## 五、Phase 3：AI 翻译 + 阅读体验（Week 4-5）

### 3.1 文章阅读页面（ArticleDetailScreen）

```
┌────────────────────────────────┐
│  ← 返回          [⋮ 更多 ▼]   │  ← 更多：收藏/分享/字体大小
├────────────────────────────────┤
│                                │
│  Kotlin 2.1 正式发布            │  ← 文章标题，大号加粗
│  ─────────────────────────     │
│  阮一峰 · 2026年6月22日         │  ← 作者·时间
│                                │
│  ┌─────────────────────────┐   │
│  │                        │   │
│  │   文章正文 HTML 渲染     │   │
│  │   (WebView / Compose)   │   │
│  │                        │   │
│  └─────────────────────────┘   │
│                                │
│  ┌─────────────────────────┐   │
│  │ 🌐 翻译全文 [点击翻译]    │   │  ← 手动触发翻译按钮
│  └─────────────────────────┘   │
│                                │
│  ▼ 翻译后内容（已展开）          │
│  ┌─────────────────────────┐   │
│  │ 原文段落1                 │   │
│  │ 译文段落1                 │   │  ← 段落对照展示
│  │ ─────────────────        │   │
│  │ 原文段落2                 │   │
│  │ 译文段落2                 │   │
│  └─────────────────────────┘   │
│                                │
└────────────────────────────────┘
```

### 3.2 混元大模型翻译集成

**API 对接详情：**

| 项目 | 值 |
|------|-----|
| API 端点 | `https://api.hunyuan.cloud.tencent.com/v1/chat/completions` |
| 模型名 | `hunyuan-lite` |
| 认证方式 | Bearer Token（API Key） |
| 请求方法 | POST |
| 超时时间 | 30s |

**翻译 Prompt 设计：**

```json
// 翻译请求
POST /v1/chat/completions
Authorization: Bearer {API_KEY}
Content-Type: application/json

{
  "model": "hunyuan-lite",
  "messages": [
    {
      "role": "system",
      "content": "你是一个专业的中英互译助手。将用户提供的文章内容逐段翻译。\n输出格式要求：\n保持原文段落结构，每段先输出原文，再输出译文，中间用分隔线隔开。\n不要添加任何额外评论或解释。"
    },
    {
      "role": "user",
      "content": "请将以下文章翻译为中文：\n\n{article_content}"
    }
  ],
  "temperature": 0.3
}
```

**翻译缓存策略：**
- 翻译结果存入 `articles.translated_content` 字段
- 首次翻译后缓存，后续直接展示缓存
- 设置页面提供「清除翻译缓存」按钮

**错误处理：**
- API Key 未配置 → 提示「请在设置中配置 API Key」
- 网络超时 → 提示「翻译服务超时，请检查网络后重试」
- 配额不足 → 提示「API 额度已达上限」
- 内容过长 → 分段落分批翻译（每批 ≤ 3000 字符）

### 3.3 翻译对照面板组件

组件 `TranslationPanel.kt` 设计要点：

```
┌────────────────────────────────┐
│ 🌐 翻译                       │  ← 标题栏
│ [中文↔英文] —— 当前翻译方向      │
├────────────────────────────────┤
│                                │
│ 原文: Kotlin 2.1 introduces... │
│ ───────────────────────        │
│ 译文: Kotlin 2.1 引入了...     │
│                                │
│ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ │
│                                │
│ 原文: The new compiler...      │
│ ───────────────────────        │
│ 译文: 新的编译器...             │
│                                │
├────────────────────────────────┤
│ [展开/收起]                    │  ← 可折叠面板
└────────────────────────────────┘
```

- 默认折叠状态，仅显示缩略摘要
- 支持中译英 / 英译中自动检测（根据原文语言占比判断）
- 翻译中显示加载骨架屏动画
- 可全局折叠/展开所有翻译段落

### 3.4 交付标准

- [ ] 阅读页面正常渲染文章 HTML 内容
- [ ] 点击翻译按钮可手动触发翻译
- [ ] 翻译结果以段落对照方式展示（原文在上，译文在下）
- [ ] 翻译缓存生效，二次打开不重复请求
- [ ] 未配置 API Key 有明确提示
- [ ] 网络异常有友好提示

---

## 六、Phase 4：主题换肤 + 发布准备（Week 6）

### 6.1 深色/浅色主题切换

**Material 3 主题架构：**

```kotlin
// 颜色定义
// Light Theme
val LightColors = lightColorScheme(
    primary = Color(0xFF1976D2),         // Material Blue
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBBDEFB),
    surface = Color(0xFFFEFEFE),
    background = Color(0xFFF5F5F5),
    error = Color(0xFFD32F2F),
)

// Dark Theme
val DarkColors = darkColorScheme(
    primary = Color(0xFF90CAF9),         // 浅蓝
    onPrimary = Color(0xFF0D47A1),
    primaryContainer = Color(0xFF1565C0),
    surface = Color(0xFF1E1E1E),
    background = Color(0xFF121212),
    error = Color(0xFFCF6679),
)
```

**主题切换实现方案：**

```
方案：DataStore 持久化主题偏好
┌─────────────────────────────┐
│ UserPreferences DataStore   │
│   isDarkMode: Boolean       │  ← 用户选择的主题
│   fontSize: Float           │  ← 字体大小
│   apiKey: String            │  ← 混元 API Key
│   modelName: String         │  ← 模型名称
└─────────────────────────────┘
          ↓
  ThemeViewModel 读取 DataStore
          ↓
  RseeTheme composable 动态切换
```

### 6.2 设置页面（SettingsScreen）

```
┌────────────────────────────────┐
│  ← 设置                        │
├────────────────────────────────┤
│                                │
│  📡 订阅管理                    │
│  ┌─────────────────────────┐   │
│  │ 导入 OPML 文件           │   │
│  │ 导出 OPML 备份           │   │
│  │ 清除所有数据              │   │  ← 红色警示
│  └─────────────────────────┘   │
│                                │
│  🤖 AI 翻译设置                │
│  ┌─────────────────────────┐   │
│  │ 模型名称: [hunyuan-lite] │   │  ← 可编辑输入框
│  │ API Key: [••••••••]     │   │  ← 密码掩码输入
│  │ [清除翻译缓存] 50条缓存   │   │
│  └─────────────────────────┘   │
│                                │
│  🎨 外观设置                    │
│  ┌─────────────────────────┐   │
│  │ 主题: [浅色 ▼]           │   │  ← 浅色/深色/跟随系统
│  │ 字体大小: [────────●──]  │   │  ← 滑块
│  └─────────────────────────┘   │
│                                │
│  📖 关于                        │
│  ┌─────────────────────────┐   │
│  │ 版本 1.0.0               │   │
│  │ 数据缓存: 256MB          │   │
│  └─────────────────────────┘   │
│                                │
└────────────────────────────────┘
```

### 6.3 华为 Nova 13 响应式适配要点

| 适配项 | 方案 |
|--------|------|
| 屏幕尺寸 6.7 英寸 | 使用 `WindowSizeClass` 适配不同宽度 |
| 1080 x 2412 分辨率 | 所有图片使用 `Coil` 的 `Size` 参数按比例缩放 |
| 系统导航方式 | 支持手势导航 + 三键导航两种模式 |
| 刘海屏适配 | `WindowInsets` 处理状态栏/导航栏边距 |
| Android 14 以上 | 使用 `predictiveBackGesture` 手势返回 |
| HarmonyOS Next 兼容 | Kotlin Multiplatform 留接口，但不做 Native 适配 |

### 6.4 GitHub Actions 云编译与发布

前面已配置好 `.github/workflows/build-android-apk.yml`，补充针对 Release 构建的签名配置：

```yaml
# 在 settings.gradle.kts 中引用签名配置
# android { signingConfigs { release { ... } } }
# 签名信息通过 GitHub Secrets 注入
- name: Sign Release APK
  if: github.event.inputs.build_type == 'release'
  run: |
    echo "${{ secrets.KEYSTORE_BASE64 }}" | base64 --decode > keystore.jks
    ./gradlew assembleRelease \
      -Pandroid.injected.signing.store.file=keystore.jks \
      -Pandroid.injected.signing.store.password=${{ secrets.KEYSTORE_PASSWORD }} \
      -Pandroid.injected.signing.key.alias=${{ secrets.KEYSTORE_ALIAS }} \
      -Pandroid.injected.signing.key.password=${{ secrets.SIGNING_KEY_PASSWORD }}
```

### 6.5 交付标准

- [ ] 深色/浅色主题切换生效，切换后即时响应
- [ ] API Key 和模型名称可保存并持久化
- [ ] 在华为 Nova 13（6.7 英寸 1080P）上全功能正常
- [ ] GitHub Actions 可成功编译出 Release APK
- [ ] 应用经过基本稳定性测试，无明显崩溃

---

## 七、网络异常处理专项

### 7.1 错误类型与处理策略

| 场景 | 用户提示 | 处理逻辑 |
|------|----------|---------|
| 无网络 | "当前无网络连接，请检查网络设置" | 展示本地缓存，隐藏刷新按钮 |
| 网络超时（15s） | "请求超时，请稍后重试" | 自动重试 1 次，仍失败则报错 |
| DNS 解析失败 | "无法解析订阅地址，请检查 URL 是否正确" | 不重试，直接报错 |
| RSS 格式不支持 | "暂不支持此订阅格式，请确认是 RSS/Atom 源" | 详细提示支持的格式 |
| 服务器 4xx/5xx | "服务器返回异常（状态码：xxx）" | 分类处理，401 提示认证失败 |
| API Key 无效 | "API Key 无效，请在设置中重新配置" | 翻译请求时前置校验 |
| 翻译配额超限 | "翻译服务配额不足，请稍后再试" | 拦截后续翻译请求 |

### 7.2 网络监听架构

```kotlin
// NetworkMonitor.kt
class NetworkMonitor @Inject constructor(
    private val connectivityManager: ConnectivityManager
) {
    // 使用 Flow 实时监听网络状态
    val isOnline: StateFlow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(true) }
            override fun onLost(network: Network) { trySend(false) }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(request, callback)
        // 初始状态
        trySend(checkInitialConnectivity())
        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }.stateIn(CoroutineScope(Dispatchers.Default), SharingStarted.Eagerly, false)
}
```

### 7.3 UI 层错误提示

```kotlin
// ErrorBanner.kt — 可在任意页面复用的错误提示组件
@Composable
fun ErrorBanner(
    message: String,
    severity: ErrorSeverity = ErrorSeverity.WARNING,
    onDismiss: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null
)
```

- `ERROR` 级别 — 红色背景，操作必须修复才能继续
- `WARNING` 级别 — 黄色背景，可选重试
- `INFO` 级别 — 蓝色背景，仅提示

---

## 八、关键里程碑时间线

```
M1 ── 第 1 周末 ── 空壳应用成功编译并在真机启动
M2 ── 第 3 周末 ── 订阅与文章核心功能完整可用
M3 ── 第 5 周末 ── AI 翻译功能上线，阅读体验打磨完成
M4 ── 第 6 周末 ── 主题切换 + 全功能验收，输出 Release APK
```

---

## 九、你需要准备的工作

你需要提供以下内容，我来生成对应源码：

1. **项目源码骨架** — 由我生成完整的 Kotlin + Compose 源代码
2. **混元大模型 API Key** — 自行在腾讯云申请，填写到设置页面
3. **GitHub 仓库** — 创建新仓库存放代码，GitHub Actions 自动编译
4. **测试用 RSS 源** — 例如：阮一峰 `https://www.ruanyifeng.com/blog/atom.xml`、InfoQ `https://www.infoq.cn/feed`

---

## 十、下一步

如果你确认这个开发计划没有问题，我将开始 **Phase 1** 的源码生成工作：

1. 生成完整的项目目录结构
2. 生成 `build.gradle.kts` 依赖配置
3. 生成 `AndroidManifest.xml`
4. 生成完整 Kotlin 源代码（数据层、网络层、UI 层）

**请确认是否按此计划开始，或者需要调整任何部分？**
