package com.example.myapplication

import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * 训练历史页面 Activity。
 *
 * 用于展示用户的训练记录概览和历史列表，涵盖以下功能：
 * - **统计概览**：在页面顶部以卡片形式展示训练总次数、累计训练时长（分钟）和累计消耗热量（千卡）。
 * - **训练记录列表**：通过 [RecyclerView] 展示按时间倒序排列的历史训练记录，
 *   每条记录包含课程标题、难度等级、时长、消耗热量、日期等信息。
 * - **空状态提示**：当没有任何训练记录时，显示空状态视图。
 *
 * 训练记录数据通过 SharedPreferences 持久化存储，
 * 以自定义的字符串格式序列化（`title|level|duration|calories|date|category;...`）。
 * 首次进入时若无记录，会自动填充示例数据以便预览。
 *
 * 继承自 [BaseActivity]。
 *
 * @property rvHistory 展示训练记录列表的 RecyclerView
 * @property layoutEmpty 无记录时显示的空状态布局容器
 * @property tvTotalCount 显示训练总次数的 TextView
 * @property tvTotalDuration 显示累计训练时长的 TextView
 * @property tvTotalCalories 显示累计消耗热量的 TextView
 *
 * @see TrainingRecord 训练记录数据类
 * @see TrainingHistoryAdapter 训练记录列表适配器
 */
class TrainingHistoryActivity : BaseActivity() {

    /**
     * 伴生对象：定义 SharedPreferences 存储相关常量。
     *
     * @property PREF_NAME SharedPreferences 文件名
     * @property KEY_RECORDS 训练记录序列化字符串的存储键
     */
    companion object {
        /** SharedPreferences 文件名 */
        const val PREF_NAME = "training_history"
        /** 训练记录存储键 */
        const val KEY_RECORDS = "records"
    }

    /** 训练记录 RecyclerView */
    private lateinit var rvHistory: RecyclerView
    /** 空状态布局 */
    private lateinit var layoutEmpty: LinearLayout
    /** 总训练次数显示 */
    private lateinit var tvTotalCount: TextView
    /** 累计时长显示 */
    private lateinit var tvTotalDuration: TextView
    /** 累计热量显示 */
    private lateinit var tvTotalCalories: TextView

    /**
     * Activity 创建生命周期回调。
     *
     * 执行以下初始化：
     * 1. 启用边到边显示。
     * 2. 加载 `activity_training_history` 布局。
     * 3. 为顶部 header 设置系统栏内边距。
     * 4. 调用 [initViews] 初始化 RecyclerView 和返回按钮。
     * 5. 调用 [loadData] 加载训练记录并更新统计。
     *
     * @param savedInstanceState Activity 重建时的状态数据
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_training_history)

        // 处理顶部状态栏内边距
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        initViews()
        loadData()
    }

    /**
     * 初始化视图组件。
     *
     * 绑定逻辑：
     * - **返回按钮** (`iv_back`)：关闭当前页面。
     * - 获取各显示控件（RecyclerView、空状态容器、统计 TextView）的引用。
     * - 为 RecyclerView 设置 [LinearLayoutManager] 实现垂直列表布局。
     */
    private fun initViews() {
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        rvHistory = findViewById(R.id.rv_history)
        layoutEmpty = findViewById(R.id.layout_empty)
        tvTotalCount = findViewById(R.id.tv_total_count)
        tvTotalDuration = findViewById(R.id.tv_total_duration)
        tvTotalCalories = findViewById(R.id.tv_total_calories)

        rvHistory.layoutManager = LinearLayoutManager(this)
    }

    /**
     * 加载训练记录数据并更新界面。
     *
     * 流程：
     * 1. 通过 [loadRecords] 获取训练记录列表。
     * 2. 如果列表为空：隐藏 RecyclerView，显示空状态视图。
     * 3. 如果列表非空：显示 RecyclerView，隐藏空状态视图，
     *    并通过 [TrainingHistoryAdapter] 绑定数据。
     * 4. 调用 [updateStats] 更新顶部统计概览。
     */
    private fun loadData() {
        val records = loadRecords()

        if (records.isEmpty()) {
            // 显示空状态
            rvHistory.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        } else {
            // 显示列表
            rvHistory.visibility = View.VISIBLE
            layoutEmpty.visibility = View.GONE
            rvHistory.adapter = TrainingHistoryAdapter(records)
        }

        // 更新统计
        updateStats(records)
    }

