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

/**
 * 应用主页 Activity
 *
 * 应用的核心页面，作为登录后的主入口。整合了顶部导航栏、肌肉分组标签、
 * 训练推荐卡片、底部导航栏等功能区域，承担各模块间的路由调度角色。
 *
 * 页面结构（从上到下）：
 * - **顶部 Header 区域**（[initHeaderActions]）：通知图标入口
 * - **肌肉标签区域**（[initMuscleLabels]）：胸肌、腹肌、大腿，点击跳转至对应训练列表
 * - **训练卡片区域**（[initTrainingCards]）：今日训练、推荐训练，点击跳转至训练列表
 * - **底部导航栏**（[initBottomNavigation]）：首页 / 锻炼 / 我的 三个 Tab
 *
 * 适配处理：
 * - 顶部 Header 适配系统状态栏上内边距
 * - 底部导航栏适配系统导航栏下内边距
 * - 底部 Tab 选中状态使用主题强调色与次要色区分
 *
 * 布局资源: R.layout.activity_main
 *
 * @see TrainingListActivity 训练列表页
 * @see NotificationsActivity 通知页
 * @see PersonalActivity 个人主页
 */
class MainActivity : BaseActivity() {

    // ==================== 生命周期方法 ====================

    /**
     * Activity 创建生命周期回调
     *
     * 初始化主页的所有视图与交互逻辑。执行步骤：
     * 1. 启用边到边显示模式
     * 2. 设置布局文件 [R.layout.activity_main]
     * 3. 为顶部 Header 区域适配系统状态栏内边距
     * 4. 为底部导航栏区域适配系统导航栏内边距
     * 5. 依次初始化四个功能模块：[initBottomNavigation]、[initMuscleLabels]、
     *    [initTrainingCards]、[initHeaderActions]
     *
     * @param savedInstanceState 保存的实例状态 Bundle，首次创建时为 null
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // 启用边到边显示
        setContentView(R.layout.activity_main) // 设置主页布局

        // 处理顶部状态栏内边距：Header 区域避开状态栏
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

        // 处理底部导航栏内边距：Bottom Nav 避开系统导航栏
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

        // 依次初始化各功能模块
        initBottomNavigation() // 底部导航栏
        initMuscleLabels()     // 肌肉分组标签
        initTrainingCards()    // 训练推荐卡片
        initHeaderActions()    // 顶部导航栏操作
    }

    // ==================== 初始化方法 ====================

    /**
     * 初始化顶部导航栏操作
     *
     * 当前实现仅包含通知图标点击事件：
     * - 点击通知图标（R.id.iv_notification）跳转至 [NotificationsActivity] 通知页
     *
     * 后续可在本方法中扩展更多 Header 区域的交互逻辑。
     */
    private fun initHeaderActions() {
        // 通知图标 → 跳转到通知页
        findViewById<View>(R.id.iv_notification).setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
    }

    /**
     * 初始化底部导航栏
     *
     * 为底部三个 Tab 绑定点击事件，实现页面路由：
     * - **tab_home**（首页）：当前已在首页，无需操作
     * - **tab_exercise**（锻炼）：跳转至 [TrainingListActivity] 训练列表页
     * - **tab_profile**（我的）：跳转至 [PersonalActivity] 个人主页
     *
     * 初始化完成后调用 [setSelectedTab]，将"首页"设为当前选中状态，
     * 使对应 Tab 的图标和文字以强调色高亮显示。
     */
    private fun initBottomNavigation() {
        // "首页" Tab 点击 - 当前页面，无需操作
        findViewById<View>(R.id.tab_home).setOnClickListener {
            // 已经在首页，无需跳转操作
        }

        // "锻炼" Tab 点击 - 跳转到训练列表页
        findViewById<View>(R.id.tab_exercise).setOnClickListener {
            startActivity(Intent(this, TrainingListActivity::class.java))
        }

        // "我的" Tab 点击 - 跳转到个人主页
        findViewById<View>(R.id.tab_profile).setOnClickListener {
            startActivity(Intent(this, PersonalActivity::class.java))
        }

        // 设置底部导航选中状态 - 当前在首页，高亮"首页"Tab
        setSelectedTab(R.id.tab_home)
    }

