package com.example.myapplication

/**
 * 训练记录数据模型 - 记录用户完成的训练
 */
data class TrainingRecord(
    /** 课程名称 */
    val title: String,
    /** 难度等级: 1=L1入门, 2=L2基础, 3=L3进阶 */
    val level: Int,
    /** 课程时长 (分钟) */
    val durationMinutes: Int,
    /** 消耗卡路里 (千卡) */
    val calories: Int,
    /** 完成日期 "2026-06-13" */
    val date: String,
    /** 所属分类索引 */
    val categoryIndex: Int
)
