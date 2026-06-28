package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * 收藏课程列表适配器。
 *
 * 用于在 RecyclerView 中展示用户已收藏的训练课程列表。
 * 每项显示课程标题、难度等级、描述、时长、分类信息，
 * 支持点击跳转课程详情以及取消收藏操作。
 * 当用户取消收藏后，数据项可通过回调从列表中移除。
 *
 * @property courses 收藏的课程数据列表，可变（用于移除已取消收藏的项）
 * @property onCourseClick 课程项点击回调，参数为被点击的 [TrainingCourse] 对象
 * @property onUnfavorite 取消收藏回调，参数为被取消的 [TrainingCourse] 及其在列表中的位置索引
 */
class FavoritesAdapter(
    private var courses: MutableList<TrainingCourse>,
    private val onCourseClick: (TrainingCourse) -> Unit,
    private val onUnfavorite: (TrainingCourse, Int) -> Unit
) : RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder>() {

    /** 分类名称映射表，索引对应 [TrainingCourse.categoryIndex] */
    private val categoryNames = arrayOf("胸部", "背部", "肩部", "手臂", "核心", "臀部", "腿部", "全身")

    /**
     * 创建 ViewHolder，加载 item_favorite_course 布局。
     *
     * @param parent 父级 ViewGroup，用于 LayoutInflater。
     * @param viewType 视图类型（本适配器未使用多类型）。
     * @return 初始化好的 [FavoriteViewHolder] 实例。
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_course, parent, false)
        return FavoriteViewHolder(view)
    }

    /**
     * 将指定位置的收藏课程数据绑定到 ViewHolder，同时传入位置索引以备取消收藏时使用。
     *
     * @param holder 要绑定的 [FavoriteViewHolder]。
     * @param position 数据在列表中的索引位置。
     */
    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        holder.bind(courses[position], position)
    }

    /**
     * 返回收藏课程列表项总数。
     *
     * @return [courses] 列表的大小。
     */
    override fun getItemCount(): Int = courses.size

    /**
     * 收藏课程的 ViewHolder。
     *
     * 持有 item_favorite_course.xml 中各个 UI 控件的引用，
     * 负责将 [TrainingCourse] 数据填充到对应的视图控件上，
     * 并设置点击跳转和取消收藏的交互。
     *
     * @property itemView 收藏项根视图。
     */
    inner class FavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        /** 课程标题 */
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_course_title)
        /** 难度等级标签 */
        private val tvBadge: TextView = itemView.findViewById(R.id.tv_badge_level)
        /** 课程描述 */
        private val tvDescription: TextView = itemView.findViewById(R.id.tv_description)
        /** 课程时长 */
        private val tvDuration: TextView = itemView.findViewById(R.id.tv_duration)
        /** 课程分类名称 */
        private val tvCategory: TextView = itemView.findViewById(R.id.tv_category)
        /** 取消收藏按钮 */
        private val ivUnfavorite: ImageView = itemView.findViewById(R.id.iv_unfavorite)

        /**
         * 将收藏课程数据绑定到视图。
         *
         * 设置课程的标题、难度标签、描述、时长和分类信息，
         * 同时为整个 item 设置点击跳转事件，为取消收藏按钮设置移除回调。
         *
         * @param course 要展示的课程数据对象。
         * @param position 课程在列表中的位置索引，用于取消收藏时定位移除项。
         */
        fun bind(course: TrainingCourse, position: Int) {
            val context = itemView.context

            tvTitle.text = course.title

            // 难度标签：根据 level 值选择对应的背景 drawable 和文字资源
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
            // 分类名称：通过索引从映射表中获取，越界时默认为 "全身"
            tvCategory.text = categoryNames.getOrElse(course.categoryIndex) { "全身" }

            // 点击整个 item 跳转到课程详情页
            itemView.setOnClickListener { onCourseClick(course) }

            // 点击取消收藏按钮，将课程和位置传出，由外部处理移除逻辑
            ivUnfavorite.setOnClickListener { onUnfavorite(course, position) }
        }
    }
}
