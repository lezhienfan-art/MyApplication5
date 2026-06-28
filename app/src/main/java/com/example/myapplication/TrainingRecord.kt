package com.example.myapplication

/**
 * 训练记录数据模型 —— 记录用户已完成的训练。
 *
 * 该数据类用于持久化存储和展示用户的训练历史。
 * 每条记录对应一次已完成的课程训练，包含课程快照信息
 * 和完成日期。
 *
 * 典型用途：
 *   1. 在"训练记录"/"历史"页面以列表形式展示用户的历史训练。
 *   2. 用于统计面板计算累计训练次数、总时长、总消耗等指标。
 *   3. 与 [TrainingCourse] 数据类的主要区别在于多了 [date] 字段，
 *      并且剔除了描述、参与人数等展示类字段，更适合存储。
 */
data class TrainingRecord(
    /**
     * 课程名称。
     * 直接拷贝自完成时对应 [TrainingCourse.title] 的快照值。
     */
    val title: String,

    /**
     * 难度等级。
     * 取值约定与 [TrainingCourse.level] 一致：
     *   1 = L1 入门
     *   2 = L2 基础
     *   3 = L3 进阶
     */
    val level: Int,

    /**
     * 课程时长，单位为分钟。
     * 记录该课程的实际设定时长（拷贝自 [TrainingCourse.durationMinutes]）。
     */
    val durationMinutes: Int,

    /**
     * 消耗卡路里，单位为千卡 (kcal)。
     * 记录该课程预计消耗的热量（拷贝自 [TrainingCourse.calories]）。
     */
    val calories: Int,

    /**
     * 完成日期，格式为 "M月d日"。
     * 示例: "6月13日"。
     * 使用字符串存储以便于序列化和 UI 直接展示。
     */
    val date: String,

    /**
     * 所属分类索引。
     * 取值约定与 [TrainingCourse.categoryIndex] 一致 (0-7)，
     * 用于按分类筛选和统计训练记录。
     */
    val categoryIndex: Int
)
