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
 * 训练详情页 - 基于 aim/train_content.svg 设计稿
 *
 * 功能:
 * - 根据课程加载专属训练动作列表
 * - 显示当前动作名称、组数、时长
 * - 显示动作要领文字
 * - 上一个/下一个动作切换
 * - 倒计时计时器
 * - 收藏功能
 */
class TrainingDetailActivity : BaseActivity() {

    // 计时器相关
    private var countDownTimer: CountDownTimer? = null
    private var isPlaying = false
    private var timeLeftInMillis: Long = 45000
    private val totalTimeInMillis: Long = 45000

    // 视图组件
    private lateinit var tvTimer: TextView
    private lateinit var progressTimer: android.widget.ProgressBar
    private lateinit var ivPlayPause: ImageView
    private lateinit var tvProgress: TextView
    private lateinit var seekbarProgress: SeekBar
    private lateinit var ivFavorite: ImageView
    private lateinit var tvExerciseName: TextView
    private lateinit var tvGroupCount: TextView
    private lateinit var tvTip1: TextView
    private lateinit var tvTip2: TextView
    private lateinit var tvTip3: TextView

    // 当前课程数据（用于收藏功能）
    private var currentCourse: TrainingCourse? = null

    // 动作列表数据
    private var exercises = listOf<Exercise>()
    private var currentExerciseIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_training_detail)

        // 处理顶部状态栏内边距
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        // 处理底部控制区域内边距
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
     * 加载课程数据及专属动作列表
     */
    private fun loadCourseData() {
        val courseTitle = intent.getStringExtra("course_title") ?: getString(R.string.training_detail_exercise_name)
        val courseLevel = intent.getIntExtra("course_level", 1)
        val categoryIndex = intent.getIntExtra("category_index", 0)

        val levelText = when (courseLevel) {
            1 -> getString(R.string.level_beginner)
            2 -> getString(R.string.level_basic)
            3 -> getString(R.string.level_advanced)
            else -> getString(R.string.level_beginner)
        }

        // 构建当前课程对象（用于收藏功能）
        currentCourse = TrainingCourse(
            title = courseTitle,
            level = courseLevel,
            durationMinutes = 0,
            calories = 0,
            description = "",
            participants = 0,
            categoryIndex = categoryIndex
        )

        // 更新标题
        findViewById<TextView>(R.id.tv_title).text = "$courseTitle $levelText"

        // 加载课程专属动作列表
        exercises = ExerciseManager.getExercises(courseTitle)
        currentExerciseIndex = 0

        // 初始化收藏按钮
        initFavoriteButton()

        // 显示第一个动作
        updateExerciseDisplay()
    }

    /**
     * 初始化视图组件
     */
    private fun initViews() {
        // 返回按钮
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        // 视图引用
        tvTimer = findViewById(R.id.tv_timer)
        progressTimer = findViewById(R.id.progress_timer)
        progressTimer.max = 100
        ivPlayPause = findViewById(R.id.iv_play_pause)
        tvProgress = findViewById(R.id.tv_progress)
        seekbarProgress = findViewById(R.id.seekbar_progress)
        tvExerciseName = findViewById(R.id.tv_exercise_name)
        tvGroupCount = findViewById(R.id.tv_group_count)

        // 动作要领 TextView（布局中按顺序排列）
        val cardInstructions = findViewById<android.widget.LinearLayout>(R.id.card_instructions)
        // 第0个是标题，第1是tip1，第2是tip2，第3是tip3
        tvTip1 = (cardInstructions.getChildAt(1) as android.widget.LinearLayout).getChildAt(1) as TextView
        tvTip2 = (cardInstructions.getChildAt(2) as android.widget.LinearLayout).getChildAt(1) as TextView
        tvTip3 = (cardInstructions.getChildAt(3) as android.widget.LinearLayout).getChildAt(1) as TextView

        // 播放/暂停按钮
        ivPlayPause.setOnClickListener {
            if (isPlaying) pauseTimer() else startTimer()
        }

        // 上一个动作
        findViewById<ImageView>(R.id.iv_previous).setOnClickListener {
            if (currentExerciseIndex > 0) {
                currentExerciseIndex--
                resetTimer()
                updateExerciseDisplay()
            }
        }

        // 下一个动作
        findViewById<ImageView>(R.id.iv_next).setOnClickListener {
            if (currentExerciseIndex < exercises.size - 1) {
                currentExerciseIndex++
                resetTimer()
                updateExerciseDisplay()
            } else {
                Toast.makeText(this, getString(R.string.training_detail_all_groups_done), Toast.LENGTH_SHORT).show()
            }
        }

        // 进度条
        seekbarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {}
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    /**
     * 更新当前动作的显示内容
     */
    private fun updateExerciseDisplay() {
        if (exercises.isEmpty()) return
        val exercise = exercises[currentExerciseIndex]

        // 动作名称
        tvExerciseName.text = exercise.name

        // 组数和每组信息
        tvGroupCount.text = "${exercise.sets}组 × ${exercise.repsOrDuration}"

        // 动作要领
        val tips = exercise.tips
        tvTip1.text = tips.getOrElse(0) { "" }
        tvTip2.text = tips.getOrElse(1) { "" }
        tvTip3.text = tips.getOrElse(2) { "" }

        // 隐藏空的要领行
        tvTip1.parent?.let { (it as android.view.View).visibility = if (tips.isNotEmpty()) android.view.View.VISIBLE else android.view.View.GONE }
        tvTip2.parent?.let { (it as android.view.View).visibility = if (tips.size > 1) android.view.View.VISIBLE else android.view.View.GONE }
        tvTip3.parent?.let { (it as android.view.View).visibility = if (tips.size > 2) android.view.View.VISIBLE else android.view.View.GONE }

        // 进度显示
        tvProgress.text = "${currentExerciseIndex + 1} / ${exercises.size}"
        seekbarProgress.progress = ((currentExerciseIndex + 1) * 100 / exercises.size)

        // 根据动作时长设置计时器
        parseDurationToMillis(exercise.repsOrDuration)?.let {
            timeLeftInMillis = it
            updateTimerDisplay()
        }
    }

    /**
     * 解析动作时长字符串为毫秒数
     * 支持格式: "12次" → null (不计时), "30秒" → 30000, "3分钟" → 180000
     */
    private fun parseDurationToMillis(reps: String): Long? {
        val text = reps.trim()
        return when {
            text.endsWith("秒") -> {
                val num = text.removeSuffix("秒").toIntOrNull()
                if (num != null) num * 1000L else null
            }
            text.endsWith("分钟") -> {
                val num = text.removeSuffix("分钟").toIntOrNull()
                if (num != null) num * 60 * 1000L else null
            }
            else -> null // "次"、"每侧"等不触发计时器
        }
    }

    /**
     * 初始化收藏按钮
     */
    private fun initFavoriteButton() {
        ivFavorite = findViewById(R.id.iv_favorite)
        updateFavoriteIcon()

        ivFavorite.setOnClickListener {
            val course = currentCourse ?: return@setOnClickListener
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
     * 更新收藏图标颜色
     */
    private fun updateFavoriteIcon() {
        val course = currentCourse ?: return
        val isFav = FavoriteManager.isFavorite(this, course)
        val color = if (isFav) ContextCompat.getColor(this, R.color.state_error)
                    else ContextCompat.getColor(this, R.color.text_tertiary)
        ivFavorite.setColorFilter(color)
    }

    // ==================== 计时器 ====================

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

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isPlaying = false
        ivPlayPause.setImageResource(R.drawable.ic_play)
    }

    private fun resetTimer() {
        pauseTimer()
        timeLeftInMillis = totalTimeInMillis
        updateTimerDisplay()
    }

    private fun updateTimerDisplay() {
        val seconds = (timeLeftInMillis / 1000).toInt()
        val minutes = seconds / 60
        val secs = seconds % 60
        tvTimer.text = String.format("%02d:%02d", minutes, secs)
        val progress = ((totalTimeInMillis - timeLeftInMillis) * 100 / totalTimeInMillis).toInt()
        progressTimer.progress = progress
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