    /**
     * 设置底部导航栏的选中状态
     *
     * 遍历底部导航栏的三个 Tab，根据 [selectedTabId] 确定选中/非选中状态，
     * 并统一设置各自的图标颜色、文字颜色、字体样式和触摸反馈背景。
     *
     * 样式规则：
     * - **选中 Tab**：图标和文字使用强调色 [R.color.icon_accent]，文字加粗
     * - **非选中 Tab**：图标和文字使用次要色 [R.color.icon_secondary]，文字正常粗细
     * - **所有 Tab**：统一添加 ripple 触摸反馈背景（selectableItemBackgroundBorderless）
     *
     * @param selectedTabId 需要设置为选中状态的 Tab 资源 ID，必须是 R.id.tab_home、
     *        R.id.tab_exercise 或 R.id.tab_profile 之一
     */
    private fun setSelectedTab(selectedTabId: Int) {
        val tabs = listOf(R.id.tab_home, R.id.tab_exercise, R.id.tab_profile)
        val accentColor = ContextCompat.getColor(this, R.color.icon_accent) // 选中强调色
        val secondaryColor = ContextCompat.getColor(this, R.color.icon_secondary) // 非选中次要色

        // 获取系统 ripple 触摸反馈背景资源
        val typedValue = TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, typedValue, true)

        tabs.forEach { tabId ->
            val tab = findViewById<LinearLayout>(tabId)
            val icon = tab.getChildAt(0) as ImageView // Tab 第一个子控件为图标
            val text = tab.getChildAt(1) as TextView  // Tab 第二个子控件为文字

            // 统一设置 ripple 触摸反馈背景
            tab.setBackgroundResource(typedValue.resourceId)

            if (tabId == selectedTabId) {
                // 选中状态：强调色 + 加粗
                icon.setColorFilter(accentColor)
                text.setTextColor(accentColor)
                text.typeface = android.graphics.Typeface.DEFAULT_BOLD
            } else {
                // 非选中状态：次要色 + 正常粗细
                icon.setColorFilter(secondaryColor)
                text.setTextColor(secondaryColor)
                text.typeface = android.graphics.Typeface.DEFAULT
            }
        }
    }

    /**
     * 初始化肌肉分组标签点击事件
     *
     * 为主页上的三个肌肉分组标签绑定点击事件，点击后携带分类参数
     * 跳转至 [TrainingListActivity]：
     * - **tv_label_chest**（胸肌）→ 跳转至"胸部"分类（索引 0）
     * - **tv_label_abs**（腹肌）→ 跳转至"核心"分类（索引 4）
     * - **tv_label_thighs**（大腿）→ 跳转至"腿部"分类（索引 6）
     *
     * 实际跳转通过 [navigateToTrainingList] 方法完成，
     * 分类名称与索引通过 Intent extra 传递给目标 Activity。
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
     * 初始化训练推荐卡片点击事件
     *
     * 为主页上的两张训练推荐卡片绑定点击事件：
     * - **card_today_training**（今日训练）→ 跳转至 [TrainingListActivity]
     * - **card_recommend_training**（锻炼安排）→ 跳转至 [TrainingListActivity]
     *
     * 两张卡片当前均跳转至同一个训练列表页，不携带分类参数。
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

    // ==================== 导航方法 ====================

    /**
     * 跳转至训练列表页，携带分类信息
     *
     * 创建指向 [TrainingListActivity] 的显式 Intent，通过 Intent extra
     * 传递分类名称和分类索引，以便目标 Activity 根据分类参数定位到对应的训练项。
     *
     * @param categoryName 训练分类的中文名称，例如 "胸部"、"核心"、"腿部"
     * @param categoryIndex 训练分类的索引值，对应 [TrainingListActivity] 中的分类位置
     *
     * @see TrainingListActivity
     */
    private fun navigateToTrainingList(categoryName: String, categoryIndex: Int) {
        val intent = Intent(this, TrainingListActivity::class.java)
        intent.putExtra("category_name", categoryName) // 传递分类名称
        intent.putExtra("category_index", categoryIndex) // 传递分类索引
        startActivity(intent)
    }
}
