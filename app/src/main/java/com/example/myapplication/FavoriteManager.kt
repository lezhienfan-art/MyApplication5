package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences

/**
 * 收藏管理器 —— 以单例方式管理用户对课程的收藏操作（增、删、查、切换）。
 *
 * ## 存储机制
 * - 底层使用 [SharedPreferences] 持久化收藏数据。
 * - 收藏集合以 `Set<String>` 形式存储，键名为 `"favorite_courses"`。
 * - 每个已收藏课程的标识字符串由 [buildKey] 生成，格式为 `"title|categoryIndex"`，
 *   即课程标题与所属分类索引的组合，确保在标题可能重复的情况下仍能唯一识别。
 *
 * ## 使用方式
 * ```
 * // 添加收藏
 * FavoriteManager.addFavorite(context, course)
 *
 * // 取消收藏
 * FavoriteManager.removeFavorite(context, course)
 *
 * // 切换收藏状态
 * val isNowFavorited = FavoriteManager.toggleFavorite(context, course)
 *
 * // 判断是否已收藏
 * if (FavoriteManager.isFavorite(context, course)) { ... }
 *
 * // 获取当前所有已收藏的课程
 * val favList = FavoriteManager.getFavorites(context, allCourses)
 * ```
 *
 * @see TrainingCourse 被收藏的课程数据模型
 */
object FavoriteManager {

    /** SharedPreferences 文件名，用于存放收藏数据 */
    private const val PREF_NAME = "favorites"

    /** SharedPreferences 中存储收藏集合的键名 */
    private const val KEY_FAVORITES = "favorite_courses"

    /**
     * 获取用于读写收藏数据的 [SharedPreferences] 实例。
     *
     * @param context 应用上下文，用于获取 SharedPreferences。
     * @return 指向 `"favorites"` 文件的私有模式 SharedPreferences。
     */
    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    /**
     * 根据课程标题与所属分类索引生成唯一的存储标识。
     *
     * 标识格式为 `"title|categoryIndex"`，用于在 `Set<String>` 中进行精确查找和去重。
     *
     * @param title 课程标题，不能为空。
     * @param categoryIndex 课程所属分类的索引位置。
     * @return 由标题和分类索引拼接而成的唯一标识字符串。
     */
    private fun buildKey(title: String, categoryIndex: Int): String {
        return "$title|$categoryIndex" // 用竖线连接标题和分类索引
    }

    /**
     * 添加一个课程到收藏列表。
     *
     * 先从 SharedPreferences 中读取当前收藏集合，加入目标课程的标识后写回。
     * 若该课程已被收藏，则调用无副作用（Set 去重）。
     *
     * @param context 应用上下文，用于读写 SharedPreferences。
     * @param course 待收藏的 [TrainingCourse] 实例。
     */
    fun addFavorite(context: Context, course: TrainingCourse) {
        val prefs = getPrefs(context)
        // 读取已有收藏集合，若不存在则初始化为空可变集合
        val favorites = prefs.getStringSet(KEY_FAVORITES, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        favorites.add(buildKey(course.title, course.categoryIndex)) // 生成唯一标识并加入集合
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply() // 异步写回
    }

    /**
     * 从收藏列表中移除指定课程。
     *
     * 先从 SharedPreferences 读取收藏集合，移除目标课程的标识后写回。
     * 若该课程未被收藏，调用无副作用。
     *
     * @param context 应用上下文，用于读写 SharedPreferences。
     * @param course 待取消收藏的 [TrainingCourse] 实例。
     */
    fun removeFavorite(context: Context, course: TrainingCourse) {
        val prefs = getPrefs(context)
        // 读取已有收藏集合，若不存在则初始化为空可变集合
        val favorites = prefs.getStringSet(KEY_FAVORITES, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        favorites.remove(buildKey(course.title, course.categoryIndex)) // 移除目标课程标识
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply() // 异步写回
    }

    /**
     * 切换指定课程的收藏状态：已收藏则取消，未收藏则添加。
     *
     * 内部依赖于 [isFavorite] 做状态判断，再分别调用 [removeFavorite] 或 [addFavorite]。
     *
     * @param context 应用上下文，用于读写 SharedPreferences。
     * @param course 待切换收藏状态的 [TrainingCourse] 实例。
     * @return 切换后的收藏状态：`true` 表示课程当前已收藏，`false` 表示已取消收藏。
     */
    fun toggleFavorite(context: Context, course: TrainingCourse): Boolean {
        return if (isFavorite(context, course)) {
            removeFavorite(context, course) // 已收藏 → 取消收藏
            false // 返回"现在未收藏"
        } else {
            addFavorite(context, course) // 未收藏 → 添加收藏
            true  // 返回"现在已收藏"
        }
    }

    /**
     * 判断指定课程是否已被收藏。
     *
     * 从 SharedPreferences 中读取当前的收藏集合，检查目标课程的标识是否存在。
     *
     * @param context 应用上下文，用于读取 SharedPreferences。
     * @param course 待检查的 [TrainingCourse] 实例。
     * @return `true` 表示该课程已被收藏，`false` 表示未被收藏。
     */
    fun isFavorite(context: Context, course: TrainingCourse): Boolean {
        val prefs = getPrefs(context)
        // 读取收藏集合，若不存在则返回空集合
        val favorites = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
        return favorites.contains(buildKey(course.title, course.categoryIndex)) // 检查唯一标识是否在集合中
    }

    /**
     * 从全部课程列表中筛选出当前已收藏的课程。
     *
     * 先从 SharedPreferences 读取收藏标识集合，再遍历参数 [allCourses]，
     * 只保留那些标识存在于收藏集合中的课程。
     *
     * @param context 应用上下文，用于读取 SharedPreferences。
     * @param allCourses 完整的课程列表，通常由数据仓库提供。
     * @return 当前已收藏的课程子列表；若无收藏则返回空列表。
     */
    fun getFavorites(context: Context, allCourses: List<TrainingCourse>): List<TrainingCourse> {
        val prefs = getPrefs(context)
        // 读取收藏标识集合，若不存在则初始化为空集合
        val favorites = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
        return allCourses.filter { course ->
            // 保留那些其唯一标识存在于收藏集合中的课程
            favorites.contains(buildKey(course.title, course.categoryIndex))
        }
    }
}
