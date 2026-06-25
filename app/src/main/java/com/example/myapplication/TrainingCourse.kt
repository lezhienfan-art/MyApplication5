package com.example.myapplication

/**
 * 训练课程数据模型 - 基于 list.svg 课程卡片内容
 */
data class TrainingCourse(
    /** 课程标题 */
    val title: String,
    /** 难度等级: 1=L1入门, 2=L2基础, 3=L3进阶 */
    val level: Int,
    /** 课程时长 (分钟) */
    val durationMinutes: Int,
    /** 消耗卡路里 (千卡) */
    val calories: Int,
    /** 课程描述 */
    val description: String,
    /** 参与人数 */
    val participants: Int,
    /** 所属分类索引 (0-7: 胸部/背部/肩部/手臂/核心/臀部/腿部/全身) */
    val categoryIndex: Int,
    /** 课程配图资源ID */
    val imageRes: Int = 0
)

/**
 * 分类数据模型 - 基于 list.svg 左侧分类栏
 */
data class CategoryItem(
    /** 分类名称 */
    val name: String,
    /** 分类副标题 */
    val subtitle: String,
    /** 是否选中 */
    val isSelected: Boolean = false,
    /** 分类索引 */
    val index: Int
)
