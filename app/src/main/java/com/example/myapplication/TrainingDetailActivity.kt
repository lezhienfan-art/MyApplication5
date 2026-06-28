package com.example.myapplication

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * 训练详情页 Activity。
 *
 * 本页面展示单个训练课程的动作详情，包含动作切换、倒计时、收藏等核心训练功能。
 *
 * 主要功能:
 * - 根据课程标题加载专属动作列表（通过 ExerciseManager）
 * - 显示当前动作名称、组数、每组时长/次数
 * - 显示动作要领文字（最多 3 条提示）
 * - 上一个/下一个动作切换，带边界判断和 Toast 提示
 * - 倒计时计时器：支持播放/暂停/重置，带圆形进度条和进度文本
 * - 收藏功能：通过 FavoriteManager 管理课程收藏状态
 * - 根据动作时长自动设置计时器初值（支持"秒"和"分钟"单位解析）
 *
 * 页面结构:
 * - 顶部栏: 返回按钮 + 课程标题（含难度标签） + 收藏按钮
 * - 计时器区域: 圆形进度条 + 倒计时数字 + 播放/暂停按钮
 * - 进度信息: 当前动作序号 + 进度条
 * - 动作详情卡片: 动作名称 + 组数信息 + 动作要领列表
 * - 底部控制栏: 上一个 / 下一个动作按钮
 *
 * @author LiFan
 */
class TrainingDetailActivity : BaseActivity() {

    // ──────────────────────────────────────
    // 计时器状态
    // ──────────────────────────────────────

    /** 倒计时器实例，每秒触发一次 onTick；为 null 时表示计时器未启动 */
    private var countDownTimer: CountDownTimer? = null

    /** 计时器是否正在运行中。true = 播放中，false = 暂停或未启动 */
    private var isPlaying = false

    /** 计时器剩余毫秒数，每次 onTick 时更新 */
    private var timeLeftInMillis: Long = 45000

    /** 计时器总时长（毫秒），固定为 45 秒，用于计算进度百分比 */
    private val totalTimeInMillis: Long = 45000

    // ──────────────────────────────────────
    // 视图组件
    // ──────────────────────────────────────

    /** 倒计时数字显示 TextView，格式为 "MM:SS" */
    private lateinit var tvTimer: TextView

    /** 圆形倒计时进度条，progress 为已消耗百分比（0-100） */
    private lateinit var progressTimer: android.widget.ProgressBar

    /** 播放/暂停按钮 ImageView，图标根据 isPlaying 状态切换 */
    private lateinit var ivPlayPause: ImageView

    /** 动作进度文本，格式为 "当前序号 / 总数"（如 "1 / 5"） */
    private lateinit var tvProgress: TextView

    /** 动作进度条 SeekBar，显示当前动作在列表中的位置 */
    private lateinit var seekbarProgress: SeekBar

    /** 收藏按钮 ImageView，点击切换收藏状态，颜色根据是否收藏变化 */
    private lateinit var ivFavorite: ImageView

    /** 当前动作名称 TextView */
    private lateinit var tvExerciseName: TextView

    /** 组数信息 TextView，格式为 "N组 x 时长/次数" */
    private lateinit var tvGroupCount: TextView

    /** 动作要领提示 1 TextView */
    private lateinit var tvTip1: TextView

    /** 动作要领提示 2 TextView */
    private lateinit var tvTip2: TextView

    /** 动作要领提示 3 TextView */
    private lateinit var tvTip3: TextView

    // ──────────────────────────────────────
    // 课程 & 动作数据
    // ──────────────────────────────────────

    /**
     * 当前正在训练的课程对象，用于收藏功能中标识课程。
     * 从 Intent 传递的 course_title、course_level、category_index 构建。
     * 为 null 表示课程数据尚未加载。
     */
    private var currentCourse: TrainingCourse? = null

    /** 当前课程的动作列表，通过 ExerciseManager.getExercises() 获取 */
    private var exercises = listOf<Exercise>()

    /** 当前显示的动作在 exercises 列表中的索引（0-based） */
    private var currentExerciseIndex = 0

    // ──────────────────────────────────────
    // 生命周期方法
    // ──────────────────────────────────────

