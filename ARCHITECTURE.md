# FitLife 项目架构文档

## 1. 项目概述

**FitLife** 是一款基于 Android 的健身训练应用，帮助用户进行自重训练课程、追踪训练历史、管理收藏课程和用户资料。

| 属性 | 值 |
|------|-----|
| 应用名 | FitLife |
| 包名 | `com.example.myapplication` |
| 语言 | Kotlin |
| 构建系统 | Gradle KTS + Version Catalog |
| AGP | 9.2.1 |
| compileSdk | 37 |
| minSdk | 30 |
| targetSdk | 36 |
| 最低 Java | 11 |
| 主题 | Material 3 Light NoActionBar |

---

## 2. 项目目录结构

```
MyApplication5/
├── app/                          # 主模块
│   ├── build.gradle.kts          # 模块构建配置
│   ├── release.keystore          # 签名密钥
│   ├── proguard-rules.pro        # 混淆规则
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/myapplication/
│       │   │   ├── data/         # (隐含) 数据模型
│       │   │   │   ├── Exercise.kt
│       │   │   │   ├── TrainingCourse.kt
│       │   │   │   ├── TrainingRecord.kt
│       │   │   │   └── AppNotification.kt
│       │   │   ├── ui/           # (隐含) Activity + Adapter
│       │   │   │   ├── BaseActivity.kt
│       │   │   │   ├── SplashActivity.kt
│       │   │   │   ├── LoginActivity.kt
│       │   │   │   ├── MainActivity.kt
│       │   │   │   ├── TrainingListActivity.kt
│       │   │   │   ├── TrainingDetailActivity.kt
│       │   │   │   ├── PersonalActivity.kt
│       │   │   │   ├── SettingsActivity.kt
│       │   │   │   ├── TrainingHistoryActivity.kt
│       │   │   │   ├── FavoritesActivity.kt
│       │   │   │   └── NotificationsActivity.kt
│       │   │   ├── adapter/
│       │   │   │   ├── CourseListAdapter.kt
│       │   │   │   ├── TrainingHistoryAdapter.kt
│       │   │   │   ├── FavoritesAdapter.kt
│       │   │   │   └── NotificationAdapter.kt
│       │   │   └── manager/
│       │   │       ├── ExerciseManager.kt
│       │   │       └── FavoriteManager.kt
│       │   └── res/
│       │       ├── anim/         # 4个页面过渡动画
│       │       ├── color/        # 导航栏颜色状态选择器
│       │       ├── drawable/     # 100+ 图标/形状/位图
│       │       ├── layout/       # 24个布局文件
│       │       ├── mipmap-*/     # 启动图标 (adaptive)
│       │       ├── values/       # colors, strings, dimens, themes
│       │       └── xml/          # FileProvider, backup 规则
│       ├── test/                 # 单元测试 (1个占位)
│       └── androidTest/          # 仪表化测试 (1个占位)
├── aim/                          # 原始设计素材 (不打包进APK)
├── gradle/
│   └── libs.versions.toml        # 版本目录
├── build.gradle.kts              # 根构建文件
├── settings.gradle.kts           # 项目设置
├── gradle.properties             # Gradle属性
├── gradlew / gradlew.bat         # Gradle wrapper
└── .gitignore
```

---

## 3. 构建配置

### 3.1 依赖版本 (`gradle/libs.versions.toml`)

| 依赖 | 版本 |
|------|------|
| Android Gradle Plugin (AGP) | 9.2.1 |
| `androidx.core:core-ktx` | 1.19.0 |
| `androidx.appcompat:appcompat` | 1.7.1 |
| `com.google.android.material:material` | 1.14.0 |
| `androidx.activity:activity-ktx` | 1.13.0 |
| `androidx.constraintlayout:constraintlayout` | 2.2.1 |
| junit (test) | 4.13.2 |
| `androidx.test.ext:junit` | 1.3.0 |
| `androidx.test.espresso:espresso-core` | 3.7.0 |

### 3.2 签名配置 (`app/build.gradle.kts`)

- 使用 `release.keystore` 签名
- 密码: `myapp123`，别名: `myapp`
- Release 构建已关闭 minification

---

## 4. 导航流程图

