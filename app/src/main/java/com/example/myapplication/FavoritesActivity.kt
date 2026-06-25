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
 * 我的收藏页面
 *
 * 功能:
 * - 展示用户收藏的课程列表
 * - 支持取消收藏
 * - 点击跳转到课程详情
 */
class FavoritesActivity : BaseActivity() {

    private lateinit var rvFavorites: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var allCourses: List<TrainingCourse>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favorites)

        // 处理顶部状态栏
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        allCourses = loadAllCourses()
        initViews()
    }

    override fun onResume() {
        super.onResume()
        // 从详情页返回时刷新列表（可能收藏状态变了）
        refreshList()
    }

    /**
     * 初始化视图
     */
    private fun initViews() {
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        rvFavorites = findViewById(R.id.rv_favorites)
        layoutEmpty = findViewById(R.id.layout_empty)
        rvFavorites.layoutManager = LinearLayoutManager(this)
    }

    /**
     * 刷新收藏列表
     */
    private fun refreshList() {
        val favorites = FavoriteManager.getFavorites(this, allCourses).toMutableList()

        if (favorites.isEmpty()) {
            rvFavorites.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        } else {
            rvFavorites.visibility = View.VISIBLE
            layoutEmpty.visibility = View.GONE

            rvFavorites.adapter = FavoritesAdapter(
                courses = favorites,
                onCourseClick = { course ->
                    val intent = Intent(this, TrainingDetailActivity::class.java)
                    intent.putExtra("course_title", course.title)
                    intent.putExtra("course_level", course.level)
                    startActivity(intent)
                },
                onUnfavorite = { course, position ->
                    FavoriteManager.removeFavorite(this, course)
                    favorites.removeAt(position)
                    rvFavorites.adapter?.notifyItemRemoved(position)
                    Toast.makeText(this, getString(R.string.favorites_removed), Toast.LENGTH_SHORT).show()

                    // 列表为空时显示空状态
                    if (favorites.isEmpty()) {
                        rvFavorites.visibility = View.GONE
                        layoutEmpty.visibility = View.VISIBLE
                    }
                }
            )
        }
    }

    /**
     * 加载全部课程数据（与 TrainingListActivity 一致）
     */
    private fun loadAllCourses(): List<TrainingCourse> = listOf(
        // 胸部
        TrainingCourse("胸肌塑形训练", 1, 20, 120, "针对胸大肌的塑形训练，提升上半身线条。", 98765, 0),
        TrainingCourse("胸部力量提升", 2, 25, 150, "进阶胸部训练，增强胸肌力量和耐力。", 45678, 0),
        TrainingCourse("胸部线条雕刻", 3, 30, 180, "高强度胸部训练，雕刻完美胸肌线条。", 23456, 0),
        // 背部
        TrainingCourse("背部力量进阶", 2, 25, 180, "强化背部肌群，改善体态，提升背部力量。", 76543, 1),
        TrainingCourse("背部塑形训练", 1, 20, 120, "针对背部肌群的塑形训练，打造完美背部曲线。", 54321, 1),
        TrainingCourse("引体向上专项", 3, 30, 200, "引体向上专项训练，提升背部力量和肌肉维度。", 34567, 1),
        // 肩部
        TrainingCourse("肩部塑形训练", 1, 18, 100, "激活三角肌，塑造立体肩部线条。", 64321, 2),
        TrainingCourse("肩部力量提升", 2, 22, 130, "增强肩部力量，提升上肢推举能力。", 43210, 2),
        TrainingCourse("肩部稳定性训练", 1, 15, 80, "提升肩部稳定性，预防肩部损伤。", 21098, 2),
        // 手臂
        TrainingCourse("手臂塑形训练", 1, 15, 80, "针对肱二头肌和肱三头肌的塑形训练。", 56789, 3),
        TrainingCourse("手臂力量提升", 2, 20, 110, "增强手臂力量，提升上肢整体力量。", 34567, 3),
        TrainingCourse("手臂线条雕刻", 3, 25, 140, "高强度手臂训练，雕刻完美手臂线条。", 12345, 3),
        // 核心
        TrainingCourse("核心强化训练", 2, 15, 90, "强化腹肌与核心，提升身体稳定性。", 88234, 4),
        TrainingCourse("腹肌塑形训练", 1, 12, 70, "针对腹直肌的塑形训练，打造六块腹肌。", 67890, 4),
        TrainingCourse("核心稳定性训练", 2, 18, 100, "提升核心稳定性，改善身体控制能力。", 45678, 4),
        // 臀部
        TrainingCourse("臀部塑形训练", 1, 20, 120, "针对臀大肌的塑形训练，打造完美臀部曲线。", 78901, 5),
        TrainingCourse("臀部力量提升", 2, 25, 150, "增强臀部力量，提升下肢推蹬能力。", 56789, 5),
        TrainingCourse("臀腿综合训练", 3, 30, 180, "臀腿综合训练，提升下肢整体力量和形态。", 34567, 5),
        // 腿部
        TrainingCourse("腿部力量训练", 2, 25, 180, "强化腿部肌群，提升下肢力量和耐力。", 67890, 6),
        TrainingCourse("腿部塑形训练", 1, 20, 120, "针对腿部肌群的塑形训练，打造完美腿部线条。", 45678, 6),
        TrainingCourse("腿部爆发力训练", 3, 30, 200, "高强度腿部训练，提升爆发力和弹跳力。", 23456, 6),
        // 全身
        TrainingCourse("全身燃脂训练", 3, 30, 250, "高强度全身燃脂，提升心肺与肌肉耐力。", 112654, 7),
        TrainingCourse("全身塑形训练", 2, 25, 180, "全身综合塑形训练，均衡发展各部位肌肉。", 89012, 7),
        TrainingCourse("全身力量训练", 1, 20, 140, "全身基础力量训练，适合初学者入门。", 67890, 7),
    )
}
