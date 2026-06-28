package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * 应用启动页（闪屏页）
 *
 * 作为应用入口 Activity，负责显示品牌启动画面，在短暂延迟后自动跳转至登录页。
 * 启动页用于展示应用 Logo 与品牌信息，提升用户体验；同时该期间可进行轻量初始化操作。
 *
 * 主要行为：
 * - 启用边到边显示，使内容延伸至系统栏区域
 * - 适配系统状态栏和导航栏的内边距
 * - 延迟 [SPLASH_DELAY] 毫秒后自动导航至 [LoginActivity]
 * - 跳转后调用 [finish] 关闭自身，防止用户按返回键回到启动页
 *
 * 布局资源: R.layout.activity_splash
 *
 * @see LoginActivity 登录页
 */
class SplashActivity : BaseActivity() {

    /**
     * 启动页停留延迟时间（单位：毫秒）
     *
     * 用于控制闪屏页显示时长。当前设置为 2000 毫秒（2 秒），
     * 可根据产品需求调整该值。
     */
    private val SPLASH_DELAY = 2000L

    /**
     * Activity 创建生命周期回调
     *
     * 在 Activity 首次创建时调用。执行以下初始化操作：
     * 1. 启用边到边显示模式
     * 2. 设置布局文件 [R.layout.activity_splash]
     * 3. 适配系统状态栏和导航栏的内边距，避免内容被遮挡
     * 4. 启动延迟定时器，到期后跳转至登录页
     *
     * @param savedInstanceState 保存的实例状态 Bundle，用于恢复之前的状态；首次创建时为 null
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // 启用边到边显示，内容延伸至系统栏
        setContentView(R.layout.activity_splash) // 设置启动页布局

        // 适配系统窗口内边距：顶部避开状态栏，底部避开导航栏
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.splash_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }

        // 延迟 SPLASH_DELAY 毫秒后跳转至登录页
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToLogin()
        }, SPLASH_DELAY)
    }

    /**
     * 导航至登录页
     *
     * 创建指向 [LoginActivity] 的显式 Intent，启动登录页 Activity，
     * 并立即调用 [finish] 关闭当前启动页。
     *
     * 调用 [finish] 的目的是从返回栈中移除启动页，使用户在登录页按返回键时
     * 不会回到启动页，而是退出应用。
     */
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish() // 关闭启动页，防止用户按返回键回到启动页
    }
}
