package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * 课程卡片列表适配器 - 对应 item_course_card.xml 布局
 */
class CourseListAdapter(
    private val courses: List<TrainingCourse>,
    private val onCourseClick: (TrainingCourse) -> Unit = {}
) : RecyclerView.Adapter<CourseListAdapter.CourseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course_card, parent, false)
        return CourseViewHolder(view)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(courses[position])
    }

    override fun getItemCount(): Int = courses.size

    inner class CourseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_course_title)
        private val tvBadgeLevel: TextView = itemView.findViewById(R.id.tv_badge_level)
        private val tvDuration: TextView = itemView.findViewById(R.id.tv_duration)
        private val tvDescription: TextView = itemView.findViewById(R.id.tv_description)
        private val tvParticipants: TextView = itemView.findViewById(R.id.tv_participants)
        private val ivCourseImage: ImageView = itemView.findViewById(R.id.iv_course_image)

        fun bind(course: TrainingCourse) {
            val context = itemView.context

            // 课程标题
            tvTitle.text = course.title

            // 难度标签
            tvBadgeLevel.apply {
                val badgeRes = when (course.level) {
                    1 -> R.drawable.shape_bg_badge_l1
                    2 -> R.drawable.shape_bg_badge_l2
                    3 -> R.drawable.shape_bg_badge_l3
                    else -> R.drawable.shape_bg_badge_l1
                }
                background = context.getDrawable(badgeRes)
                text = when (course.level) {
                    1 -> context.getString(R.string.level_beginner)
                    2 -> context.getString(R.string.level_basic)
                    3 -> context.getString(R.string.level_advanced)
                    else -> context.getString(R.string.level_beginner)
                }
            }

            // 时长
            tvDuration.text = context.getString(R.string.unit_minute, course.durationMinutes)

            // 描述
            tvDescription.text = course.description

            // 参与人数 (格式化)
            tvParticipants.text = context.getString(
                R.string.participants_format,
                formatNumber(course.participants)
            )

            // 课程配图
            if (course.imageRes != 0) {
                ivCourseImage.setImageResource(course.imageRes)
                ivCourseImage.visibility = View.VISIBLE
            } else {
                ivCourseImage.visibility = View.GONE
            }

            // 卡片点击事件
            itemView.setOnClickListener { onCourseClick(course) }
        }

        /**
         * 格式化数字为带千分位分隔符的字符串
         */
        private fun formatNumber(number: Int): String {
            return String.format("%,d", number)
        }
    }
}
