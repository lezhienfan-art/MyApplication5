package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * 我的收藏页面 Activity。
 *
 * 用于展示和管理用户收藏的训练课程，包含以下功能：
 * - **收藏列表展示**：通过 [RecyclerView] 展示所有已收藏的课程，
 *   每项显示课程标题、难度等级、时长和消耗热量等信息。
 * - **取消收藏**：列表中的每项提供取消收藏按钮，点击后从收藏列表移除并实时刷新。
 * - **课程详情跳转**：点击列表项跳转到 [TrainingDetailActivity] 查看课程详情。
 * - **空状态提示**：当收藏列表为空时，显示空状态视图引导用户去发现课程。
 *
 * 收藏状态由 [FavoriteManager] 管理，课程数据与 [TrainingListActivity] 的课程列表保持一致。
 *
 * 继承自 [BaseActivity]。
 *
 * @property rvFavorites 展示收藏列表的 RecyclerView
 * @property layoutEmpty 无收藏时显示的空状态布局容器
 * @property allCourses 全部课程数据列表，用于 [FavoriteManager] 筛选收藏项
 *
 * @see FavoriteManager 收藏管理器
 * @see FavoritesAdapter 收藏列表适配器
 * @see TrainingDetailActivity 课程详情页
 * @see TrainingCourse 课程数据类
 */
class FavoritesActivity : BaseActivity() {

    /** 收藏列表 RecyclerView */
    private lateinit var rvFavorites: RecyclerView
    /** 空状态布局容器 */
    private lateinit var layoutEmpty: LinearLayout
    /** 全部课程数据列表，供 [FavoriteManager] 查询 */
    private lateinit var allCourses: List<TrainingCourse>

    /**
     * Activity 创建生命周期回调。
     *
     * 执行流程：
     * 1. 启用边到边显示。
     * 2. 加载 `activity_favorites` 布局。
     * 3. 为顶部 header 设置系统栏内边距。
     * 4. 调用 [loadAllCourses] 加载全部课程数据。
     * 5. 调用 [initViews] 初始化 RecyclerView 和返回按钮。
     *
     * @param savedInstanceState Activity 重建时的状态数据
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorites)

        // 处理顶部状态栏内边距
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        allCourses = loadAllCourses()
        initViews()
    }

    /**
     * Activity 恢复生命周期回调。
     *
     * 每次页面重新可见时（例如从课程详情页返回后），刷新收藏列表。
     * 这确保如果用户在详情页中修改了收藏状态，返回列表后能立即反映最新状态。
     */
    override fun onResume() {
        super.onResume()
        // 从详情页返回时刷新列表（可能收藏状态变了）
        refreshList()
    }

    /**
     * 初始化视图组件。
     *
     * 绑定逻辑：
     * - **返回按钮** (`iv_back`)：关闭当前页面。
     * - 获取 RecyclerView 和空状态容器的引用。
     * - 为 RecyclerView 设置 [LinearLayoutManager]。
     */
    private fun initViews() {
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        rvFavorites = findViewById(R.id.rv_favorites)
        layoutEmpty = findViewById(R.id.layout_empty)
        rvFavorites.layoutManager = LinearLayoutManager(this)
    }

    /**
     * 从 [FavoriteManager] 获取当前收藏列表并刷新界面显示。
     *
     * 刷新逻辑：
     * - 通过 [FavoriteManager.getFavorites] 获取当前已收藏的课程列表。
     * - 如果列表为空：隐藏 RecyclerView，显示空状态视图。
     * - 如果列表非空：显示 RecyclerView，绑定 [FavoritesAdapter]。
     *
     * [FavoritesAdapter] 的回调处理：
     * - `onCourseClick`：点击课程项时，跳转到 [TrainingDetailActivity] 查看详情，
     *   通过 Intent 传递课程标题和等级。
     * - `onUnfavorite`：点击取消收藏时，调用 [FavoriteManager.removeFavorite] 移除，
     *   从列表中删除该项并通知适配器更新；如果移除后列表为空，切换到空状态视图。
     */
    private fun refreshList() {
        val favorites = FavoriteManager.getFavorites(this, allCourses).toMutableList()

        if (favorites.isEmpty()) {
            // 无收藏，显示空状态
            rvFavorites.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        } else {
            // 有收藏，显示列表
            rvFavorites.visibility = View.VISIBLE
            layoutEmpty.visibility = View.GONE

            rvFavorites.adapter = FavoritesAdapter(
                courses = favorites,
                onCourseClick = { course ->
                    // 跳转到课程详情页
                    val intent = Intent(this, TrainingDetailActivity::class.java)
                    intent.putExtra("course_title", course.title)
                    intent.putExtra("course_level", course.level)
                    startActivity(intent)
                },
                onUnfavorite = { course, position ->
                    // 取消收藏：从 FavoriteManager 中移除
                    FavoriteManager.removeFavorite(this, course)
                    // 从当前列表中移除该项
                    favorites.removeAt(position)
                    rvFavorites.adapter?.notifyItemRemoved(position)
                    Toast.makeText(this, getString(R.string.favorites_removed), Toast.LENGTH_SHORT).show()

                    // 列表为空时切换到空状态视图
                    if (favorites.isEmpty()) {
                        rvFavorites.visibility = View.GONE
                        layoutEmpty.visibility = View.VISIBLE
                    }
                }
            )
        }
    }

