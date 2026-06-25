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
 * 个人主页 - 基于 aim/personalpage.svg 设计稿
 *
 * 页面结构:
 * - 顶部导航栏: 返回按钮 + 标题
 * - 用户信息区域: 头像 + 用户名 + 锻炼天数 + 设置按钮
 * - 统计卡片: 累计时长 + 消耗热量 + 完成课程
 * - 菜单卡片: 训练历史 + 我的收藏 + 帮助与反馈
 * - 底部导航栏: 首页 + 锻炼 + 我的
 */
class PersonalActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_personal)

        // 处理顶部状态栏内边距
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

        // 处理底部导航栏内边距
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
     * 初始化视图组件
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

        // 帮助与反馈
        findViewById<LinearLayout>(R.id.layout_help).setOnClickListener {
            Toast.makeText(this, getString(R.string.toast_coming_soon, getString(R.string.personal_help)), Toast.LENGTH_SHORT).show()
        }

        // 底部导航 - 首页
        findViewById<LinearLayout>(R.id.tab_home).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        // 底部导航 - 锻炼
        findViewById<LinearLayout>(R.id.tab_exercise).setOnClickListener {
            val intent = Intent(this, TrainingListActivity::class.java)
            startActivity(intent)
        }

        // 底部导航 - 我的 (当前页面，不需要跳转)
        findViewById<LinearLayout>(R.id.tab_profile).setOnClickListener {
            // 已经在当前页面
        }

        // 设置底部导航选中状态
        setSelectedTab(R.id.tab_profile)

        // 加载用户信息（用户名 + 头像）
        loadUserInfo()
    }

    override fun onResume() {
        super.onResume()
        // 从设置页返回时刷新用户名和头像
        loadUserInfo()
    }

    /**
     * 从 SharedPreferences 加载用户名和头像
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
                ivAvatar.setImageResource(R.drawable.shape_bg_avatar_placeholder)
            }
        } else {
            ivAvatar.setImageResource(R.drawable.shape_bg_avatar_placeholder)
        }
    }

    /**
     * 设置底部导航栏选中状态
     * 优化: 统一选中/未选中样式，添加 ripple 触摸反馈
     */
    private fun setSelectedTab(selectedTabId: Int) {
        val tabs = listOf(R.id.tab_home, R.id.tab_exercise, R.id.tab_profile)
        val accentColor = ContextCompat.getColor(this, R.color.icon_accent)
        val secondaryColor = ContextCompat.getColor(this, R.color.icon_secondary)

        // 获取 ripple 背景
        val typedValue = TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, typedValue, true)

        tabs.forEach { tabId ->
            val tab = findViewById<LinearLayout>(tabId)
            val icon = tab.getChildAt(0) as ImageView
            val text = tab.getChildAt(1) as TextView

            // 设置 ripple 触摸反馈
            tab.setBackgroundResource(typedValue.resourceId)

            if (tabId == selectedTabId) {
                icon.setColorFilter(accentColor)
                text.setTextColor(accentColor)
                text.typeface = android.graphics.Typeface.DEFAULT_BOLD
            } else {
                icon.setColorFilter(secondaryColor)
                text.setTextColor(secondaryColor)
                text.typeface = android.graphics.Typeface.DEFAULT
            }
        }
    }
}
