package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

/**
 * 训练历史记录列表适配器。
 *
 * 用于在 RecyclerView 中展示用户的训练历史记录列表。
 * 每条记录显示课程名称、难度等级标签、完成日期、训练时长和消耗热量。
 * 该适配器为只读展示，不支持点击交互。
 *
 * @property records 训练记录数据列表，由外部传入，不可变
 */
class TrainingHistoryAdapter(
    private val records: List<TrainingRecord>
) : RecyclerView.Adapter<TrainingHistoryAdapter.RecordViewHolder>() {

    /**
     * 创建 ViewHolder，加载 item_training_history 布局。
     *
     * @param parent 父级 ViewGroup，用于 LayoutInflater。
     * @param viewType 视图类型（本适配器未使用多类型）。
     * @return 初始化好的 [RecordViewHolder] 实例。
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_training_history, parent, false)
        return RecordViewHolder(view)
    }

    /**
     * 将指定位置的训练记录数据绑定到 ViewHolder。
     *
     * @param holder 要绑定的 [RecordViewHolder]。
     * @param position 数据在列表中的索引位置。
     */
    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        holder.bind(records[position])
    }

    /**
     * 返回训练记录列表项总数。
     *
     * @return [records] 列表的大小。
     */
    override fun getItemCount(): Int = records.size

    /**
     * 训练历史记录的 ViewHolder。
     *
     * 持有 item_training_history.xml 中各个 UI 控件的引用，
     * 负责将 [TrainingRecord] 数据填充到对应的视图控件上。
     *
     * @property itemView 记录项根视图。
     */
    inner class RecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        /** 课程名称 */
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_record_title)
        /** 难度等级标签 */
        private val tvBadge: TextView = itemView.findViewById(R.id.tv_record_badge)
        /** 完成日期 */
        private val tvDate: TextView = itemView.findViewById(R.id.tv_record_date)
        /** 训练时长 */
        private val tvDuration: TextView = itemView.findViewById(R.id.tv_record_duration)
        /** 消耗热量 */
        private val tvCalories: TextView = itemView.findViewById(R.id.tv_record_calories)

        /**
         * 将训练记录数据绑定到视图。
         *
         * 依次设置课程名称、难度标签（背景 + 文字）、日期、
         * 训练时长和消耗热量的显示内容。
         *
         * @param record 要展示的训练记录数据对象。
         */
        fun bind(record: TrainingRecord) {
            val context = itemView.context

            // 课程名称
            tvTitle.text = record.title

            // 难度标签：根据 level 值选择对应的背景 drawable 和文字资源
            tvBadge.apply {
                val badgeRes = when (record.level) {
                    1 -> R.drawable.shape_bg_badge_l1
                    2 -> R.drawable.shape_bg_badge_l2
                    3 -> R.drawable.shape_bg_badge_l3
                    else -> R.drawable.shape_bg_badge_l1
                }
                background = context.getDrawable(badgeRes)
                text = when (record.level) {
                    1 -> context.getString(R.string.level_beginner)
                    2 -> context.getString(R.string.level_basic)
                    3 -> context.getString(R.string.level_advanced)
                    else -> context.getString(R.string.level_beginner)
                }
            }

            // 日期
            tvDate.text = record.date

            // 训练时长：使用字符串资源格式化
            tvDuration.text = context.getString(R.string.history_duration_format, record.durationMinutes)

            // 消耗热量：使用字符串资源格式化
            tvCalories.text = context.getString(R.string.history_calories_format, record.calories)
        }
    }
}
