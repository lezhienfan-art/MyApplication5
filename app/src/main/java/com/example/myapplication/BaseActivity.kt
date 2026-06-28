package com.example.myapplication

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * 基础 Activity 基类 —— 统一管理所有页面的进出转场动画。
 *
 * 所有子类 Activity 应继承本类，从而自动获得一致的左右滑动转场效果：
 * - **打开新页面时**：新页面从右侧滑入，当前（旧）页面向左侧微移。
 * - **关闭/返回时**：当前页面从左侧滑回，下方旧页面从左侧显现的同时当前页面向右滑出。
 *
 * 使用方式：
 * ```
 * class SomeActivity : BaseActivity() { ... }
 * ```
 *
 * @see AppCompatActivity 父类，提供标准的 Activity 生命周期与兼容性支持。
 */
open class BaseActivity : AppCompatActivity() {

    /**
     * Activity 创建时的生命周期回调。
     *
     * 在父类完成视图与状态恢复后，立即应用**入场转场动画**：
     * - 新页面从右侧滑入（[R.anim.slide_in_right]）
     * - 旧页面向左侧滑出（[R.anim.slide_out_left]）
     *
     * @param savedInstanceState 上次销毁时保存的实例状态；若为全新创建则为 `null`。
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 设置入场转场动画：新页面从右滑入，旧页面向左微移
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    /**
     * 当前 Activity 结束时的回调。
     *
     * 在调用父类 finish 之后，立即应用**出场转场动画**：
     * - 旧页面从左侧滑回（[R.anim.slide_in_left]）
     * - 当前页面向右侧滑出（[R.anim.slide_out_right]）
     */
    override fun finish() {
        super.finish()
        // 设置出场转场动画：旧页面从左滑回，当前页面向右滑出
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
