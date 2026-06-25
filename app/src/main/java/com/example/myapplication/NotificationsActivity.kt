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
 * 通知页面
 *
 * 功能:
 * - 展示通知列表（训练提醒、成就达成、课程更新、系统通知）
 * - 点击标记已读
 * - 全部已读
 * - 空状态提示
 */
class NotificationsActivity : BaseActivity() {

    companion object {
        const val PREF_NAME = "notifications"
        const val KEY_READ_IDS = "read_ids"
    }

    private lateinit var rvNotifications: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var btnMarkAllRead: TextView
    private lateinit var prefs: SharedPreferences
    private val notifications = mutableListOf<AppNotification>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notifications)

        // 处理顶部状态栏
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE)
        initViews()
        loadNotifications()
    }

    private fun initViews() {
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        rvNotifications = findViewById(R.id.rv_notifications)
        layoutEmpty = findViewById(R.id.layout_empty)
        btnMarkAllRead = findViewById(R.id.btn_mark_all_read)

        rvNotifications.layoutManager = LinearLayoutManager(this)

        // 全部已读
        btnMarkAllRead.setOnClickListener {
            notifications.forEach { it.isRead = true }
            saveReadIds(notifications.map { it.id }.toSet())
            rvNotifications.adapter?.notifyDataSetChanged()
        }
    }

    /**
     * 加载通知数据
     */
    private fun loadNotifications() {
        notifications.clear()
        notifications.addAll(getSampleNotifications())

        // 恢复已读状态
        val readIds = getReadIds()
        notifications.forEach { if (readIds.contains(it.id)) it.isRead = true }

        if (notifications.isEmpty()) {
            rvNotifications.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        } else {
            rvNotifications.visibility = View.VISIBLE
            layoutEmpty.visibility = View.GONE

            rvNotifications.adapter = NotificationAdapter(notifications) { notification, position ->
                // 点击标记已读
                if (!notification.isRead) {
                    notification.isRead = true
                    saveReadIds(getReadIds() + notification.id)
                    rvNotifications.adapter?.notifyItemChanged(position)
                }
            }
        }
    }

    /**
     * 获取已读通知 ID 集合
     */
    private fun getReadIds(): Set<Int> {
        val idsString = prefs.getString(KEY_READ_IDS, "") ?: ""
        if (idsString.isBlank()) return emptySet()
        return idsString.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    /**
     * 保存已读通知 ID
     */
    private fun saveReadIds(ids: Set<Int>) {
        prefs.edit().putString(KEY_READ_IDS, ids.joinToString(",")).apply()
    }

    /**
     * 示例通知数据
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
