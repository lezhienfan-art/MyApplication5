package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences

/**
 * 收藏管理器 - 管理课程收藏的增删查
 *
 * 存储格式: SharedPreferences 中以 Set<String> 保存收藏课程的唯一标识
 * 标识格式: "title|categoryIndex"
 */
object FavoriteManager {

    private const val PREF_NAME = "favorites"
    private const val KEY_FAVORITES = "favorite_courses"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    /**
     * 生成课程唯一标识
     */
    private fun buildKey(title: String, categoryIndex: Int): String {
        return "$title|$categoryIndex"
    }

    /**
     * 添加收藏
     */
    fun addFavorite(context: Context, course: TrainingCourse) {
        val prefs = getPrefs(context)
        val favorites = prefs.getStringSet(KEY_FAVORITES, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        favorites.add(buildKey(course.title, course.categoryIndex))
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply()
    }

    /**
     * 取消收藏
     */
    fun removeFavorite(context: Context, course: TrainingCourse) {
        val prefs = getPrefs(context)
        val favorites = prefs.getStringSet(KEY_FAVORITES, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        favorites.remove(buildKey(course.title, course.categoryIndex))
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply()
    }

    /**
     * 切换收藏状态
     * @return true=已收藏, false=已取消收藏
     */
    fun toggleFavorite(context: Context, course: TrainingCourse): Boolean {
        return if (isFavorite(context, course)) {
            removeFavorite(context, course)
            false
        } else {
            addFavorite(context, course)
            true
        }
    }

    /**
     * 检查是否已收藏
     */
    fun isFavorite(context: Context, course: TrainingCourse): Boolean {
        val prefs = getPrefs(context)
        val favorites = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
        return favorites.contains(buildKey(course.title, course.categoryIndex))
    }

    /**
     * 获取所有收藏课程
     * 从全部课程数据中筛选出已收藏的课程
     */
    fun getFavorites(context: Context, allCourses: List<TrainingCourse>): List<TrainingCourse> {
        val prefs = getPrefs(context)
        val favorites = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
        return allCourses.filter { course ->
            favorites.contains(buildKey(course.title, course.categoryIndex))
        }
    }
}
