package com.example.myapplication

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * 训练课程列表页 - 基于 aim/list.svg 设计稿
 *
 * 页面结构:
 * - 顶部导航栏: 返回按钮 + 标题 + 搜索栏 + 筛选按钮
 * - 左侧分类栏: 8个身体部位分类
 * - 右侧内容区: 筛选芯片 + 课程卡片列表
 */
class TrainingListActivity : BaseActivity() {

    private lateinit var rvCourseList: RecyclerView
    private lateinit var layoutCategories: android.widget.LinearLayout
    private lateinit var scrollCategories: View
    private lateinit var courseAdapter: CourseListAdapter
    private lateinit var etSearch: EditText
    private lateinit var ivClearSearch: ImageView

    /** 搜索关键词 */
    private var searchQuery = ""

    /** 所有课程数据 */
    private val allCourses = mutableListOf<TrainingCourse>()

    /** 分类列表数据 */
    private val categories = mutableListOf<CategoryItem>()

    /** 当前选中的分类索引 */
    private var selectedCategoryIndex = 0

    /** 分类图标映射 */
    private val categoryIcons = mapOf(
        0 to R.drawable.ic_category_chest,      // 胸部
        1 to R.drawable.ic_category_back,       // 背部
        2 to R.drawable.ic_category_shoulder,   // 肩部
        3 to R.drawable.ic_category_arm,        // 手臂
        4 to R.drawable.ic_category_core,       // 核心
        5 to R.drawable.ic_category_glute,      // 臀部
        6 to R.drawable.ic_category_leg,        // 腿部
        7 to R.drawable.ic_category_full_body   // 全身
    )

    /** 排序方式 */
    enum class SortType {
        DEFAULT,    // 默认排序
        BY_LEVEL,   // 按难度排序
        BY_DURATION // 按时长排序
    }

    /** 难度筛选 */
    enum class DifficultyFilter {
        ALL,    // 全部难度
        L1,     // 入门
        L2,     // 基础
        L3      // 进阶
    }

    /** 当前排序方式 */
    private var currentSortType = SortType.DEFAULT