    /**
     * Activity 创建回调。
     *
     * 执行流程:
     * 1. 启用 Edge-to-Edge 沉浸式显示
     * 2. 设置布局文件 activity_training_detail
     * 3. 处理顶部标题栏和底部控制栏的系统栏内边距
     * 4. 初始化所有视图组件及事件监听
     * 5. 加载课程数据及对应动作列表
     * 6. 初始化计时器显示
     *
     * @param savedInstanceState 上次销毁时保存的状态数据（若有）
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_training_detail)

        // 处理顶部状态栏内边距 — 为系统状态栏预留空间
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        // 处理底部控制区域内边距 — 为导航栏预留空间
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_controls)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, systemBars.bottom)
            insets
        }

        initViews()
        loadCourseData()
        updateTimerDisplay()
    }

    /**
     * Activity 销毁回调。
     *
     * 取消倒计时器以防止内存泄漏。若不取消，CountDownTimer 的内部 Handler
     * 会持有对 Activity 的隐式引用，导致 Activity 无法被 GC 回收。
     */
    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }

    // ──────────────────────────────────────
    // 数据加载
    // ──────────────────────────────────────

    /**
     * 加载课程数据及专属动作列表。
     *
     * 从 Intent 中提取以下参数:
     * - course_title: 课程标题
     * - course_level: 难度等级（1=入门, 2=基础, 3=进阶）
     * - category_index: 所属分类索引
     *
     * 执行步骤:
     * 1. 解析 Intent 参数并转为难度文本和 TrainingCourse 对象
     * 2. 更新顶部标题栏显示
     * 3. 通过 ExerciseManager 获取该课程的动作列表
     * 4. 初始化收藏按钮状态
     * 5. 显示第一个动作的信息
     */
    private fun loadCourseData() {
        val courseTitle = intent.getStringExtra("course_title") ?: getString(R.string.training_detail_exercise_name)
        val courseLevel = intent.getIntExtra("course_level", 1)
        val categoryIndex = intent.getIntExtra("category_index", 0)

        // 难度等级 → 本地化文本
        val levelText = when (courseLevel) {
            1 -> getString(R.string.level_beginner)
            2 -> getString(R.string.level_basic)
            3 -> getString(R.string.level_advanced)
            else -> getString(R.string.level_beginner)
        }

        // 构建当前课程对象（用于收藏功能标识）
        currentCourse = TrainingCourse(
            title = courseTitle,
            level = courseLevel,
            durationMinutes = 0,
            calories = 0,
            description = "",
            participants = 0,
            categoryIndex = categoryIndex
        )

        // 更新标题为 "课程名 难度标签" 格式
        findViewById<TextView>(R.id.tv_title).text = "$courseTitle $levelText"

        // 加载课程专属动作列表
        exercises = ExerciseManager.getExercises(courseTitle)
        currentExerciseIndex = 0

        // 初始化收藏按钮
        initFavoriteButton()

        // 显示第一个动作
        updateExerciseDisplay()
    }

    // ──────────────────────────────────────
    // 视图初始化
    // ──────────────────────────────────────

    /**
     * 初始化所有视图组件及其事件监听。
     *
     * 绑定内容包括:
     * - 返回按钮: 点击调用 finish()
     * - 计时器相关视图: tvTimer、progressTimer、ivPlayPause
     * - 进度显示视图: tvProgress、seekbarProgress
     * - 动作信息视图: tvExerciseName、tvGroupCount、tvTip1-3
     * - 播放/暂停按钮: 根据 isPlaying 状态切换启动/暂停计时器
     * - 上一个/下一个动作按钮: 带边界判断
     * - 进度条 SeekBar: 设置监听器（当前仅占位，不执行逻辑）
     *
     * 注意: 动作要领 TextView 通过 card_instructions 容器按索引获取:
     * 第 0 个 child 是标题，第 1/2/3 个 child 分别是 tip1/tip2/tip3 所在的 LinearLayout，
     * 再取其第 1 个 TextView 即为要领文本。
     */
    private fun initViews() {
        // 返回按钮 — 关闭当前页面
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        // 计时器相关视图引用
        tvTimer = findViewById(R.id.tv_timer)
        progressTimer = findViewById(R.id.progress_timer)
        progressTimer.max = 100 // 进度条范围为 0-100（百分比）
        ivPlayPause = findViewById(R.id.iv_play_pause)

        // 进度信息视图引用
        tvProgress = findViewById(R.id.tv_progress)
        seekbarProgress = findViewById(R.id.seekbar_progress)

        // 动作信息视图引用
        tvExerciseName = findViewById(R.id.tv_exercise_name)
        tvGroupCount = findViewById(R.id.tv_group_count)

        // 动作要领 TextView — 从 card_instructions 容器中按索引提取
        // 布局结构: [标题LinearLayout, tip1LinearLayout, tip2LinearLayout, tip3LinearLayout]
        // 每个 LinearLayout 内: [ImageView(图标), TextView(文本)]
        val cardInstructions = findViewById<android.widget.LinearLayout>(R.id.card_instructions)
        tvTip1 = (cardInstructions.getChildAt(1) as android.widget.LinearLayout).getChildAt(1) as TextView
        tvTip2 = (cardInstructions.getChildAt(2) as android.widget.LinearLayout).getChildAt(1) as TextView
        tvTip3 = (cardInstructions.getChildAt(3) as android.widget.LinearLayout).getChildAt(1) as TextView

        // 播放/暂停按钮 — 根据当前状态切换
        ivPlayPause.setOnClickListener {
            if (isPlaying) pauseTimer() else startTimer()
        }

        // 上一个动作按钮 — 不在第一个动作时才允许切换
        findViewById<ImageView>(R.id.iv_previous).setOnClickListener {
            if (currentExerciseIndex > 0) {
                currentExerciseIndex--
                resetTimer() // 切换动作时重置计时器
                updateExerciseDisplay()
            }
        }

        // 下一个动作按钮 — 已是最后一个时弹出 Toast 提示
        findViewById<ImageView>(R.id.iv_next).setOnClickListener {
            if (currentExerciseIndex < exercises.size - 1) {
                currentExerciseIndex++
                resetTimer() // 切换动作时重置计时器
                updateExerciseDisplay()
            } else {
                Toast.makeText(this, getString(R.string.training_detail_all_groups_done), Toast.LENGTH_SHORT).show()
            }
        }

        // 进度条 — 监听器暂不做逻辑处理，仅用于占位
        seekbarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {}
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    // ──────────────────────────────────────
    // 动作显示更新
    // ──────────────────────────────────────

    /**
     * 更新 UI 以显示当前动作的信息。
     *
     * 更新内容包括:
     * - 动作名称（tvExerciseName）
     * - 组数信息（tvGroupCount），格式为 "N组 x 时长/次数"
     * - 动作要领提示列表（tvTip1-3），空项自动隐藏其父容器
     * - 进度文本（tvProgress），格式为 "当前序号 / 总数"
     * - 进度条进度（seekbarProgress），按百分比计算
     * - 计时器初值：解析动作的 repsOrDuration 字段，若为时长格式则设置为对应毫秒数
     *
     * 若 exercises 列表为空则直接返回，不做任何更新。
     */
    private fun updateExerciseDisplay() {
        if (exercises.isEmpty()) return
        val exercise = exercises[currentExerciseIndex]

        // 动作名称
        tvExerciseName.text = exercise.name

        // 组数和每组信息
        tvGroupCount.text = "${exercise.sets}组 × ${exercise.repsOrDuration}"

        // 动作要领 — 最多显示 3 条提示
        val tips = exercise.tips
        tvTip1.text = tips.getOrElse(0) { "" }
        tvTip2.text = tips.getOrElse(1) { "" }
        tvTip3.text = tips.getOrElse(2) { "" }

        // 隐藏空的要领行 — 数据中没有对应索引的 tip 时，隐藏整行 View
        tvTip1.parent?.let { (it as android.view.View).visibility = if (tips.isNotEmpty()) android.view.View.VISIBLE else android.view.View.GONE }
        tvTip2.parent?.let { (it as android.view.View).visibility = if (tips.size > 1) android.view.View.VISIBLE else android.view.View.GONE }
        tvTip3.parent?.let { (it as android.view.View).visibility = if (tips.size > 2) android.view.View.VISIBLE else android.view.View.GONE }

        // 进度显示 — "当前序号 / 动作总数"
        tvProgress.text = "${currentExerciseIndex + 1} / ${exercises.size}"
        // 进度条百分比 = (已完成动作数 / 总动作数) * 100
        seekbarProgress.progress = ((currentExerciseIndex + 1) * 100 / exercises.size)

        // 根据动作的时长字符串设置计时器初始值
        parseDurationToMillis(exercise.repsOrDuration)?.let {
            timeLeftInMillis = it
            updateTimerDisplay()
        }
    }

    /**
     * 解析动作时长字符串为毫秒数。
     *
     * 支持的格式:
     * - "N秒" → N * 1000 毫秒（如 "30秒" → 30000）
     * - "N分钟" → N * 60 * 1000 毫秒（如 "3分钟" → 180000）
     * - 其他格式（如 "12次"、"每侧"）→ 返回 null，表示该动作不需要计时器
     *
     * @param reps 动作的 repsOrDuration 字段值，可能是次数或时长字符串
     * @return 对应的毫秒数，如果无法解析为时长则返回 null
     */
    private fun parseDurationToMillis(reps: String): Long? {
        val text = reps.trim()
        return when {
            // "N秒" → N * 1000
            text.endsWith("秒") -> {
                val num = text.removeSuffix("秒").toIntOrNull()
                if (num != null) num * 1000L else null
            }
            // "N分钟" → N * 60 * 1000
            text.endsWith("分钟") -> {
                val num = text.removeSuffix("分钟").toIntOrNull()
                if (num != null) num * 60 * 1000L else null
            }
            // "次"、"每侧"等不触发计时器，返回 null
            else -> null
        }
    }

    // ──────────────────────────────────────
    // 收藏功能
    // ──────────────────────────────────────

    /**
     * 初始化收藏按钮的事件监听和初始状态。
     *
     * 点击收藏按钮时:
     * 1. 通过 FavoriteManager 切换当前课程的收藏状态
     * 2. 更新收藏图标颜色（已收藏=红色，未收藏=灰色）
     * 3. 弹出 Toast 提示操作结果
     */
    private fun initFavoriteButton() {
        ivFavorite = findViewById(R.id.iv_favorite)
        updateFavoriteIcon()

        ivFavorite.setOnClickListener {
            val course = currentCourse ?: return@setOnClickListener
            // 切换收藏状态，返回 true 表示已收藏，false 表示已取消收藏
            val isFav = FavoriteManager.toggleFavorite(this, course)
            updateFavoriteIcon()
            Toast.makeText(
                this,
                if (isFav) getString(R.string.favorites_added) else getString(R.string.favorites_removed),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * 根据当前课程的收藏状态更新收藏图标颜色。
     *
     * - 已收藏: 使用 state_error 颜色（红色/强调色）
     * - 未收藏: 使用 text_tertiary 颜色（灰色/弱化色）
     */
    private fun updateFavoriteIcon() {
        val course = currentCourse ?: return
        val isFav = FavoriteManager.isFavorite(this, course)
        val color = if (isFav) ContextCompat.getColor(this, R.color.state_error)
                    else ContextCompat.getColor(this, R.color.text_tertiary)
        ivFavorite.setColorFilter(color)
    }

    // ──────────────────────────────────────
    // 计时器控制
    // ──────────────────────────────────────

    /**
     * 启动倒计时计时器。
     *
     * 创建 CountDownTimer 实例，从 timeLeftInMillis 开始每秒递减:
     * - onTick: 更新 timeLeftInMillis 并刷新显示
     * - onFinish: 设置 isPlaying=false，切换图标为播放按钮，弹出完成提示
     *
     * 同时更新 isPlaying 状态为 true，切换图标为暂停按钮。
     */
    private fun startTimer() {
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerDisplay()
            }
            override fun onFinish() {
                isPlaying = false
                ivPlayPause.setImageResource(R.drawable.ic_play)
                Toast.makeText(this@TrainingDetailActivity, getString(R.string.training_detail_timer_complete), Toast.LENGTH_SHORT).show()
            }
        }.start()
        isPlaying = true
        ivPlayPause.setImageResource(R.drawable.ic_pause)
    }

    /**
     * 暂停倒计时计时器。
     *
     * 取消当前 CountDownTimer 实例，设置 isPlaying=false，切换图标为播放按钮。
     * 计时器进度保留在暂停时的位置，下次调用 startTimer() 会从该位置继续。
     */
    private fun pauseTimer() {
        countDownTimer?.cancel()
        isPlaying = false
        ivPlayPause.setImageResource(R.drawable.ic_play)
    }

    /**
     * 重置计时器到初始状态。
     *
     * 执行操作:
     * 1. 暂停当前计时器（如果正在运行）
     * 2. 将 timeLeftInMillis 恢复为 totalTimeInMillis（45 秒）
     * 3. 刷新 UI 显示
     *
     * 调用场景: 切换动作时自动调用，确保每个动作的计时器独立开始。
     */
    private fun resetTimer() {
        pauseTimer()
        timeLeftInMillis = totalTimeInMillis
        updateTimerDisplay()
    }

    /**
     * 更新计时器 UI 显示。
     *
     * 更新:
     * - tvTimer: "MM:SS" 格式的倒计时数字
     * - progressTimer: 已消耗时间的百分比（0-100），从 0 增长到 100
     */
    private fun updateTimerDisplay() {
        val seconds = (timeLeftInMillis / 1000).toInt()
        val minutes = seconds / 60
        val secs = seconds % 60
        // 格式化为 "MM:SS"，不足两位前面补零
        tvTimer.text = String.format("%02d:%02d", minutes, secs)
        // 进度 = (已消耗时间 / 总时间) * 100
        val progress = ((totalTimeInMillis - timeLeftInMillis) * 100 / totalTimeInMillis).toInt()
        progressTimer.progress = progress
    }
}
