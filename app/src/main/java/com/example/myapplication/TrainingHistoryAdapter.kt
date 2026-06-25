package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

/**
 * 训练历史记录列表适配器
 */
class TrainingHistoryAdapter(
    private val records: List<TrainingRecord>
) : RecyclerView.Adapter<TrainingHistoryAdapter.RecordViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_training_history, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        holder.bind(records[position])
    }

    override fun getItemCount(): Int = records.size

    inner class RecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_record_title)
        private val tvBadge: TextView = itemView.findViewById(R.id.tv_record_badge)
        private val tvDate: TextView = itemView.findViewById(R.id.tv_record_date)
        private val tvDuration: TextView = itemView.findViewById(R.id.tv_record_duration)
        private val tvCalories: TextView = itemView.findViewById(R.id.tv_record_calories)

        fun bind(record: TrainingRecord) {
            val context = itemView.context

            // 课程名称
            tvTitle.text = record.title

            // 难度标签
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

            // 时长
            tvDuration.text = context.getString(R.string.history_duration_format, record.durationMinutes)

            // 热量
            tvCalories.text = context.getString(R.string.history_calories_format, record.calories)
        }
    }
}
