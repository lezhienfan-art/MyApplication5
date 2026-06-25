package com.example.myapplication

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * 基础 Activity - 统一管理页面转场动画
 *
 * 所有 Activity 继承此类，自动获得左右滑动转场效果：
 * - 打开新页面：新页面从右滑入，旧页面向左微移
 * - 返回旧页面：旧页面从左滑回，当前页面向右滑出
 */
open class BaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 进入动画
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    override fun finish() {
        super.finish()
        // 退出动画
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
