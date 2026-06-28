package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * 个人主页 Activity —— 基于 aim/personalpage.svg 设计稿。
 *
 * 该类负责展示用户的个人中心界面，页面结构分为四个主要区域：
 * - **顶部导航栏**：包含返回按钮（关闭当前页面）与页面标题。
 * - **用户信息区域**：展示用户头像、用户名、锻炼天数统计，以及跳转设置页的入口按钮。
 * - **统计卡片**：以卡片形式展示累计训练时长、消耗热量和已完成课程数量。
 * - **菜单卡片**：提供"训练历史"、"我的收藏"、"帮助与反馈"三个功能入口，点击可跳转到对应页面。
 * - **底部导航栏**：包含"首页"、"锻炼"、"我的"三个 Tab，用于全局页面切换。
 *
 * 继承自 [BaseActivity]，复用公共的 Activity 基础逻辑（例如主题、工具方法等）。
 *
 * @see BaseActivity 父类基 Activity
 * @see SettingsActivity 设置页面
 * @see TrainingHistoryActivity 训练历史页面
 * @see FavoritesActivity 收藏页面
 */
class PersonalActivity : BaseActivity() {

    /**
     * Activity 创建生命周期回调。
     *
     * 执行以下初始化流程：
     * 1. 启用边到边（edge-to-edge）显示，使内容延伸到系统栏区域。
     * 2. 加载 `activity_personal` 布局文件。
     * 3. 通过 [ViewCompat.setOnApplyWindowInsetsListener] 为顶部 header 和底部导航栏
     *    设置系统窗口内边距（status bar / navigation bar），确保内容不被系统栏遮挡。
     * 4. 调用 [initViews] 初始化各 UI 组件的点击事件和状态。
     *
     * @param savedInstanceState 如果 Activity 是重建的，则包含之前保存的状态数据；否则为 null
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_personal)

        // 处理顶部状态栏内边距：动态获取系统栏高度并设置为 paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                v.paddingLeft,
                systemBars.top,
                v.paddingRight,
                v.paddingBottom
            )
            insets
        }

        // 处理底部导航栏内边距：动态获取系统栏高度并设置为 paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_bottom_nav)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                v.paddingLeft,
                v.paddingTop,
                v.paddingRight,
                systemBars.bottom
            )
            insets
        }

        initViews()
    }

    /**
     * Activity 恢复生命周期回调。
     *
     * 每次页面重新可见时（例如从设置页返回后），重新加载用户信息以确保
     * 用户名和头像与 [SettingsActivity] 中的最新修改保持同步。
     *
     * @see loadUserInfo 加载用户信息的核心方法
     */
    override fun onResume() {
        super.onResume()
        // 从设置页返回时刷新用户名和头像
        loadUserInfo()
    }

    /**
     * 初始化所有视图组件，绑定点击事件和初始状态。
     *
     * 包含以下绑定逻辑：
     * - **返回按钮** (`iv_back`)：点击调用 [finish] 关闭当前页面。
     * - **设置按钮** (`iv_settings`)：点击跳转到 [SettingsActivity]。
     * - **训练历史入口** (`layout_training_history`)：点击跳转到 [TrainingHistoryActivity]。
     * - **我的收藏入口** (`layout_favorites`)：点击跳转到 [FavoritesActivity]。
     * - **帮助与反馈入口** (`layout_help`)：点击弹出 Toast 提示"即将上线"。
     * - **底部导航 - 首页** (`tab_home`)：跳转到 [MainActivity] 并清除回退栈。
     * - **底部导航 - 锻炼** (`tab_exercise`)：跳转到 [TrainingListActivity]。
     * - **底部导航 - 我的** (`tab_profile`)：当前页面，无需跳转。
     * - 调用 [setSelectedTab] 设置"我的" Tab 为选中状态。
     * - 调用 [loadUserInfo] 加载并显示用户信息。
     */
    private fun initViews() {
        // 返回按钮
        findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            finish()
        }

        // 设置按钮 → 跳转到设置页
        findViewById<ImageView>(R.id.iv_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // 训练历史 → 跳转到训练历史页
        findViewById<LinearLayout>(R.id.layout_training_history).setOnClickListener {
            startActivity(Intent(this, TrainingHistoryActivity::class.java))
        }

        // 我的收藏 → 跳转到收藏页
        findViewById<LinearLayout>(R.id.layout_favorites).setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }

        // 帮助与反馈：当前功能尚未实现，提示用户即将上线
        findViewById<LinearLayout>(R.id.layout_help).setOnClickListener {
            Toast.makeText(this, getString(R.string.toast_coming_soon, getString(R.string.personal_help)), Toast.LENGTH_SHORT).show()
        }

