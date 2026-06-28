package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * 课程卡片列表适配器 —— 对应 item_course_card.xml 布局。
 *
 * 用于在 RecyclerView 中以卡片形式展示训练课程列表。
 * 每张卡片展示课程的基本信息（标题、难度、时长、描述、参与人数、配图），
 * 并支持点击跳转到课程详情页。
 *
 * @property courses 待展示的课程数据列表，由外部传入，不可变
 * @property onCourseClick 课程卡片点击回调，参数为被点击的 [TrainingCourse] 对象，默认无操作
 */
class CourseListAdapter(
    private val courses: List<TrainingCourse>,
    private val onCourseClick: (TrainingCourse) -> Unit = {}
) : RecyclerView.Adapter<CourseListAdapter.CourseViewHolder>() {

    /**
     * 创建 ViewHolder，加载 item_course_card 布局。
     *
     * @param parent 父级 ViewGroup，用于 LayoutInflater。
     * @param viewType 视图类型（本适配器未使用多类型）。
     * @return 初始化好的 [CourseViewHolder] 实例。
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course_card, parent, false)
        return CourseViewHolder(view)
    }

    /**
     * 将指定位置的数据绑定到 ViewHolder。
     *
     * @param holder 要绑定的 [CourseViewHolder]。
     * @param position 数据在列表中的索引位置。
     */
    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(courses[position])
    }

    /**
     * 返回列表项总数。
     *
     * @return [courses] 列表的大小。
     */
    override fun getItemCount(): Int = courses.size

    /**
     * 课程卡片的 ViewHolder。
     *
     * 持有 item_course_card.xml 中各个 UI 控件的引用，
     * 负责将 [TrainingCourse] 数据填充到对应的视图控件上。
     *
     * @property itemView 卡片根视图。
     */
    inner class CourseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        /** 课程标题 */
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_course_title)
        /** 难度等级标签 */
        private val tvBadgeLevel: TextView = itemView.findViewById(R.id.tv_badge_level)
        /** 课程时长 */
        private val tvDuration: TextView = itemView.findViewById(R.id.tv_duration)
        /** 课程描述 */
        private val tvDescription: TextView = itemView.findViewById(R.id.tv_description)
        /** 参与人数 */
        private val tvParticipants: TextView = itemView.findViewById(R.id.tv_participants)
        /** 课程封面图片 */
        private val ivCourseImage: ImageView = itemView.findViewById(R.id.iv_course_image)

        /**
         * 将课程数据绑定到视图。
         *
         * @param course 要展示的课程数据对象。
         */
        fun bind(course: TrainingCourse) {
            val context = itemView.context

            // 课程标题
            tvTitle.text = course.title

            // 难度标签：根据 level 值设置背景 drawable 和文字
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

            // 时长：格式化为 "X 分钟"
            tvDuration.text = context.getString(R.string.unit_minute, course.durationMinutes)

            // 描述
            tvDescription.text = course.description

            // 参与人数：使用千分位格式显示
            tvParticipants.text = context.getString(
                R.string.participants_format,
                formatNumber(course.participants)
            )

            // 课程配图：有图片资源则显示，否则隐藏 ImageView
            if (course.imageRes != 0) {
                ivCourseImage.setImageResource(course.imageRes)
                ivCourseImage.visibility = View.VISIBLE
            } else {
                ivCourseImage.visibility = View.GONE
            }

            // 卡片点击事件：将完整课程数据通过回调传出
            itemView.setOnClickListener { onCourseClick(course) }
        }

        /**
         * 格式化数字为带千分位分隔符的字符串。
         *
         * 例如：`12345` → `"12,345"`。
         *
         * @param number 原始整数。
         * @return 格式化后的字符串，每三位用逗号分隔。
         */
        private fun formatNumber(number: Int): String {
            return String.format("%,d", number)
        }
    }
}
