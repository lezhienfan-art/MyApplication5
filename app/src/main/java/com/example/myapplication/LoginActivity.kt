package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * 用户登录页 Activity
 *
 * 提供用户登录界面，包含账号密码输入、登录验证、第三方登录入口等功能。
 * 登录成功后跳转至主页 [MainActivity]，同时从返回栈中移除当前登录页。
 *
 * 主要功能模块：
 * - 账号与密码输入框，支持空值校验与焦点提示
 * - 登录按钮触发 [handleLogin] 验证流程
 * - 注册入口（当前为占位，显示开发中提示）
 * - 第三方登录入口：QQ 登录、微信登录（当前为占位）
 * - 边到边显示，适配系统状态栏内边距
 *
 * 布局资源: R.layout.activity_login
 *
 * @see MainActivity 主页
 */
class LoginActivity : BaseActivity() {

    // ==================== 视图组件 ====================

    /** 账号输入框，用于用户输入登录账号 */
    private lateinit var etAccount: EditText

    /** 密码输入框，用于用户输入登录密码 */
    private lateinit var etPassword: EditText

    /** 登录按钮（图片按钮），点击触发登录逻辑 */
    private lateinit var ivLoginBtn: ImageView

    // ==================== 生命周期方法 ====================

    /**
     * Activity 创建生命周期回调
     *
     * 初始化登录页面的布局与视图组件。执行步骤：
     * 1. 启用边到边显示模式
     * 2. 设置布局文件 [R.layout.activity_login]
     * 3. 适配系统状态栏和导航栏的内边距到背景 ImageView
     * 4. 调用 [initViews] 初始化所有视图组件及其点击事件
     *
     * @param savedInstanceState 保存的实例状态 Bundle，首次创建时为 null
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // 启用边到边显示
        setContentView(R.layout.activity_login) // 设置登录页布局

        // 适配系统窗口内边距：背景图顶部避开状态栏，底部避开导航栏
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.iv_background)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }

        initViews() // 初始化视图组件与事件绑定
    }

    // ==================== 初始化方法 ====================

    /**
     * 初始化视图组件及事件绑定
     *
     * 该方法完成以下工作：
     * 1. 通过 [findViewById] 获取输入框和登录按钮的引用
     * 2. 为登录按钮设置点击监听，触发 [handleLogin] 登录验证流程
     * 3. 为注册按钮设置点击监听，当前显示"功能开发中"Toast 提示
     * 4. 为 QQ 登录按钮设置点击监听，当前显示"即将上线"Toast 提示
     * 5. 为微信登录按钮设置点击监听，当前显示"即将上线"Toast 提示
     *
     * 所有字符串资源均通过 [getString] 从 strings.xml 获取，支持国际化。
     */
    private fun initViews() {
        // 初始化输入框引用
        etAccount = findViewById(R.id.et_account)
        etPassword = findViewById(R.id.et_password)

        // 登录按钮点击事件
        ivLoginBtn = findViewById(R.id.iv_login_btn)
        ivLoginBtn.setOnClickListener {
            handleLogin() // 委托至登录验证方法
        }

        // 注册按钮点击事件（功能未实现，显示提示）
        findViewById<TextView>(R.id.tv_register).setOnClickListener {
            Toast.makeText(this, getString(R.string.login_developing), Toast.LENGTH_SHORT).show()
        }

        // QQ 第三方登录点击事件（功能未实现，显示提示）
        findViewById<ImageView>(R.id.iv_qq_login).setOnClickListener {
            Toast.makeText(this, getString(R.string.toast_coming_soon, getString(R.string.login_qq)), Toast.LENGTH_SHORT).show()
        }

        // 微信第三方登录点击事件（功能未实现，显示提示）
        findViewById<ImageView>(R.id.iv_wechat_login).setOnClickListener {
            Toast.makeText(this, getString(R.string.toast_coming_soon, getString(R.string.login_wechat)), Toast.LENGTH_SHORT).show()
        }
    }

    // ==================== 业务逻辑方法 ====================

    /**
     * 处理登录逻辑
     *
     * 执行完整的登录验证流程：
     * 1. 从 [etAccount] 获取账号文本并去除首尾空白
     * 2. 从 [etPassword] 获取密码文本并去除首尾空白
     * 3. 校验账号是否为空：若为空则显示错误提示并将焦点移至账号输入框，方法提前返回
     * 4. 校验密码是否为空：若为空则显示错误提示并将焦点移至密码输入框，方法提前返回
     * 5. 模拟登录验证：当前实现中，只要账号和密码均非空即视为登录成功
     * 6. 登录成功后显示成功 Toast，创建 Intent 跳转至 [MainActivity]，
     *    设置 FLAG_ACTIVITY_NEW_TASK 和 FLAG_ACTIVITY_CLEAR_TASK 标志以清空返回栈
     * 7. 登录失败则显示凭据错误 Toast 提示
     *
     * 注意：当前为简化实现，未与服务端进行实际的账号密码验证。
     * 后续可在此方法中对接后端认证接口，替换模拟逻辑。
     */
    private fun handleLogin() {
        val account = etAccount.text.toString().trim() // 获取账号，去除首尾空白
        val password = etPassword.text.toString().trim() // 获取密码，去除首尾空白

        // 校验：账号不能为空
        if (account.isEmpty()) {
            Toast.makeText(this, getString(R.string.login_error_empty_account), Toast.LENGTH_SHORT).show()
            etAccount.requestFocus() // 将焦点移至账号输入框，方便用户直接输入
            return
        }

        // 校验：密码不能为空
        if (password.isEmpty()) {
            Toast.makeText(this, getString(R.string.login_error_empty_password), Toast.LENGTH_SHORT).show()
            etPassword.requestFocus() // 将焦点移至密码输入框，方便用户直接输入
            return
        }

        // 模拟登录验证（简化处理：任意非空账号密码均可登录成功）
        if (account.isNotEmpty() && password.isNotEmpty()) {
            // 登录成功：显示成功提示
            Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show()

            // 跳转至主页，清空返回栈防止用户按返回键回到登录页
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            // 登录失败：显示凭据错误提示
            Toast.makeText(this, getString(R.string.login_error_credentials), Toast.LENGTH_SHORT).show()
        }
    }
}
