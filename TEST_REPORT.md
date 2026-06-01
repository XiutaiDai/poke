# Poke Quiz 测试报告

## 1. 报告概览

- 项目：poke_quiz
- 报告日期：2026-05-29
- 测试类型：
  - JVM 单元测试（testDebugUnitTest）
  - Android 仪器测试（connectedDebugAndroidTest）
- 结论：全部通过

## 2. 执行命令

- ./gradlew --no-daemon :app:testDebugUnitTest --console=plain
- ./gradlew --no-daemon :app:connectedDebugAndroidTest --console=plain

## 3. 结果汇总

### 3.1 JVM 单元测试

- 总数：21
- 失败：0
- 忽略：0
- 用时：0.912s
- 通过率：100%
- 报告入口：[app/build/reports/tests/testDebugUnitTest/index.html](app/build/reports/tests/testDebugUnitTest/index.html)

### 3.2 Android 仪器测试

- 总数：6
- 失败：0
- 跳过：0
- 用时：7.944s
- 通过率：100%
- 报告入口：[app/build/reports/androidTests/connected/debug/index.html](app/build/reports/androidTests/connected/debug/index.html)

## 4. 覆盖范围

### 4.1 JVM 单元测试覆盖模块

- 网络层
  - [app/src/test/java/com/xiutai/pokequiz/data/network/PokemonQueriesTest.kt](app/src/test/java/com/xiutai/pokequiz/data/network/PokemonQueriesTest.kt)
  - [app/src/test/java/com/xiutai/pokequiz/data/network/PokemonGraphQlClientTest.kt](app/src/test/java/com/xiutai/pokequiz/data/network/PokemonGraphQlClientTest.kt)
- 仓储层
  - [app/src/test/java/com/xiutai/pokequiz/data/repository/PokemonRepositoryImplTest.kt](app/src/test/java/com/xiutai/pokequiz/data/repository/PokemonRepositoryImplTest.kt)
- 分页层
  - [app/src/test/java/com/xiutai/pokequiz/data/paging/PokemonSpeciesPagingSourceTest.kt](app/src/test/java/com/xiutai/pokequiz/data/paging/PokemonSpeciesPagingSourceTest.kt)
- 视图模型层
  - [app/src/test/java/com/xiutai/pokequiz/feature/home/HomeViewModelTest.kt](app/src/test/java/com/xiutai/pokequiz/feature/home/HomeViewModelTest.kt)
  - [app/src/test/java/com/xiutai/pokequiz/feature/detail/DetailViewModelTest.kt](app/src/test/java/com/xiutai/pokequiz/feature/detail/DetailViewModelTest.kt)
  - [app/src/test/java/com/xiutai/pokequiz/feature/root/RootViewModelTest.kt](app/src/test/java/com/xiutai/pokequiz/feature/root/RootViewModelTest.kt)
- UI 工具映射
  - [app/src/test/java/com/xiutai/pokequiz/core/ui/PokemonColorMapperTest.kt](app/src/test/java/com/xiutai/pokequiz/core/ui/PokemonColorMapperTest.kt)

### 4.2 Android 仪器测试覆盖模块

- 导航
  - [app/src/androidTest/java/com/xiutai/pokequiz/core/navigation/AppDestinationTest.kt](app/src/androidTest/java/com/xiutai/pokequiz/core/navigation/AppDestinationTest.kt)
- 首页路由与状态
  - [app/src/androidTest/java/com/xiutai/pokequiz/feature/home/HomeScreenRouteTest.kt](app/src/androidTest/java/com/xiutai/pokequiz/feature/home/HomeScreenRouteTest.kt)
- 详情页路由与状态
  - [app/src/androidTest/java/com/xiutai/pokequiz/feature/detail/DetailScreenRouteTest.kt](app/src/androidTest/java/com/xiutai/pokequiz/feature/detail/DetailScreenRouteTest.kt)
- 欢迎页
  - [app/src/androidTest/java/com/xiutai/pokequiz/feature/splash/SplashScreenTest.kt](app/src/androidTest/java/com/xiutai/pokequiz/feature/splash/SplashScreenTest.kt)

## 5. 关键验证点

- GraphQL 请求体构造与响应解析正确
- GraphQL 错误、HTTP 失败、空结果等异常分支行为正确
- GraphQL 协程取消时会触发底层 OkHttp 请求取消
- Repository 查询模式转换与委托调用正确
- PagingSource 分页 key 计算与错误回传正确
- Home/Detail/Root ViewModel 状态流转与副作用调用正确
- Compose 路由测试覆盖首页、详情页、欢迎页和导航编码行为
- 颜色映射覆盖所有已定义颜色以及默认回退颜色