```
SplashActivity (启动页)
    │
    │ [延迟2秒]
    ▼
LoginActivity (登录页)
    │
    │ [登录成功 → CLEAR_TASK]
    ▼
MainActivity (首页) ◄──────────────┐
    │   │    │                     │
    │   │    └──► NotificationsActivity (通知中心)
    │   │
    │   ├──► TrainingListActivity (课程列表)
    │   │         │
    │   │         └──► TrainingDetailActivity (训练详情)
    │   │                   │
    │   │                   └──► FavoriteManager (收藏管理)
    │   │
    │   └──► PersonalActivity (个人中心)
    │              │
    │              ├──► SettingsActivity (设置)
    │              │        │
    │              │        └──► SharedPreferences "user_prefs"
    │              │
    │              ├──► TrainingHistoryActivity (训练历史)
    │              │        │
    │              │        └──► SharedPreferences "training_history"
    │              │
    │              └──► FavoritesActivity (收藏列表)
    │                       │
    │                       └──► SharedPreferences "favorites"
    │
    └── [底部导航: 训练 → TrainingListActivity]
    └── [底部导航: 我的 → PersonalActivity]
```

---

## 5. AndroidManifest 一览

### 权限

| 权限 | 用途 |
|------|------|
| `android.permission.CAMERA` | 头像拍照 |

### Activity 列表

| Activity | exported | Intent Filter | 功能 |
|----------|----------|---------------|------|
| `SplashActivity` | ✅ | MAIN / LAUNCHER | 启动页 |
| `LoginActivity` | ❌ | — | 登录 |
| `MainActivity` | ❌ | — | 首页 |
| `TrainingListActivity` | ❌ | — | 课程浏览 |
| `TrainingDetailActivity` | ❌ | — | 训练执行 |
| `PersonalActivity` | ❌ | — | 个人中心 |
| `SettingsActivity` | ❌ | — | 资料设置 |
| `TrainingHistoryActivity` | ❌ | — | 训练记录 |
| `FavoritesActivity` | ❌ | — | 收藏管理 |
| `NotificationsActivity` | ❌ | — | 通知中心 |

### Provider

- `FileProvider` (`com.example.myapplication.fileprovider`) — 用于相机拍照分享照片

---

## 6. 核心类说明

### 6.1 数据模型

#### `Exercise.kt` — 训练动作 + 动作管理器

```kotlin
data class Exercise(
    val name: String,          // 动作名称，如"标准俯卧撑"
    val sets: Int,             // 组数
    val repsOrDuration: String,// "12次" / "30秒" / "3分钟"
    val tips: List<String>     // 动作要领 (3条)
)
```

**`ExerciseManager`** (单例):
- 维护 24 套课程的动作数据 (`Map<String, List<Exercise>>`)
- 覆盖 8 大部位 × 3 个难度 = 24 套课程，每套 3-5 个动作
- `getExercises(courseTitle)` 返回课程动作列表

#### `TrainingCourse.kt` — 课程 + 分类模型

```kotlin
data class TrainingCourse(
    val title: String,           // 课程标题
    val level: Int,              // 1=L1入门, 2=L2基础, 3=L3进阶
    val durationMinutes: Int,    // 课程时长(分钟)
    val calories: Int,           // 预估卡路里
    val description: String,     // 课程描述
    val participants: Int,       // 参与人数
    val categoryIndex: Int,      // 0-7: 胸/背/肩/手臂/核心/臀/腿/全身
    val imageRes: Int = 0        // 课程图片资源ID
)

data class CategoryItem(
    val name: String,
    val subtitle: String,
    val isSelected: Boolean = false,
    val index: Int
)
```

#### `TrainingRecord.kt` — 训练记录

```kotlin
data class TrainingRecord(
    val title: String,
    val level: Int,
    val durationMinutes: Int,
    val calories: Int,
    val date: String,            // "6月13日"
    val categoryIndex: Int
)
```

#### `AppNotification.kt` — 通知模型

```kotlin
data class AppNotification(
    val id: Int,
    val type: String,            // "reminder" / "achievement" / "course" / "system"
    val title: String,
    val content: String,
    val timeText: String,        // "刚刚" / "2小时前"
    var isRead: Boolean = false
)
```

