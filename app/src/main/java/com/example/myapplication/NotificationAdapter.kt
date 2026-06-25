package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

/**
 * 通知列表适配器
 */
class NotificationAdapter(
    private val notifications: List<AppNotification>,
    private val onNotificationClick: (AppNotification, Int) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(notifications[position], position)
    }

    override fun getItemCount(): Int = notifications.size

    inner class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivIcon: ImageView = itemView.findViewById(R.id.iv_notification_icon)
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_notification_title)
        private val tvContent: TextView = itemView.findViewById(R.id.tv_notification_content)
        private val tvTime: TextView = itemView.findViewById(R.id.tv_notification_time)
        private val viewDot: View = itemView.findViewById(R.id.view_unread_dot)

        fun bind(notification: AppNotification, position: Int) {
            val context = itemView.context

            // 类型图标
            val iconRes = when (notification.type) {
                "reminder" -> R.drawable.ic_notif_reminder
                "achievement" -> R.drawable.ic_notif_achievement
                "course" -> R.drawable.ic_notif_course
                "system" -> R.drawable.ic_notif_system
                else -> R.drawable.ic_notification_bell
            }
            ivIcon.setImageResource(iconRes)

            // 图标颜色
            val iconColor = when (notification.type) {
                "reminder" -> ContextCompat.getColor(context, R.color.brand_green_medium)
                "achievement" -> ContextCompat.getColor(context, R.color.accent_orange)
                "course" -> ContextCompat.getColor(context, R.color.brand_blue)
                "system" -> ContextCompat.getColor(context, R.color.text_secondary)
                else -> ContextCompat.getColor(context, R.color.icon_secondary)
            }
            ivIcon.setColorFilter(iconColor)

            // 文字内容
            tvTitle.text = notification.title
            tvContent.text = notification.content
            tvTime.text = notification.timeText

            // 未读红点
            viewDot.visibility = if (notification.isRead) View.GONE else View.VISIBLE

            // 已读样式
            if (notification.isRead) {
                tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            } else {
                tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            }

            // 点击事件
            itemView.setOnClickListener { onNotificationClick(notification, position) }
        }
    }
}
