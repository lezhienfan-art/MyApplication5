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
 * 训练历史页面
 *
 * 功能:
 * - 显示统计概览（训练次数、累计时长、累计热量）
 * - 展示训练记录列表
 * - 空状态提示
 */
class TrainingHistoryActivity : BaseActivity() {

    companion object {
        const val PREF_NAME = "training_history"
        const val KEY_RECORDS = "records"
    }

    private lateinit var rvHistory: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var tvTotalCount: TextView
    private lateinit var tvTotalDuration: TextView
    private lateinit var tvTotalCalories: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_training_history)

        // 处理顶部状态栏
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
            insets
        }

        initViews()
        loadData()
    }

    /**
     * 初始化视图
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
     * 加载训练记录数据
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
     * 更新统计概览
     */
    private fun updateStats(records: List<TrainingRecord>) {
        tvTotalCount.text = records.size.toString()
        tvTotalDuration.text = records.sumOf { it.durationMinutes }.toString()
        tvTotalCalories.text = records.sumOf { it.calories }.toString()
    }

    /**
     * 从 SharedPreferences 加载训练记录
     * 若无记录则填充示例数据
     */
    private fun loadRecords(): List<TrainingRecord> {
        val prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE)
        val data = prefs.getString(KEY_RECORDS, null)

        if (data != null) {
            return parseRecords(data)
        }

        // 无记录时填充示例数据
        val sampleRecords = getSampleRecords()
        saveRecords(prefs, sampleRecords)
        return sampleRecords
    }

    /**
     * 保存训练记录到 SharedPreferences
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
     * 解析记录字符串
     * 格式: "title|level|duration|calories|date|category;..."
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
     * 示例训练记录数据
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
