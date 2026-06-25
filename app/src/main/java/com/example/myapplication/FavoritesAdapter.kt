package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * 收藏课程列表适配器
 */
class FavoritesAdapter(
    private var courses: MutableList<TrainingCourse>,
    private val onCourseClick: (TrainingCourse) -> Unit,
    private val onUnfavorite: (TrainingCourse, Int) -> Unit
) : RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder>() {

    /** 分类名称映射 */
    private val categoryNames = arrayOf("胸部", "背部", "肩部", "手臂", "核心", "臀部", "腿部", "全身")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_course, parent, false)
        return FavoriteViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        holder.bind(courses[position], position)
    }

    override fun getItemCount(): Int = courses.size

    inner class FavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_course_title)
        private val tvBadge: TextView = itemView.findViewById(R.id.tv_badge_level)
        private val tvDescription: TextView = itemView.findViewById(R.id.tv_description)
        private val tvDuration: TextView = itemView.findViewById(R.id.tv_duration)
        private val tvCategory: TextView = itemView.findViewById(R.id.tv_category)
        private val ivUnfavorite: ImageView = itemView.findViewById(R.id.iv_unfavorite)

        fun bind(course: TrainingCourse, position: Int) {
            val context = itemView.context

            tvTitle.text = course.title

            // 难度标签
            tvBadge.apply {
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

            tvDescription.text = course.description
            tvDuration.text = context.getString(R.string.history_duration_format, course.durationMinutes)
            tvCategory.text = categoryNames.getOrElse(course.categoryIndex) { "全身" }

            // 点击跳转详情
            itemView.setOnClickListener { onCourseClick(course) }

            // 取消收藏
            ivUnfavorite.setOnClickListener { onUnfavorite(course, position) }
        }
    }
}