        // 底部导航 - 首页：跳转到主页面并清除任务栈中已有的 MainActivity 之上的页面
        findViewById<LinearLayout>(R.id.tab_home).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        // 底部导航 - 锻炼：跳转到训练列表页面
        findViewById<LinearLayout>(R.id.tab_exercise).setOnClickListener {
            val intent = Intent(this, TrainingListActivity::class.java)
            startActivity(intent)
        }

        // 底部导航 - 我的 (当前页面，不需要跳转)
        findViewById<LinearLayout>(R.id.tab_profile).setOnClickListener {
            // 已经在当前页面，无操作
        }

        // 设置底部导航选中状态：高亮"我的" Tab
        setSelectedTab(R.id.tab_profile)

        // 加载用户信息（用户名 + 头像）
        loadUserInfo()
    }

    /**
     * 从 SharedPreferences 加载用户名和头像并显示到界面。
     *
     * 读取逻辑：
     * - **用户名**：从 SharedPreferences 中读取 `KEY_USERNAME`，默认值为 "FitLife 用户"。
     * - **头像**：从 SharedPreferences 中读取 `KEY_AVATAR_URI`。
     *   - 如果 URI 不为空，通过 [Uri.parse] 解析并通过 [ImageView.setImageURI] 设置图片，
     *     同时将 scaleType 设为 [ImageView.ScaleType.CENTER_CROP] 以确保图片居中裁剪填充。
     *   - 如果 URI 为空或解析失败，则使用默认占位图 `shape_bg_avatar_placeholder`。
     *
     * SharedPreferences 文件的名称和键名由 [SettingsActivity] 中的常量定义。
     *
     * @see SettingsActivity.PREF_NAME
     * @see SettingsActivity.KEY_USERNAME
     * @see SettingsActivity.KEY_AVATAR_URI
     */
    private fun loadUserInfo() {
        val prefs = getSharedPreferences(SettingsActivity.PREF_NAME, MODE_PRIVATE)

        // 用户名
        val username = prefs.getString(SettingsActivity.KEY_USERNAME, "FitLife 用户") ?: "FitLife 用户"
        findViewById<TextView>(R.id.tv_username).text = username

        // 头像
        val ivAvatar = findViewById<ImageView>(R.id.iv_avatar)
        val uriString = prefs.getString(SettingsActivity.KEY_AVATAR_URI, null)
        if (uriString != null) {
            try {
                ivAvatar.setImageURI(Uri.parse(uriString))
                ivAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
            } catch (e: Exception) {
                // URI 解析失败时回退到默认占位图
                ivAvatar.setImageResource(R.drawable.shape_bg_avatar_placeholder)
            }
        } else {
            ivAvatar.setImageResource(R.drawable.shape_bg_avatar_placeholder)
        }
    }

    /**
     * 设置底部导航栏中指定 Tab 的选中状态。
     *
     * 实现细节：
     * - 遍历所有 Tab（首页 `tab_home`、锻炼 `tab_exercise`、我的 `tab_profile`）。
     * - 为每个 Tab 容器设置 Android 系统的 ripple 触摸反馈背景（`selectableItemBackgroundBorderless`）。
     * - 选中的 Tab 图标和文字使用强调色（`icon_accent`），文字加粗。
     * - 未选中的 Tab 图标和文字使用次要色（`icon_secondary`），文字正常粗细。
     *
     * @param selectedTabId 需要标记为选中状态的 Tab 的资源 ID（例如 `R.id.tab_profile`）
     */
    private fun setSelectedTab(selectedTabId: Int) {
        val tabs = listOf(R.id.tab_home, R.id.tab_exercise, R.id.tab_profile)
        val accentColor = ContextCompat.getColor(this, R.color.icon_accent)
        val secondaryColor = ContextCompat.getColor(this, R.color.icon_secondary)

        // 获取 ripple 背景：解析当前主题中的 selectableItemBackgroundBorderless 属性
        val typedValue = TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, typedValue, true)

        tabs.forEach { tabId ->
            val tab = findViewById<LinearLayout>(tabId)
            // Tab 容器内第一个子 View 是图标，第二个是文字标签
            val icon = tab.getChildAt(0) as ImageView
            val text = tab.getChildAt(1) as TextView

            // 设置 ripple 触摸反馈
            tab.setBackgroundResource(typedValue.resourceId)

            if (tabId == selectedTabId) {
                // 选中状态：高亮色 + 粗体
                icon.setColorFilter(accentColor)
                text.setTextColor(accentColor)
                text.typeface = android.graphics.Typeface.DEFAULT_BOLD
            } else {
                // 未选中状态：次要色 + 常规字体
                icon.setColorFilter(secondaryColor)
                text.setTextColor(secondaryColor)
                text.typeface = android.graphics.Typeface.DEFAULT
            }
        }
    }
}