    /** 当前难度筛选 */
    private var currentDifficultyFilter = DifficultyFilter.ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_training_list)

        // 处理顶部栏边距
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_top_bar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                v.paddingLeft,
                systemBars.top,
                v.paddingRight,
                v.paddingBottom
            )
            insets
        }

        // 获取从主页传递的分类信息
        val categoryName = intent.getStringExtra("category_name")
        val categoryIndex = intent.getIntExtra("category_index", 0)

        initData()
        initViews()

        // 如果有指定分类，选中该分类
        if (categoryName != null) {
            selectCategory(categoryIndex)
        }
    }

    /**
     * 初始化示例数据 - 基于 list.svg 中的课程内容
     */
    private fun initData() {
        // 分类列表
        categories.clear()
        categories.addAll(listOf(
            CategoryItem(getString(R.string.category_chest), getString(R.string.category_chest_sub), true, 0),
            CategoryItem(getString(R.string.category_back), getString(R.string.category_back_sub), false, 1),
            CategoryItem(getString(R.string.category_shoulder), getString(R.string.category_shoulder_sub), false, 2),
            CategoryItem(getString(R.string.category_arm), getString(R.string.category_arm_sub), false, 3),
            CategoryItem(getString(R.string.category_core), getString(R.string.category_core_sub), false, 4),
            CategoryItem(getString(R.string.category_glute), getString(R.string.category_glute_sub), false, 5),
            CategoryItem(getString(R.string.category_leg), getString(R.string.category_leg_sub), false, 6),
            CategoryItem(getString(R.string.category_full_body), getString(R.string.category_full_body_sub), false, 7)
        ))

        // 课程列表 - 每个分类3个课程
        allCourses.clear()
        allCourses.addAll(listOf(
            // ===== 胸部 (categoryIndex = 0) =====
            TrainingCourse(
                title = "胸肌塑形训练",
                level = 1,
                durationMinutes = 20,
                calories = 120,
                description = "针对胸大肌的塑形训练，提升上半身线条。",
                participants = 98765,
                categoryIndex = 0,
                imageRes = R.drawable.img_chest_1
            ),
            TrainingCourse(
                title = "胸部力量提升",
                level = 2,
                durationMinutes = 25,
                calories = 150,
                description = "进阶胸部训练，增强胸肌力量和耐力。",
                participants = 45678,
                categoryIndex = 0,
                imageRes = R.drawable.img_chest_2
            ),
            TrainingCourse(
                title = "胸部线条雕刻",
                level = 3,
                durationMinutes = 30,
                calories = 180,
                description = "高强度胸部训练，雕刻完美胸肌线条。",
                participants = 23456,
                categoryIndex = 0,
                imageRes = R.drawable.img_chest_3
            ),

            // ===== 背部 (categoryIndex = 1) =====
            TrainingCourse(
                title = "背部力量进阶",
                level = 2,
                durationMinutes = 25,
                calories = 180,
                description = "强化背部肌群，改善体态，提升背部力量。",
                participants = 76543,
                categoryIndex = 1,
                imageRes = R.drawable.img_back_1
            ),
            TrainingCourse(
                title = "背部塑形训练",
                level = 1,
                durationMinutes = 20,
                calories = 120,
                description = "针对背部肌群的塑形训练，打造完美背部曲线。",
                participants = 54321,
                categoryIndex = 1,
                imageRes = R.drawable.img_back_2
            ),
            TrainingCourse(
                title = "引体向上专项",
                level = 3,
                durationMinutes = 30,
                calories = 200,
                description = "引体向上专项训练，提升背部力量和肌肉维度。",
                participants = 34567,
                categoryIndex = 1,
                imageRes = R.drawable.img_back_3
            ),

            // ===== 肩部 (categoryIndex = 2) =====
            TrainingCourse(
                title = "肩部塑形训练",
                level = 1,
                durationMinutes = 18,
                calories = 100,
                description = "激活三角肌，塑造立体肩部线条。",
                participants = 64321,
                categoryIndex = 2,
                imageRes = R.drawable.img_shoulder_1
            ),
            TrainingCourse(
                title = "肩部力量提升",
                level = 2,
                durationMinutes = 22,
                calories = 130,
                description = "增强肩部力量，提升上肢推举能力。",
                participants = 43210,
                categoryIndex = 2,
                imageRes = R.drawable.img_shoulder_2
            ),
            TrainingCourse(
                title = "肩部稳定性训练",
                level = 1,
                durationMinutes = 15,
                calories = 80,
                description = "提升肩部稳定性，预防肩部损伤。",
                participants = 21098,
                categoryIndex = 2,
                imageRes = R.drawable.img_shoulder_3
            ),

            // ===== 手臂 (categoryIndex = 3) =====
            TrainingCourse(
                title = "手臂塑形训练",
                level = 1,
                durationMinutes = 15,
                calories = 80,
                description = "针对肱二头肌和肱三头肌的塑形训练。",
                participants = 56789,
                categoryIndex = 3,
                imageRes = R.drawable.img_arm_1
            ),
            TrainingCourse(
                title = "手臂力量提升",
                level = 2,
                durationMinutes = 20,
                calories = 110,
                description = "增强手臂力量，提升上肢整体力量。",
                participants = 34567,
                categoryIndex = 3,
                imageRes = R.drawable.img_arm_2
            ),
            TrainingCourse(
                title = "手臂线条雕刻",
                level = 3,
                durationMinutes = 25,
                calories = 140,
                description = "高强度手臂训练，雕刻完美手臂线条。",
                participants = 12345,
                categoryIndex = 3,
                imageRes = R.drawable.img_arm_3
            ),

            // ===== 核心 (categoryIndex = 4) =====
            TrainingCourse(
                title = "核心强化训练",
                level = 2,
                durationMinutes = 15,
                calories = 90,
                description = "强化腹肌与核心，提升身体稳定性。",
                participants = 88234,
                categoryIndex = 4,
                imageRes = R.drawable.img_core_1
            ),
            TrainingCourse(
                title = "腹肌塑形训练",
                level = 1,
                durationMinutes = 12,
                calories = 70,
                description = "针对腹直肌的塑形训练，打造六块腹肌。",
                participants = 67890,
                categoryIndex = 4,
                imageRes = R.drawable.img_core_2
            ),
            TrainingCourse(
                title = "核心稳定性训练",
                level = 2,
                durationMinutes = 18,
                calories = 100,
                description = "提升核心稳定性，改善身体控制能力。",
                participants = 45678,
                categoryIndex = 4,
                imageRes = R.drawable.img_core_3
            ),

            // ===== 臀部 (categoryIndex = 5) =====
            TrainingCourse(
                title = "臀部塑形训练",
                level = 1,
                durationMinutes = 20,
                calories = 120,
                description = "针对臀大肌的塑形训练，打造完美臀部曲线。",
                participants = 78901,
                categoryIndex = 5,
                imageRes = R.drawable.img_glute_1
            ),
            TrainingCourse(
                title = "臀部力量提升",
                level = 2,
                durationMinutes = 25,
                calories = 150,
                description = "增强臀部力量，提升下肢推蹬能力。",
                participants = 56789,
                categoryIndex = 5,
                imageRes = R.drawable.img_glute_2
            ),
            TrainingCourse(
                title = "臀腿综合训练",
                level = 3,
                durationMinutes = 30,
                calories = 180,
                description = "臀腿综合训练，提升下肢整体力量和形态。",
                participants = 34567,
                categoryIndex = 5,
                imageRes = R.drawable.img_glute_3
            ),

            // ===== 腿部 (categoryIndex = 6) =====
            TrainingCourse(
                title = "腿部力量训练",
                level = 2,
                durationMinutes = 25,
                calories = 180,
                description = "强化腿部肌群，提升下肢力量和耐力。",
                participants = 67890,
                categoryIndex = 6,
                imageRes = R.drawable.img_leg_1
            ),
            TrainingCourse(
                title = "腿部塑形训练",
                level = 1,
                durationMinutes = 20,
                calories = 120,
                description = "针对腿部肌群的塑形训练，打造完美腿部线条。",
                participants = 45678,
                categoryIndex = 6,
                imageRes = R.drawable.img_leg_2
            ),
            TrainingCourse(
                title = "腿部爆发力训练",
                level = 3,
                durationMinutes = 30,
                calories = 200,
                description = "高强度腿部训练，提升爆发力和弹跳力。",
                participants = 23456,
                categoryIndex = 6,
                imageRes = R.drawable.img_leg_3
            ),

            // ===== 全身 (categoryIndex = 7) =====
            TrainingCourse(
                title = "全身燃脂训练",
                level = 3,
                durationMinutes = 30,
                calories = 250,
                description = "高强度全身燃脂，提升心肺与肌肉耐力。",
                participants = 112654,
                categoryIndex = 7,
                imageRes = R.drawable.img_full_body_1
            ),
            TrainingCourse(
                title = "全身塑形训练",
                level = 2,
                durationMinutes = 25,
                calories = 180,
                description = "全身综合塑形训练，均衡发展各部位肌肉。",
                participants = 89012,
                categoryIndex = 7,
                imageRes = R.drawable.img_full_body_2
            ),
            TrainingCourse(
                title = "全身力量训练",
                level = 1,
                durationMinutes = 20,
                calories = 140,
                description = "全身基础力量训练，适合初学者入门。",
                participants = 67890,
                categoryIndex = 7,
                imageRes = R.drawable.img_full_body_3
            )
        ))
    }

    /**
     * 初始化视图组件
     */
    private fun initViews() {
        // 返回按钮
        findViewById<View>(R.id.btn_back).setOnClickListener {
            finish()
        }

        // 初始化搜索栏
        initSearch()

        // 初始化筛选按钮
        initFilterChips()

        // 初始化左侧分类栏
        scrollCategories = findViewById(R.id.scroll_categories)
        layoutCategories = findViewById(R.id.layout_categories)
        buildCategoryViews()

        // 初始化右侧课程列表
        rvCourseList = findViewById(R.id.rv_course_list)
        rvCourseList.layoutManager = LinearLayoutManager(this)

        courseAdapter = CourseListAdapter(getFilteredCourses()) { course ->
            // 课程卡片点击事件 - 跳转到训练详情页
            val intent = android.content.Intent(this, TrainingDetailActivity::class.java)
            intent.putExtra("course_title", course.title)
            intent.putExtra("course_level", course.level)
            intent.putExtra("category_index", course.categoryIndex)
            startActivity(intent)
        }
        rvCourseList.adapter = courseAdapter
    }

    /**
     * 初始化搜索栏 - 支持实时模糊搜索
     * 搜索时隐藏左侧分类栏，结果占满全宽
     */
    private fun initSearch() {
        etSearch = findViewById(R.id.et_search)
        ivClearSearch = findViewById(R.id.iv_clear_search)

        // 监听输入变化，实时过滤
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString()?.trim() ?: ""
                ivClearSearch.visibility = if (searchQuery.isNotEmpty()) View.VISIBLE else View.GONE

                // 搜索时隐藏左侧分类栏，清空时恢复
                scrollCategories.visibility = if (searchQuery.isNotEmpty()) View.GONE else View.VISIBLE

                updateCourseList()
            }
        })

        // 键盘搜索按钮 → 收起键盘
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else false
        }

        // 清除按钮 → 清空搜索并恢复分类栏
        ivClearSearch.setOnClickListener {
            etSearch.text.clear()
            scrollCategories.visibility = View.VISIBLE
            hideKeyboard()
        }
    }

    /** 收起软键盘 */
    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(etSearch.windowToken, 0)
    }

    /**
     * 初始化筛选按钮
     */
    private fun initFilterChips() {
        // 默认排序按钮
        findViewById<View>(R.id.chip_sort).setOnClickListener {
            showSortDialog()
        }

        // 全部难度按钮
        findViewById<View>(R.id.chip_difficulty).setOnClickListener {
            showDifficultyDialog()
        }

        // 课程时长按钮
        findViewById<View>(R.id.chip_duration).setOnClickListener {
            showDurationDialog()
        }
    }

    /**
     * 显示排序方式底部弹出面板 - 现代化设计
     * 使用 BottomSheetDialog 替代 AlertDialog，提供更流畅的交互体验
     */
    private fun showSortDialog() {
        val dialog = BottomSheetDialog(this, R.style.Theme_FitLife_BottomSheet)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_sort_bottom_sheet, null)
        dialog.setContentView(dialogView)

        // 获取选项视图
        val optionDefault = dialogView.findViewById<View>(R.id.option_default)
        val optionLevel = dialogView.findViewById<View>(R.id.option_level)
        val optionDuration = dialogView.findViewById<View>(R.id.option_duration)

        val checkDefault = dialogView.findViewById<ImageView>(R.id.check_default)
        val checkLevel = dialogView.findViewById<ImageView>(R.id.check_level)
        val checkDuration = dialogView.findViewById<ImageView>(R.id.check_duration)

        val iconDefault = dialogView.findViewById<ImageView>(R.id.icon_default)
        val iconLevel = dialogView.findViewById<ImageView>(R.id.icon_level)
        val iconDuration = dialogView.findViewById<ImageView>(R.id.icon_duration)

        val textDefault = dialogView.findViewById<TextView>(R.id.text_default)
        val textLevel = dialogView.findViewById<TextView>(R.id.text_level)
        val textDuration = dialogView.findViewById<TextView>(R.id.text_duration)

        // 更新选中状态的辅助函数
        fun updateSelection(selectedType: SortType) {
            val accentColor = ContextCompat.getColor(this, R.color.icon_accent)
            val secondaryColor = ContextCompat.getColor(this, R.color.icon_secondary)
            val textPrimaryColor = ContextCompat.getColor(this, R.color.text_primary)
            val textSecondaryColor = ContextCompat.getColor(this, R.color.text_secondary)

            // 重置所有
            checkDefault.visibility = View.GONE
            checkLevel.visibility = View.GONE
            checkDuration.visibility = View.GONE
            iconDefault.setColorFilter(secondaryColor)
            iconLevel.setColorFilter(secondaryColor)
            iconDuration.setColorFilter(secondaryColor)
            textDefault.setTextColor(textPrimaryColor)
            textLevel.setTextColor(textPrimaryColor)
            textDuration.setTextColor(textPrimaryColor)

            // 设置选中项
            when (selectedType) {
                SortType.DEFAULT -> {
                    checkDefault.visibility = View.VISIBLE
                    iconDefault.setColorFilter(accentColor)
                    textDefault.setTextColor(accentColor)
                }
                SortType.BY_LEVEL -> {
                    checkLevel.visibility = View.VISIBLE
                    iconLevel.setColorFilter(accentColor)
                    textLevel.setTextColor(accentColor)
                }
                SortType.BY_DURATION -> {
                    checkDuration.visibility = View.VISIBLE
                    iconDuration.setColorFilter(accentColor)
                    textDuration.setTextColor(accentColor)
                }
            }
        }

        // 初始化选中状态
        updateSelection(currentSortType)

        // 设置点击事件
        optionDefault.setOnClickListener {
            currentSortType = SortType.DEFAULT
            updateSelection(currentSortType)
            updateCourseList()
            updateSortChipText()
            dialog.dismiss()
        }

        optionLevel.setOnClickListener {
            currentSortType = SortType.BY_LEVEL
            updateSelection(currentSortType)
            updateCourseList()
            updateSortChipText()
            dialog.dismiss()
        }

        optionDuration.setOnClickListener {
            currentSortType = SortType.BY_DURATION
            updateSelection(currentSortType)
            updateCourseList()
            updateSortChipText()
            dialog.dismiss()
        }

        dialog.show()
    }

    /**
     * 显示难度筛选底部弹出面板 - 现代化设计
     */
    private fun showDifficultyDialog() {
        val dialog = BottomSheetDialog(this, R.style.Theme_FitLife_BottomSheet)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_difficulty_bottom_sheet, null)
        dialog.setContentView(dialogView)

        val optionAll = dialogView.findViewById<View>(R.id.option_all)
        val optionL1 = dialogView.findViewById<View>(R.id.option_l1)
        val optionL2 = dialogView.findViewById<View>(R.id.option_l2)
        val optionL3 = dialogView.findViewById<View>(R.id.option_l3)

        val checkAll = dialogView.findViewById<ImageView>(R.id.check_all)
        val checkL1 = dialogView.findViewById<ImageView>(R.id.check_l1)
        val checkL2 = dialogView.findViewById<ImageView>(R.id.check_l2)
        val checkL3 = dialogView.findViewById<ImageView>(R.id.check_l3)

        val iconAll = dialogView.findViewById<ImageView>(R.id.icon_all)
        val iconL1 = dialogView.findViewById<ImageView>(R.id.icon_l1)
        val iconL2 = dialogView.findViewById<ImageView>(R.id.icon_l2)
        val iconL3 = dialogView.findViewById<ImageView>(R.id.icon_l3)

        val textAll = dialogView.findViewById<TextView>(R.id.text_all)
        val textL1 = dialogView.findViewById<TextView>(R.id.text_l1)
        val textL2 = dialogView.findViewById<TextView>(R.id.text_l2)
        val textL3 = dialogView.findViewById<TextView>(R.id.text_l3)

        fun updateSelection(selected: DifficultyFilter) {
            val accentColor = ContextCompat.getColor(this, R.color.icon_accent)
            val secondaryColor = ContextCompat.getColor(this, R.color.icon_secondary)
            val textPrimaryColor = ContextCompat.getColor(this, R.color.text_primary)

            checkAll.visibility = View.GONE; checkL1.visibility = View.GONE
            checkL2.visibility = View.GONE; checkL3.visibility = View.GONE
            iconAll.setColorFilter(secondaryColor); iconL1.setColorFilter(secondaryColor)
            iconL2.setColorFilter(secondaryColor); iconL3.setColorFilter(secondaryColor)
            textAll.setTextColor(textPrimaryColor); textL1.setTextColor(textPrimaryColor)
            textL2.setTextColor(textPrimaryColor); textL3.setTextColor(textPrimaryColor)

            when (selected) {
                DifficultyFilter.ALL -> { checkAll.visibility = View.VISIBLE; iconAll.setColorFilter(accentColor); textAll.setTextColor(accentColor) }
                DifficultyFilter.L1 -> { checkL1.visibility = View.VISIBLE; iconL1.setColorFilter(accentColor); textL1.setTextColor(accentColor) }
                DifficultyFilter.L2 -> { checkL2.visibility = View.VISIBLE; iconL2.setColorFilter(accentColor); textL2.setTextColor(accentColor) }
                DifficultyFilter.L3 -> { checkL3.visibility = View.VISIBLE; iconL3.setColorFilter(accentColor); textL3.setTextColor(accentColor) }
            }
        }

        updateSelection(currentDifficultyFilter)

        optionAll.setOnClickListener { currentDifficultyFilter = DifficultyFilter.ALL; updateSelection(currentDifficultyFilter); updateCourseList(); updateDifficultyChipText(); dialog.dismiss() }
        optionL1.setOnClickListener { currentDifficultyFilter = DifficultyFilter.L1; updateSelection(currentDifficultyFilter); updateCourseList(); updateDifficultyChipText(); dialog.dismiss() }
        optionL2.setOnClickListener { currentDifficultyFilter = DifficultyFilter.L2; updateSelection(currentDifficultyFilter); updateCourseList(); updateDifficultyChipText(); dialog.dismiss() }
        optionL3.setOnClickListener { currentDifficultyFilter = DifficultyFilter.L3; updateSelection(currentDifficultyFilter); updateCourseList(); updateDifficultyChipText(); dialog.dismiss() }

        dialog.show()
    }

    /** 时长筛选方式 */
    enum class DurationFilter { ALL, SHORT, MEDIUM, LONG }

    /** 当前时长筛选 */
    private var currentDurationFilter = DurationFilter.ALL

    /**
     * 显示时长筛选底部弹出面板 - 现代化设计
     */
    private fun showDurationDialog() {
        val dialog = BottomSheetDialog(this, R.style.Theme_FitLife_BottomSheet)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_duration_bottom_sheet, null)
        dialog.setContentView(dialogView)

        val optionAll = dialogView.findViewById<View>(R.id.option_duration_all)
        val optionShort = dialogView.findViewById<View>(R.id.option_duration_short)
        val optionMedium = dialogView.findViewById<View>(R.id.option_duration_medium)
        val optionLong = dialogView.findViewById<View>(R.id.option_duration_long)

        val checkAll = dialogView.findViewById<ImageView>(R.id.check_duration_all)
        val checkShort = dialogView.findViewById<ImageView>(R.id.check_duration_short)
        val checkMedium = dialogView.findViewById<ImageView>(R.id.check_duration_medium)
        val checkLong = dialogView.findViewById<ImageView>(R.id.check_duration_long)

        val iconAll = dialogView.findViewById<ImageView>(R.id.icon_duration_all)
        val iconShort = dialogView.findViewById<ImageView>(R.id.icon_duration_short)
        val iconMedium = dialogView.findViewById<ImageView>(R.id.icon_duration_medium)
        val iconLong = dialogView.findViewById<ImageView>(R.id.icon_duration_long)

        val textAll = dialogView.findViewById<TextView>(R.id.text_duration_all)
        val textShort = dialogView.findViewById<TextView>(R.id.text_duration_short)
        val textMedium = dialogView.findViewById<TextView>(R.id.text_duration_medium)
        val textLong = dialogView.findViewById<TextView>(R.id.text_duration_long)

        fun updateSelection(selected: DurationFilter) {
            val accentColor = ContextCompat.getColor(this, R.color.icon_accent)
            val secondaryColor = ContextCompat.getColor(this, R.color.icon_secondary)
            val textPrimaryColor = ContextCompat.getColor(this, R.color.text_primary)

            checkAll.visibility = View.GONE; checkShort.visibility = View.GONE
            checkMedium.visibility = View.GONE; checkLong.visibility = View.GONE
            iconAll.setColorFilter(secondaryColor); iconShort.setColorFilter(secondaryColor)
            iconMedium.setColorFilter(secondaryColor); iconLong.setColorFilter(secondaryColor)
            textAll.setTextColor(textPrimaryColor); textShort.setTextColor(textPrimaryColor)
            textMedium.setTextColor(textPrimaryColor); textLong.setTextColor(textPrimaryColor)

            when (selected) {
                DurationFilter.ALL -> { checkAll.visibility = View.VISIBLE; iconAll.setColorFilter(accentColor); textAll.setTextColor(accentColor) }
                DurationFilter.SHORT -> { checkShort.visibility = View.VISIBLE; iconShort.setColorFilter(accentColor); textShort.setTextColor(accentColor) }
                DurationFilter.MEDIUM -> { checkMedium.visibility = View.VISIBLE; iconMedium.setColorFilter(accentColor); textMedium.setTextColor(accentColor) }
                DurationFilter.LONG -> { checkLong.visibility = View.VISIBLE; iconLong.setColorFilter(accentColor); textLong.setTextColor(accentColor) }
            }
        }

        updateSelection(currentDurationFilter)

        fun selectAndDismiss(filter: DurationFilter, chipText: String) {
            currentDurationFilter = filter
            updateSelection(filter)
            updateCourseList()
            updateDurationChipText(chipText)
            dialog.dismiss()
        }

        optionAll.setOnClickListener { selectAndDismiss(DurationFilter.ALL, getString(R.string.duration_all)) }
        optionShort.setOnClickListener { selectAndDismiss(DurationFilter.SHORT, getString(R.string.duration_short)) }
        optionMedium.setOnClickListener { selectAndDismiss(DurationFilter.MEDIUM, getString(R.string.duration_medium)) }
        optionLong.setOnClickListener { selectAndDismiss(DurationFilter.LONG, getString(R.string.duration_long)) }

        dialog.show()
    }

    /**
     * 更新时长筛选按钮文字
     */
    private fun updateDurationChipText(text: String) {
        val chipDuration = findViewById<View>(R.id.chip_duration)
        val textView = (chipDuration as android.widget.LinearLayout).getChildAt(0) as android.widget.TextView
        textView.text = text
    }

    /**
     * 更新排序按钮文字
     */
    private fun updateSortChipText() {
        val chipSort = findViewById<View>(R.id.chip_sort)
        val textView = (chipSort as android.widget.LinearLayout).getChildAt(0) as android.widget.TextView
        textView.text = when (currentSortType) {
            SortType.DEFAULT -> getString(R.string.sort_default)
            SortType.BY_LEVEL -> getString(R.string.level_basic)
            SortType.BY_DURATION -> getString(R.string.duration_filter)
        }
    }

    /**
     * 更新难度按钮文字
     */
    private fun updateDifficultyChipText() {
        val chipDifficulty = findViewById<View>(R.id.chip_difficulty)
        val textView = (chipDifficulty as android.widget.LinearLayout).getChildAt(0) as android.widget.TextView
        textView.text = when (currentDifficultyFilter) {
            DifficultyFilter.ALL -> getString(R.string.difficulty_all)
            DifficultyFilter.L1 -> getString(R.string.level_beginner)
            DifficultyFilter.L2 -> getString(R.string.level_basic)
            DifficultyFilter.L3 -> getString(R.string.level_advanced)
        }
    }

    /**
     * 更新课程列表（应用筛选、搜索和排序）
     */
    private fun updateCourseList() {
        val filteredCourses = getFilteredCourses()

        // 搜索无结果时提示
        if (filteredCourses.isEmpty() && searchQuery.isNotEmpty()) {
            Toast.makeText(this, getString(R.string.search_no_result), Toast.LENGTH_SHORT).show()
        }

        courseAdapter = CourseListAdapter(filteredCourses) { course ->
            val intent = android.content.Intent(this, TrainingDetailActivity::class.java)
            intent.putExtra("course_title", course.title)
            intent.putExtra("course_level", course.level)
            intent.putExtra("category_index", course.categoryIndex)
            startActivity(intent)
        }
        rvCourseList.adapter = courseAdapter
    }

    /**
     * 动态构建分类侧边栏视图
     */
    private fun buildCategoryViews() {
        layoutCategories.removeAllViews()
        val inflater = LayoutInflater.from(this)

        for ((position, category) in categories.withIndex()) {
            val itemView = inflater.inflate(R.layout.item_category, layoutCategories, false)

            // 选中状态背景
            val bgSelected = itemView.findViewById<View>(R.id.bg_selected)
            val bgIconArea = itemView.findViewById<View>(R.id.bg_icon_area)
            val ivCategoryIcon = itemView.findViewById<ImageView>(R.id.iv_category_icon)
            val dotIndicator = itemView.findViewById<View>(R.id.dot_indicator)
            val tvName = itemView.findViewById<TextView>(R.id.tv_category_name)
            val tvSub = itemView.findViewById<TextView>(R.id.tv_category_sub)

            tvName.text = category.name
            tvSub.text = category.subtitle

            // 设置分类图标
            val iconRes = categoryIcons[position]
            if (iconRes != null) {
                ivCategoryIcon.setImageResource(iconRes)
            }

            // 设置选中/未选中状态
            if (category.isSelected) {
                bgSelected.visibility = View.VISIBLE
                ViewCompat.setBackgroundTintList(
                    bgIconArea,
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.category_selected_inner))
                )
                dotIndicator.visibility = View.VISIBLE
            } else {
                bgSelected.visibility = View.GONE
                ViewCompat.setBackgroundTintList(
                    bgIconArea,
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.category_unselected_bg))
                )
                dotIndicator.visibility = View.GONE
            }

            // 分类点击事件
            itemView.setOnClickListener {
                selectCategory(position)
            }

            layoutCategories.addView(itemView)
        }
    }

    /**
     * 选中分类，更新侧边栏和课程列表
     */
    private fun selectCategory(position: Int) {
        if (selectedCategoryIndex == position) return

        // 更新数据
        categories.forEachIndexed { index, item ->
            categories[index] = item.copy(isSelected = index == position)
        }
        selectedCategoryIndex = position

        // 重建侧边栏视图
        buildCategoryViews()

        // 更新课程列表
        courseAdapter = CourseListAdapter(getFilteredCourses()) { course ->
            val intent = android.content.Intent(this, TrainingDetailActivity::class.java)
            intent.putExtra("course_title", course.title)
            intent.putExtra("course_level", course.level)
            intent.putExtra("category_index", course.categoryIndex)
            startActivity(intent)
        }
        rvCourseList.adapter = courseAdapter
    }

    /**
     * 根据选中的分类、难度筛选、时长筛选、搜索关键词和排序方式过滤课程列表
     *
     * 搜索逻辑：有搜索关键词时，搜索全部分类下的课程；无搜索关键词时，仅显示当前选中分类
     */
    private fun getFilteredCourses(): List<TrainingCourse> {
        // 1. 按分类过滤 — 搜索时跳过分类限制，搜索全部课程
        var filteredCourses = if (searchQuery.isNotEmpty()) {
            allCourses
        } else {
            allCourses.filter { it.categoryIndex == selectedCategoryIndex }
        }

        // 2. 按搜索关键词模糊过滤（匹配标题或描述，不区分大小写）
        if (searchQuery.isNotEmpty()) {
            val query = searchQuery.lowercase()
            filteredCourses = filteredCourses.filter { course ->
                course.title.lowercase().contains(query) ||
                course.description.lowercase().contains(query)
            }
        }

        // 3. 按难度筛选
        filteredCourses = when (currentDifficultyFilter) {
            DifficultyFilter.ALL -> filteredCourses
            DifficultyFilter.L1 -> filteredCourses.filter { it.level == 1 }
            DifficultyFilter.L2 -> filteredCourses.filter { it.level == 2 }
            DifficultyFilter.L3 -> filteredCourses.filter { it.level == 3 }
        }

        // 4. 按时长筛选
        filteredCourses = when (currentDurationFilter) {
            DurationFilter.ALL -> filteredCourses
            DurationFilter.SHORT -> filteredCourses.filter { it.durationMinutes <= 15 }
            DurationFilter.MEDIUM -> filteredCourses.filter { it.durationMinutes in 15..25 }
            DurationFilter.LONG -> filteredCourses.filter { it.durationMinutes > 25 }
        }

        // 5. 按排序方式排序
        filteredCourses = when (currentSortType) {
            SortType.DEFAULT -> filteredCourses // 保持默认顺序
            SortType.BY_LEVEL -> filteredCourses.sortedBy { it.level } // 按难度升序
            SortType.BY_DURATION -> filteredCourses.sortedBy { it.durationMinutes } // 按时长升序
        }

        return filteredCourses
    }
}