### 6.2 工具/管理类

#### `BaseActivity.kt` — 基类 Activity

所有 Activity 继承此类，获得统一的页面滑动过渡动画：
- **前进**: 新页面从右滑入，旧页面向左微移 → `slide_in_right` + `slide_out_left`
- **后退**: 旧页面从左滑入，新页面向右滑出 → `slide_in_left` + `slide_out_right`

#### `FavoriteManager.kt` — 收藏管理单例

- 基于 `SharedPreferences("favorites")` 持久化
- 数据格式: `Set<String>`, key 为 `"title|categoryIndex"`
- 方法: `addFavorite`, `removeFavorite`, `toggleFavorite`, `isFavorite`, `getFavorites`

### 6.3 Activity 详解

#### `SplashActivity` — 启动页
- 绿色背景 + FitLife Logo + 进度指示器
- 延迟 2 秒后跳转 `LoginActivity`

#### `LoginActivity` — 登录
- 账号/密码输入框 + 登录按钮
- 支持 QQ/微信/注册（均为占位 toast）
- 登录成功后 `CLEAR_TASK` 跳转 `MainActivity`

#### `MainActivity` — 首页仪表盘
- 肌肉解剖图 + 可点击部位标签 (胸部/腹部/大腿)
- 今日训练 + 训练计划卡片
- 底部 3tab 导航栏 (首页/训练/我的) — 布局与 `PersonalActivity` 共用 `layout_bottom_nav.xml`
- 通知铃铛 → `NotificationsActivity`

#### `TrainingListActivity` — 课程浏览
- **搜索**: 实时模糊搜索（标题+描述），搜索时隐藏侧边栏
- **8 大部位分类侧边栏**: 胸/背/肩/手臂/核心/臀/腿/全身
- **排序**: 默认/按难度/按时长
- **筛选**: 难度(全部/L1/L2/L3) + 时长(全部/短/中/长)
- 多级过滤管道: 分类 → 搜索 → 难度 → 时长 → 排序
- 24 套课程硬编码在 Activity 中

#### `TrainingDetailActivity` — 训练执行
- 从 `ExerciseManager` 加载课程动作序列
- 循环倒计时器 (`CountDownTimer`)
- 圆形进度条 + MM:SS 时间显示
- 上一动作/下一动作切换 + 播放/暂停控制
- 3 条动作要领提示
- 收藏按钮（调用 `FavoriteManager`）

#### `PersonalActivity` — 个人中心
- 头像 + 用户名 + 累计训练天数
- 统计卡片: 总时长/总卡路里/完成课程数
- 菜单: 训练历史/我的收藏/帮助与反馈
- `onResume()` 刷新用户信息（接收 Settings 修改）

#### `SettingsActivity` — 资料设置
- 头像选择: 相册 / 相机拍照 / 取消 (BottomSheet)
- 用户名编辑 (最多20字，字符计数器)
- 性别选择 (男/女/保密)
- 年龄编辑 (SeekBar 10-110)
- 退出登录: 清除 SharedPreferences → 跳转 LoginActivity
- 使用 `FileProvider` 处理相机拍照

#### `TrainingHistoryActivity` — 训练记录
- 统计概览: 累计次数/总时长/总卡路里
- 格式: `"title|level|duration|calories|date|category;..."`
- 内置 10 条示例记录（无记录时展示）
- 空状态提示

#### `FavoritesActivity` — 收藏列表
- 从 `FavoriteManager.getFavorites()` 加载
- 取消收藏按钮（带确认）
- 空状态提示
- `onResume()` 刷新列表

#### `NotificationsActivity` — 通知中心
- 6 条示例通知（提醒/成就/课程/系统 4 类）
- 已读/未读状态管理 (SharedPreferences)
- 全部标记已读功能

### 6.4 RecyclerView Adapter

| Adapter | 布局文件 | 绑定的关键字段 |
|---------|----------|---------------|
| `CourseListAdapter` | `item_course_card.xml` | 标题/难度徽章/时长/描述/参与人数/课程图片 |
| `TrainingHistoryAdapter` | `item_training_history.xml` | 标题/难度/日期/时长/卡路里 |
| `FavoritesAdapter` | `item_favorite_course.xml` | 标题/难度/描述/时长/部位名/取消收藏按钮 |
| `NotificationAdapter` | `item_notification.xml` | 类型图标+颜色/标题/内容/时间/未读圆点 |

