# PokeQuiz

PokeQuiz 是一个 Kotlin + Jetpack Compose 的 Android 应用，通过 PokeAPI 的 GraphQL 接口搜索宝可梦种类，并在详情页展示宝可梦的特性信息。

## 功能

- **首屏欢迎页** — 首次启动时展示欢迎界面，仅显示一次，状态通过 DataStore 持久化
- **搜索与分页** — 支持模糊搜索，输入防抖（450ms），配合 Paging 3 实现分页加载
- **宝可梦种类卡片** — 展示捕捉率、宝可梦名称，卡片背景颜色根据 API 返回的颜色动态渲染
- **详情页** — 展示选中宝可梦的特性列表，返回时保持首页状态
- **边到边布局** — 适配系统状态栏，避免内容被遮挡，键盘弹出时体验流畅

## 架构

### 分层结构

```
┌─────────────────────────────────────┐
│  UI Layer（Compose 页面）            │
│  HomeScreen / DetailScreen          │
│  SplashScreen                       │
├─────────────────────────────────────┤
│  ViewModel Layer                    │
│  HomeViewModel / DetailViewModel    │
│  RootViewModel                      │
├─────────────────────────────────────┤
│  Repository Layer                   │
│  PokemonRepository (interface)      │
│  PokemonRepositoryImpl              │
├─────────────────────────────────────┤
│  Data Layer                         │
│  PokemonGraphQlClient / AppPrefs    │
│  PokemonModels / PagingSource       │
└─────────────────────────────────────┘
```

### 设计模式：MVVM + 单向数据流

每个页面维护一个不可变的 UI 状态类，通过 `StateFlow` 向下传递：

| ViewModel | 状态类 | 关键字段 |
|-----------|--------|---------|
| `HomeViewModel` | `HomeSearchState` | `input`, `scrollIndex`, `scrollOffset` |
| `DetailViewModel` | `DetailUiState` | `isLoading`, `pokemon`, `errorMessage` |
| `RootViewModel` | `RootUiState` | `isLoading`, `shouldShowWelcome` |

用户操作通过 ViewModel 的公开方法传递，ViewModel 更新 `StateFlow`，Compose 自动重组：

```
用户操作 → ViewModel 函数 → _state.copy(...) → StateFlow 更新 → UI 重组
```

### 依赖注入

采用手动 DI 容器 `AppContainer`，在 `PokeQuizApplication` 中初始化，通过参数传递给各个 Route 可组合函数。无第三方 DI 框架。

## 技术栈

| 层面 | 技术 |
|------|------|
| 语言 | Kotlin 2.0 |
| UI | Jetpack Compose + Material 3 |
| 导航 | Navigation Compose |
| 分页 | Paging 3（自定义 PagingSource） |
| 网络 | OkHttp + 手动 GraphQL POST（org.json 解析） |
| 持久化 | DataStore Preferences |
| 构建 | Gradle 8.11.1 + AGP 8.6.1 |

### 网络层说明

- GraphQL 查询以字符串常量定义在 `PokemonQueries.kt` 中
- `PokemonGraphQlClient` 封装 OkHttp POST 请求，用 `org.json` 解析响应
- 搜索使用 GraphQL 的 `_ilike` 模糊匹配
- 未知颜色回退为中性背景色

## 项目结构

```
app/src/main/java/com/xiutai/pokequiz/
├── core/
│   ├── common/AppConstants.kt        — 全局常量
│   ├── navigation/AppDestination.kt  — 路由定义
│   └── ui/
│       ├── PokemonColorMapper.kt     — API 颜色名 → Compose Color
│       ├── components/LoadingPokemon.kt — 加载动画组件
│       └── theme/                    — Material3 主题色 / 字体
├── data/
│   ├── local/AppPreferences.kt       — DataStore 首屏判断
│   ├── model/PokemonModels.kt       — 领域模型
│   ├── network/
│   │   ├── PokemonGraphQlClient.kt  — OkHttp GraphQL 客户端
│   │   └── PokemonQueries.kt        — GraphQL 查询语句
│   ├── paging/PokemonSpeciesPagingSource.kt — 分页数据源
│   └── repository/                   — 仓库接口与实现
├── feature/
│   ├── home/                         — 首页（搜索 + 卡片列表）
│   ├── detail/                       — 详情页（特性列表）
│   ├── root/RootViewModel.kt        — 根路由决策（欢迎页/首页）
│   └── splash/SplashScreen.kt       — 欢迎页 / 初始加载页
├── MainActivity.kt                   — 入口 Activity
└── PokeQuizApplication.kt            — Application + DI 容器
```

## 构建

本地环境需要 Android SDK platform 36。在其它机器上首次构建前请确认：

```bash
export ANDROID_SDK_ROOT="$HOME/Android/Sdk"
./gradlew assembleDebug
```

### 环境要求

- JDK 17+
- Android SDK 36+
- Gradle 8.11.1（由 wrapper 自动管理）

## 接口

- GraphQL 端点：`https://beta.pokeapi.co/graphql/v1beta`
- 宝可梦种类搜索：`pokemon_v2_pokemonspecies` 表，`_ilike` 模糊匹配
- 宝可梦详情：`pokemon_v2_pokemon` 表，`_eq` 精确匹配
