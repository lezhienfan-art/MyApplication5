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
 * 登录页 - 用户登录界面
 *
 * 功能:
 * - 显示登录表单（账号、密码）
 * - 处理登录逻辑
 * - 跳转到主页
 * - 第三方登录入口
 */
class LoginActivity : BaseActivity() {

    // 视图组件
    private lateinit var etAccount: EditText
    private lateinit var etPassword: EditText
    private lateinit var ivLoginBtn: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // 处理系统状态栏
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.iv_background)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }

        initViews()
    }

    /**
     * 初始化视图组件
     */
    private fun initViews() {
        // 输入框
        etAccount = findViewById(R.id.et_account)
        etPassword = findViewById(R.id.et_password)

        // 登录按钮
        ivLoginBtn = findViewById(R.id.iv_login_btn)
        ivLoginBtn.setOnClickListener {
            handleLogin()
        }

        // 注册按钮
        findViewById<TextView>(R.id.tv_register).setOnClickListener {
            Toast.makeText(this, getString(R.string.login_developing), Toast.LENGTH_SHORT).show()
        }

        // QQ登录
        findViewById<ImageView>(R.id.iv_qq_login).setOnClickListener {
            Toast.makeText(this, getString(R.string.toast_coming_soon, getString(R.string.login_qq)), Toast.LENGTH_SHORT).show()
        }

        // 微信登录
        findViewById<ImageView>(R.id.iv_wechat_login).setOnClickListener {
            Toast.makeText(this, getString(R.string.toast_coming_soon, getString(R.string.login_wechat)), Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 处理登录逻辑
     */
    private fun handleLogin() {
        val account = etAccount.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // 验证输入
        if (account.isEmpty()) {
            Toast.makeText(this, getString(R.string.login_error_empty_account), Toast.LENGTH_SHORT).show()
            etAccount.requestFocus()
            return
        }

        if (password.isEmpty()) {
            Toast.makeText(this, getString(R.string.login_error_empty_password), Toast.LENGTH_SHORT).show()
            etPassword.requestFocus()
            return
        }

        // 模拟登录验证（这里简化处理，任意账号密码都可以登录）
        if (account.isNotEmpty() && password.isNotEmpty()) {
            // 登录成功
            Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show()

            // 跳转到主页
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            // 登录失败
            Toast.makeText(this, getString(R.string.login_error_credentials), Toast.LENGTH_SHORT).show()
        }
    }
}
