package com.example.myapplication

import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * 通知页面 Activity。
 *
 * 用于展示应用的通知列表，支持以下功能：
 * - **通知列表展示**：通过 [RecyclerView] 展示多种类型的通知（训练提醒、成就达成、课程更新、系统通知）。
 *   每条通知显示标题、内容摘要、时间和已读/未读状态（红点标识）。
 * - **标记已读**：点击未读通知将其标记为已读，已读状态持久化到 SharedPreferences。
 * - **全部已读**：一键将所有通知标记为已读。
 * - **空状态提示**：当通知列表为空时，显示空状态视图。
 *
 * 已读状态通过通知 ID 集合存储，格式为逗号分隔的 ID 字符串（如 `"1,3,5"`）。
 * 当前使用示例数据进行展示。
 *
 * 继承自 [BaseActivity]。
 *
 * @property rvNotifications 展示通知列表的 RecyclerView
 * @property layoutEmpty 无通知时显示的空状态布局容器
 * @property btnMarkAllRead 全部已读按钮
 * @property prefs 用于持久化已读状态的 SharedPreferences 实例
 * @property notifications 当前通知数据列表（可变）
 *
 * @see AppNotification 通知数据类
 * @see NotificationAdapter 通知列表适配器
 */
class NotificationsActivity : BaseActivity() {

    /**
     * 伴生对象：定义 SharedPreferences 存储相关常量。
     *
     * @property PREF_NAME SharedPreferences 文件名
     * @property KEY_READ_IDS 已读通知 ID 集合的存储键
     */
    companion object {
        /** SharedPreferences 文件名 */
        const val PREF_NAME = "notifications"
        /** 已读通知 ID 存储键 */
        const val KEY_READ_IDS = "read_ids"
    }

    /** 通知列表 RecyclerView */
    private lateinit var rvNotifications: RecyclerView
    /** 空状态布局容器 */
    private lateinit var layoutEmpty: LinearLayout
    /** 全部已读按钮 */
    private lateinit var btnMarkAllRead: TextView
    /** SharedPreferences 实例，用于持久化已读通知 ID */
    private lateinit var prefs: SharedPreferences
    /** 通知数据列表，可变以支持运行时更新已读状态 */
    private val notifications = mutableListOf<AppNotification>()

    /**
     * Activity 创建生命周期回调。
     *
     * 执行流程：
     * 1. 启用边到边显示。
     * 2. 加载 `activity_notifications` 布局。
     * 3. 为顶部 header 设置系统栏内边距。
     * 4. 初始化 SharedPreferences 实例。
     * 5. 调用 [initViews] 绑定 UI 事件。
     * 6. 调用 [loadNotifications] 加载通知数据并设置适配器。
     *
     * @param savedInstanceState Activity 重建时的状态数据
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notifications)

        // 处理顶部状态栏内边距
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE)
        initViews()
        loadNotifications()
    }

    /**
     * 初始化视图组件。
     *
     * 绑定逻辑：
     * - **返回按钮** (`iv_back`)：关闭当前页面。
     * - 获取 RecyclerView、空状态容器、全部已读按钮的引用。
     * - 为 RecyclerView 设置 [LinearLayoutManager]。
     * - **全部已读按钮** (`btn_mark_all_read`)：遍历所有通知将其标记为已读，
     *   保存已读 ID 集合到 SharedPreferences，并刷新列表显示。
     */
    private fun initViews() {
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        rvNotifications = findViewById(R.id.rv_notifications)
        layoutEmpty = findViewById(R.id.layout_empty)
        btnMarkAllRead = findViewById(R.id.btn_mark_all_read)

        rvNotifications.layoutManager = LinearLayoutManager(this)

        // 全部已读：标记所有通知为已读并持久化
        btnMarkAllRead.setOnClickListener {
            notifications.forEach { it.isRead = true }
            saveReadIds(notifications.map { it.id }.toSet())
            rvNotifications.adapter?.notifyDataSetChanged()
        }
    }

    /**
     * 加载通知数据并刷新列表。
     *
     * 流程：
     * 1. 清空当前通知列表，加载示例数据。
     * 2. 从 SharedPreferences 读取已读 ID 集合，恢复每条通知的已读状态。
     * 3. 如果列表为空：隐藏 RecyclerView，显示空状态视图。
     * 4. 如果列表非空：显示 RecyclerView，绑定 [NotificationAdapter]。
     *
     * [NotificationAdapter] 的点击回调：点击未读通知时，将其标记为已读，
     * 将 ID 加入已读集合并持久化，然后刷新该项的显示。
     */
    private fun loadNotifications() {
        notifications.clear()
        notifications.addAll(getSampleNotifications())

        // 恢复已读状态：将已持久化的已读 ID 对应的通知标记为已读
        val readIds = getReadIds()
        notifications.forEach { if (readIds.contains(it.id)) it.isRead = true }

        if (notifications.isEmpty()) {
            rvNotifications.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        } else {
            rvNotifications.visibility = View.VISIBLE
            layoutEmpty.visibility = View.GONE

            rvNotifications.adapter = NotificationAdapter(notifications) { notification, position ->
                // 点击标记已读：仅未读通知才触发
                if (!notification.isRead) {
                    notification.isRead = true
                    // 将当前通知 ID 加入已读集合并持久化
                    saveReadIds(getReadIds() + notification.id)
                    rvNotifications.adapter?.notifyItemChanged(position)
                }
            }
        }
    }

    /**
     * 从 SharedPreferences 获取已读通知 ID 集合。
     *
     * 存储格式为逗号分隔的 ID 字符串（如 `"1,3,5"`），解析后转为 [Set]。
     * 解析失败的 ID 会被 [mapNotNull] 过滤。
     *
     * @return 已读通知 ID 的不可变集合，若没有已读记录则返回空集合
     */
    private fun getReadIds(): Set<Int> {
        val idsString = prefs.getString(KEY_READ_IDS, "") ?: ""
        if (idsString.isBlank()) return emptySet()
        return idsString.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    /**
     * 将已读通知 ID 集合保存到 SharedPreferences。
     *
     * 将 ID 集合转为逗号分隔的字符串后持久化。
     *
     * @param ids 已读通知 ID 的集合
     */
    private fun saveReadIds(ids: Set<Int>) {
        prefs.edit().putString(KEY_READ_IDS, ids.joinToString(",")).apply()
    }

    /**
     * 生成示例通知数据。
     *
     * 包含 6 条示例通知，涵盖 4 种通知类型：
     * - `reminder`（训练提醒）
     * - `achievement`（成就达成）
     * - `course`（课程更新）
     * - `system`（系统通知）
     *
     * 其中最后两条预设为已读状态，其余为未读。
     *
     * @return 包含 6 条 [AppNotification] 的不可变列表
     */
    private fun getSampleNotifications(): List<AppNotification> = listOf(
        AppNotification(1, "reminder", "该训练啦！", "今天还没有训练记录，坚持锻炼才能看到效果哦", "刚刚", false),
        AppNotification(2, "achievement", "成就达成！", "恭喜你完成连续7天训练，获得「坚持不懈」成就", "2小时前", false),
        AppNotification(3, "course", "新课程上线", "「背部力量进阶」已更新，快来挑战更高难度", "5小时前", false),
        AppNotification(4, "system", "版本更新", "FitLife v1.1 已发布，新增训练历史和收藏功能", "1天前", false),
        AppNotification(5, "reminder", "训练提醒", "距离上次训练已过去2天，别忘了今天的训练计划", "2天前", true),
        AppNotification(6, "achievement", "里程碑达成！", "你已完成累计1000分钟训练，继续加油！", "3天前", true),
    )
}
