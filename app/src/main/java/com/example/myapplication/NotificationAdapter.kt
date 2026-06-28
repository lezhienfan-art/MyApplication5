package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

/**
 * 通知列表适配器。
 *
 * 用于在 RecyclerView 中展示应用通知列表。
 * 每条通知显示类型图标（带颜色着色）、标题、内容、时间，
 * 以及区分已读/未读状态的视觉样式（未读红点、标题颜色）。
 * 支持点击通知项触发回调。
 *
 * @property notifications 通知数据列表，由外部传入，不可变
 * @property onNotificationClick 通知点击回调，参数为被点击的 [AppNotification] 及其位置索引
 */
class NotificationAdapter(
    private val notifications: List<AppNotification>,
    private val onNotificationClick: (AppNotification, Int) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    /**
     * 创建 ViewHolder，加载 item_notification 布局。
     *
     * @param parent 父级 ViewGroup，用于 LayoutInflater。
     * @param viewType 视图类型（本适配器未使用多类型）。
     * @return 初始化好的 [NotificationViewHolder] 实例。
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    /**
     * 将指定位置的通知数据绑定到 ViewHolder，同时传入位置索引。
     *
     * @param holder 要绑定的 [NotificationViewHolder]。
     * @param position 数据在列表中的索引位置。
     */
    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(notifications[position], position)
    }

    /**
     * 返回通知列表项总数。
     *
     * @return [notifications] 列表的大小。
     */
    override fun getItemCount(): Int = notifications.size

    /**
     * 通知列表项的 ViewHolder。
     *
     * 持有 item_notification.xml 中各个 UI 控件的引用，
     * 负责将 [AppNotification] 数据填充到对应的视图控件上，
     * 包括根据通知类型设置不同的图标和颜色，以及未读状态的视觉区分。
     *
     * @property itemView 通知项根视图。
     */
    inner class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        /** 通知类型图标 */
        private val ivIcon: ImageView = itemView.findViewById(R.id.iv_notification_icon)
        /** 通知标题 */
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_notification_title)
        /** 通知内容摘要 */
        private val tvContent: TextView = itemView.findViewById(R.id.tv_notification_content)
        /** 通知时间 */
        private val tvTime: TextView = itemView.findViewById(R.id.tv_notification_time)
        /** 未读状态红点指示器 */
        private val viewDot: View = itemView.findViewById(R.id.view_unread_dot)

        /**
         * 将通知数据绑定到视图。
         *
         * 根据通知类型设置图标和着色颜色，填充标题、内容、时间文字，
         * 并根据已读/未读状态控制红点可见性和标题文字颜色。
         *
         * @param notification 要展示的通知数据对象。
         * @param position 通知在列表中的位置索引。
         */
        fun bind(notification: AppNotification, position: Int) {
            val context = itemView.context

            // 类型图标：根据通知类型字符串选择对应的图标资源
            val iconRes = when (notification.type) {
                "reminder" -> R.drawable.ic_notif_reminder
                "achievement" -> R.drawable.ic_notif_achievement
                "course" -> R.drawable.ic_notif_course
                "system" -> R.drawable.ic_notif_system
                else -> R.drawable.ic_notification_bell
            }
            ivIcon.setImageResource(iconRes)

            // 图标颜色：根据通知类型使用不同的品牌色进行着色
            val iconColor = when (notification.type) {
                "reminder" -> ContextCompat.getColor(context, R.color.brand_green_medium)
                "achievement" -> ContextCompat.getColor(context, R.color.accent_orange)
                "course" -> ContextCompat.getColor(context, R.color.brand_blue)
                "system" -> ContextCompat.getColor(context, R.color.text_secondary)
                else -> ContextCompat.getColor(context, R.color.icon_secondary)
            }
            ivIcon.setColorFilter(iconColor)

            // 文字内容：标题、内容摘要、时间
            tvTitle.text = notification.title
            tvContent.text = notification.content
            tvTime.text = notification.timeText

            // 未读红点：已读时隐藏，未读时显示
            viewDot.visibility = if (notification.isRead) View.GONE else View.VISIBLE

            // 已读样式：已读通知的标题使用次要文字颜色，未读使用主要文字颜色
            if (notification.isRead) {
                tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            } else {
                tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            }

            // 点击事件：将通知对象和位置索引通过回调传出
            itemView.setOnClickListener { onNotificationClick(notification, position) }
        }
    }
}