    /**
     * 加载全部训练课程数据。
     *
     * 课程数据覆盖 8 个训练类别（胸部、背部、肩部、手臂、核心、臀部、腿部、全身），
     * 每个类别包含 3 个难度等级的课程（初级/中级/高级）。
     *
     * 该数据与 [TrainingListActivity] 中的课程列表保持完全一致。
     *
     * @return 包含 24 门课程的不可变列表，每门课程为一个 [TrainingCourse] 对象
     */
    private fun loadAllCourses(): List<TrainingCourse> = listOf(
        // 胸部 (categoryIndex = 0)
        TrainingCourse("胸肌塑形训练", 1, 20, 120, "针对胸大肌的塑形训练，提升上半身线条。", 98765, 0),
        TrainingCourse("胸部力量提升", 2, 25, 150, "进阶胸部训练，增强胸肌力量和耐力。", 45678, 0),
        TrainingCourse("胸部线条雕刻", 3, 30, 180, "高强度胸部训练，雕刻完美胸肌线条。", 23456, 0),
        // 背部 (categoryIndex = 1)
        TrainingCourse("背部力量进阶", 2, 25, 180, "强化背部肌群，改善体态，提升背部力量。", 76543, 1),
        TrainingCourse("背部塑形训练", 1, 20, 120, "针对背部肌群的塑形训练，打造完美背部曲线。", 54321, 1),
        TrainingCourse("引体向上专项", 3, 30, 200, "引体向上专项训练，提升背部力量和肌肉维度。", 34567, 1),
        // 肩部 (categoryIndex = 2)
        TrainingCourse("肩部塑形训练", 1, 18, 100, "激活三角肌，塑造立体肩部线条。", 64321, 2),
        TrainingCourse("肩部力量提升", 2, 22, 130, "增强肩部力量，提升上肢推举能力。", 43210, 2),
        TrainingCourse("肩部稳定性训练", 1, 15, 80, "提升肩部稳定性，预防肩部损伤。", 21098, 2),
        // 手臂 (categoryIndex = 3)
        TrainingCourse("手臂塑形训练", 1, 15, 80, "针对肱二头肌和肱三头肌的塑形训练。", 56789, 3),
        TrainingCourse("手臂力量提升", 2, 20, 110, "增强手臂力量，提升上肢整体力量。", 34567, 3),
        TrainingCourse("手臂线条雕刻", 3, 25, 140, "高强度手臂训练，雕刻完美手臂线条。", 12345, 3),
        // 核心 (categoryIndex = 4)
        TrainingCourse("核心强化训练", 2, 15, 90, "强化腹肌与核心，提升身体稳定性。", 88234, 4),
        TrainingCourse("腹肌塑形训练", 1, 12, 70, "针对腹直肌的塑形训练，打造六块腹肌。", 67890, 4),
        TrainingCourse("核心稳定性训练", 2, 18, 100, "提升核心稳定性，改善身体控制能力。", 45678, 4),
        // 臀部 (categoryIndex = 5)
        TrainingCourse("臀部塑形训练", 1, 20, 120, "针对臀大肌的塑形训练，打造完美臀部曲线。", 78901, 5),
        TrainingCourse("臀部力量提升", 2, 25, 150, "增强臀部力量，提升下肢推蹬能力。", 56789, 5),
        TrainingCourse("臀腿综合训练", 3, 30, 180, "臀腿综合训练，提升下肢整体力量和形态。", 34567, 5),
        // 腿部 (categoryIndex = 6)
        TrainingCourse("腿部力量训练", 2, 25, 180, "强化腿部肌群，提升下肢力量和耐力。", 67890, 6),
        TrainingCourse("腿部塑形训练", 1, 20, 120, "针对腿部肌群的塑形训练，打造完美腿部线条。", 45678, 6),
        TrainingCourse("腿部爆发力训练", 3, 30, 200, "高强度腿部训练，提升爆发力和弹跳力。", 23456, 6),
        // 全身 (categoryIndex = 7)
        TrainingCourse("全身燃脂训练", 3, 30, 250, "高强度全身燃脂，提升心肺与肌肉耐力。", 112654, 7),
        TrainingCourse("全身塑形训练", 2, 25, 180, "全身综合塑形训练，均衡发展各部位肌肉。", 89012, 7),
        TrainingCourse("全身力量训练", 1, 20, 140, "全身基础力量训练，适合初学者入门。", 67890, 7),
    )
}
