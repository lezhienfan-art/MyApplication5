package com.example.myapplication

/**
 * 通知数据模型
 */
data class AppNotification(
    /** 通知ID */
    val id: Int,
    /** 通知类型: reminder=训练提醒, achievement=成就达成, course=课程更新, system=系统通知 */
    val type: String,
    /** 通知标题 */
    val title: String,
    /** 通知内容 */
    val content: String,
    /** 时间描述 "刚刚" / "5分钟前" / "2小时前" */
    val timeText: String,
    /** 是否已读 */
    var isRead: Boolean = false
)