    /**
     * 根据训练记录列表更新顶部的统计概览数值。
     *
     * @param records 当前展示的训练记录列表，用于累加计算统计数据
     */
    private fun updateStats(records: List<TrainingRecord>) {
        // 总次数：直接取列表大小
        tvTotalCount.text = records.size.toString()
        // 累计时长：对所有记录的 durationMinutes 求和
        tvTotalDuration.text = records.sumOf { it.durationMinutes }.toString()
        // 累计热量：对所有记录的 calories 求和
        tvTotalCalories.text = records.sumOf { it.calories }.toString()
    }

    /**
     * 从 SharedPreferences 加载训练记录列表。
     *
     * 如果 SharedPreferences 中没有数据（首次使用），则生成示例数据
     * 并自动保存到 SharedPreferences，以便用户预览功能效果。
     *
     * @return 训练记录列表，保证非 null
     */
    private fun loadRecords(): List<TrainingRecord> {
        val prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE)
        val data = prefs.getString(KEY_RECORDS, null)

        if (data != null) {
            // 有已保存的数据，解析后返回
            return parseRecords(data)
        }

        // 无记录时填充示例数据
        val sampleRecords = getSampleRecords()
        saveRecords(prefs, sampleRecords)
        return sampleRecords
    }

    /**
     * 将训练记录列表序列化并保存到 SharedPreferences。
     *
     * 序列化格式：每条记录的字段用 `|` 分隔，记录之间用 `;` 分隔。
     * 示例：`"胸肌塑形训练|1|20|120|6月13日|0;核心强化训练|2|15|90|6月12日|4"`
     *
     * @param prefs 用于存储的 SharedPreferences 实例
     * @param records 待保存的训练记录列表
     */
    private fun saveRecords(prefs: SharedPreferences, records: List<TrainingRecord>) {
        val sb = StringBuilder()
        records.forEachIndexed { index, r ->
            if (index > 0) sb.append(";")
            sb.append("${r.title}|${r.level}|${r.durationMinutes}|${r.calories}|${r.date}|${r.categoryIndex}")
        }
        prefs.edit().putString(KEY_RECORDS, sb.toString()).apply()
    }

    /**
     * 解析序列化的训练记录字符串，还原为 [TrainingRecord] 对象列表。
     *
     * 解析格式：`"title|level|duration|calories|date|category;..."`
     * - 每条记录的 6 个字段用 `|` 分隔，依次对应标题、等级、时长、热量、日期、分类索引。
     * - 多条记录用 `;` 分隔。
     * - 字段解析失败的记录会被过滤掉（通过 [mapNotNull]）。
     *
     * @param data 序列化的训练记录字符串
     * @return 解析得到的训练记录列表，如果 data 为空则返回空列表
     */
    private fun parseRecords(data: String): List<TrainingRecord> {
        if (data.isBlank()) return emptyList()
        return data.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size == 6) {
                TrainingRecord(
                    title = parts[0],
                    level = parts[1].toIntOrNull() ?: 1,
                    durationMinutes = parts[2].toIntOrNull() ?: 0,
                    calories = parts[3].toIntOrNull() ?: 0,
                    date = parts[4],
                    categoryIndex = parts[5].toIntOrNull() ?: 0
                )
            } else null
        }
    }

    /**
     * 生成一组硬编码的示例训练记录，供首次使用时预览。
     *
     * 覆盖了多个训练类别和时间点，展示完整的功能效果。
     *
     * @return 包含 10 条示例 [TrainingRecord] 的不可变列表
     */
    private fun getSampleRecords(): List<TrainingRecord> = listOf(
        TrainingRecord("胸肌塑形训练", 1, 20, 120, "6月13日", 0),
        TrainingRecord("核心强化训练", 2, 15, 90, "6月12日", 4),
        TrainingRecord("背部力量进阶", 2, 25, 180, "6月11日", 1),
        TrainingRecord("腿部力量训练", 2, 25, 180, "6月10日", 6),
        TrainingRecord("肩部塑形训练", 1, 18, 100, "6月9日", 2),
        TrainingRecord("全身燃脂训练", 3, 30, 250, "6月8日", 7),
        TrainingRecord("手臂塑形训练", 1, 15, 80, "6月7日", 3),
        TrainingRecord("臀部塑形训练", 1, 20, 120, "6月6日", 5),
        TrainingRecord("胸部力量提升", 2, 25, 150, "6月5日", 0),
        TrainingRecord("腹肌塑形训练", 1, 12, 70, "6月4日", 4),
    )
}