---

## 7. 数据持久化

| 数据 | 存储方式 | Key | 格式 |
|------|---------|-----|------|
| 用户资料 | `SharedPreferences("user_prefs")` | username, gender, age, avatar_uri | String/Int |
| 收藏列表 | `SharedPreferences("favorites")` | `"favorite_courses"` | `Set<String>` of `"title\|categoryIndex"` |
| 训练记录 | `SharedPreferences("training_history")` | `"records"` | `"title\|level\|duration\|calories\|date\|category;..."` |
| 通知已读 | `SharedPreferences("notifications")` | `"read_ids"` | `"1,2,3,..."` |
| 登录状态 | `SharedPreferences("login_prefs")` | — | 退出时清空 |

> **注意**: 所有持久化均使用 SharedPreferences，未使用 Room 数据库。

---

## 8. 资源概览

### 8.1 设计系统

- **品牌色**: 绿色系 — Primary `#8DC335`, Dark `#014F0A`, Medium `#009951`, Bright `#33C944`, Light `#E2F2E9`
- **辅助色**: 蓝色 `#0021B7`, 黄色 `#CCFF00`, 橙色 `#FF9800`, 红色 `#F44336`
- **间距规范**: 4dp 增量 (xs=4dp ~ 6xl=64dp)
- **圆角规范**: xs=4dp ~ full=999dp
- **字号规范**: display(36sp), h1~h4, body/big/small, caption, micro
- **动画时长**: fast(150ms), normal(300ms), slow(500ms)

### 8.2 布局文件 (24个)

| 布局 | 用途 |
|------|------|
| `activity_*.xml` (12个) | 各 Activity 页面布局 |
| `layout_bottom_nav.xml` | 共用底部导航栏 |
| `item_*.xml` (5个) | RecyclerView 列表项 |
| `dialog_*.xml` (7个) | BottomSheetDialog |

### 8.3 动画 (4个)

| 动画 | 效果 | 时长 |
|------|------|------|
| `slide_in_right` | 新页面从右滑入 | 300ms decelerate |
| `slide_out_left` | 旧页面向左微移 | 300ms accelerate |
| `slide_in_left` | 返回时页面从左滑入 | 300ms decelerate |
| `slide_out_right` | 返回时页面向右滑出 | 300ms accelerate |

---

## 9. 架构特征

1. **Base Activity 模式**: 所有 Activity 继承 `BaseActivity` 获得统一过场动画
2. **单例对象模式**: `ExerciseManager` 和 `FavoriteManager` 使用 Kotlin `object`
3. **Data Class 数据模型**: 所有模型使用不可变 `data class`
4. **RecyclerView ViewHolder 模式**: 4 个 Adapter 使用 lambda 回调处理点击
5. **BottomSheetDialog 模式**: 统一用于排序/筛选/编辑场景
6. **Edge-to-Edge**: 所有 Activity 启用 `enableEdgeToEdge()`
7. **底部导航复用**: `layout_bottom_nav.xml` 通过 `<include>` 在多个页面复用
8. **硬编码数据**: 24 套课程在 `TrainingListActivity` 和 `FavoritesActivity` 中均有冗余副本
9. **无 Jetpack ViewModel/LiveData/Room**: 纯 Activity 直接逻辑，无架构组件
10. **全中文界面**: 所有用户可见字符串均为中文

---

## 10. 潜在改进建议

| 问题 | 建议 |
|------|------|
| 课程数据硬编码+冗余 | 提取到统一的 Repository 或 Room 数据库 |
| 无 ViewModel | 引入 `ViewModel` + `LiveData/Flow` 解耦 UI 与数据 |
| 测试覆盖不足 | 补充核心业务逻辑的单元测试 |
| 通知/TrainingHistory 使用模拟数据 | 实现真实的业务逻辑生成 |
| `values-night/themes.xml` 为占位 | 完善深色主题配色 |
| 课程图片在 aim/ 目录未使用 | 清理或移入 assets |
