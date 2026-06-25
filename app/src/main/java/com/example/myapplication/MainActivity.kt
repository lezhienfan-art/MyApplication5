package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // 处理顶部状态栏内边距：header 区域避开状态栏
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

        // 处理底部导航栏内边距：bottom nav 避开系统导航栏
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

        initBottomNavigation()
        initMuscleLabels()
        initTrainingCards()
        initHeaderActions()
    }

    /**
     * 初始化顶部导航栏操作
     */
    private fun initHeaderActions() {
        // 通知图标 → 跳转到通知页
        findViewById<View>(R.id.iv_notification).setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
    }

    /**
     * 初始化底部导航栏
     */
    private fun initBottomNavigation() {
        // "首页" Tab 点击 - 当前页面
        findViewById<View>(R.id.tab_home).setOnClickListener {
            // 已经在首页，无需操作
        }

        // "锻炼" Tab 点击 - 跳转到训练列表页
        findViewById<View>(R.id.tab_exercise).setOnClickListener {
            startActivity(Intent(this, TrainingListActivity::class.java))
        }

        // "我的" Tab 点击 - 跳转到个人主页
        findViewById<View>(R.id.tab_profile).setOnClickListener {
            startActivity(Intent(this, PersonalActivity::class.java))
        }

        // 设置底部导航选中状态 - 当前在首页
        setSelectedTab(R.id.tab_home)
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

    /**
     * 初始化肌肉标签点击事件
     */
    private fun initMuscleLabels() {
        // 胸肌标签点击 - 跳转到胸肌训练列表
        findViewById<View>(R.id.tv_label_chest).setOnClickListener {
            navigateToTrainingList("胸部", 0)
        }

        // 腹肌标签点击 - 跳转到核心训练列表
        findViewById<View>(R.id.tv_label_abs).setOnClickListener {
            navigateToTrainingList("核心", 4)
        }

        // 大腿标签点击 - 跳转到腿部训练列表
        findViewById<View>(R.id.tv_label_thighs).setOnClickListener {
            navigateToTrainingList("腿部", 6)
        }
    }

    /**
     * 初始化训练卡片点击事件
     */
    private fun initTrainingCards() {
        // 今日训练卡片点击 - 跳转到训练列表页
        findViewById<View>(R.id.card_today_training).setOnClickListener {
            startActivity(Intent(this, TrainingListActivity::class.java))
        }

        // 锻炼安排卡片点击 - 跳转到训练列表页
        findViewById<View>(R.id.card_recommend_training).setOnClickListener {
            startActivity(Intent(this, TrainingListActivity::class.java))
        }
    }

    /**
     * 跳转到训练列表页
     * @param categoryName 分类名称
     * @param categoryIndex 分类索引
     */
    private fun navigateToTrainingList(categoryName: String, categoryIndex: Int) {
        val intent = Intent(this, TrainingListActivity::class.java)
        intent.putExtra("category_name", categoryName)
        intent.putExtra("category_index", categoryIndex)
        startActivity(intent)
    }
}
