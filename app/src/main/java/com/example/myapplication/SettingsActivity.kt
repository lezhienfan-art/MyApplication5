package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.io.File

/**
 * 设置页面
 *
 * 功能:
 * - 头像设置（拍照 / 从相册选择）
 * - 个人信息编辑（用户名、性别、年龄）
 * - 关于（版本号、隐私政策）
 * - 退出登录
 */
class SettingsActivity : BaseActivity() {

    companion object {
        const val PREF_NAME = "user_prefs"
        const val KEY_USERNAME = "user_name"
        const val KEY_GENDER = "user_gender"
        const val KEY_AGE = "user_age"
        const val KEY_AVATAR_URI = "avatar_uri"
    }

    private lateinit var prefs: SharedPreferences
    private lateinit var tvUsernameValue: TextView
    private lateinit var tvGenderValue: TextView
    private lateinit var tvAgeValue: TextView
    private lateinit var ivAvatar: ImageView

    // 拍照临时文件 URI
    private var cameraImageUri: Uri? = null

    // ==================== Activity Result 回调 ====================

    /** 从相册选择 */
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { saveAvatarUri(it.toString()) }
    }

    /** 拍照 */
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            cameraImageUri?.let { saveAvatarUri(it.toString()) }
        }
    }

    /** 相机权限请求 */
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(this, "需要相机权限才能拍照", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        // 处理顶部状态栏
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, systemBars.bottom)
            insets
        }

        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE)
        initViews()
        loadUserInfo()
    }

    /**
     * 初始化视图
     */
    private fun initViews() {
        // 返回按钮
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        // 用户信息显示
        tvUsernameValue = findViewById(R.id.tv_username_value)
        tvGenderValue = findViewById(R.id.tv_gender_value)
        tvAgeValue = findViewById(R.id.tv_age_value)
        ivAvatar = findViewById(R.id.iv_avatar)

        // 获取 ripple 背景（代码中解析，避免 XML inflate 失败）
        val typedValue = TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true)

        // 点击头像 → 更换头像
        val itemAvatar = findViewById<View>(R.id.item_avatar)
        itemAvatar.setBackgroundResource(typedValue.resourceId)
        itemAvatar.setOnClickListener { showAvatarPicker() }

        // 点击编辑用户名
        val itemUsername = findViewById<View>(R.id.item_username)
        itemUsername.setBackgroundResource(typedValue.resourceId)
        itemUsername.setOnClickListener { showEditUsernameBottomSheet() }

        // 点击编辑性别
        val itemGender = findViewById<View>(R.id.item_gender)
        itemGender.setBackgroundResource(typedValue.resourceId)
        itemGender.setOnClickListener { showGenderBottomSheet() }

        // 点击编辑年龄
        val itemAge = findViewById<View>(R.id.item_age)
        itemAge.setBackgroundResource(typedValue.resourceId)
        itemAge.setOnClickListener { showEditAgeBottomSheet() }

        // 隐私政策
        val itemPrivacy = findViewById<View>(R.id.item_privacy)
        itemPrivacy.setBackgroundResource(typedValue.resourceId)
        itemPrivacy.setOnClickListener {
            Toast.makeText(this, getString(R.string.settings_privacy_msg), Toast.LENGTH_SHORT).show()
        }

        // 退出登录
        findViewById<View>(R.id.btn_logout).setOnClickListener { showLogoutConfirmDialog() }
    }

    /**
     * 加载用户信息
     */
    private fun loadUserInfo() {
        tvUsernameValue.text = prefs.getString(KEY_USERNAME, "FitLife 用户")
        tvGenderValue.text = prefs.getString(KEY_GENDER, getString(R.string.settings_gender_not_set))

        val age = prefs.getInt(KEY_AGE, 0)
        tvAgeValue.text = if (age > 0) "${age}岁" else getString(R.string.settings_age_not_set)

        // 加载头像
        loadAvatar()
    }

    // ==================== 头像设置 ====================

    /**
     * 显示头像选择底部弹出面板
     */
    private fun showAvatarPicker() {
        val dialog = BottomSheetDialog(this, R.style.Theme_FitLife_BottomSheet)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_avatar_picker, null)
        dialog.setContentView(dialogView)

        dialogView.findViewById<View>(R.id.option_camera).setOnClickListener {
            dialog.dismiss()
            checkCameraPermissionAndLaunch()
        }

        dialogView.findViewById<View>(R.id.option_gallery).setOnClickListener {
            dialog.dismiss()
            pickImageLauncher.launch("image/*")
        }

        dialogView.findViewById<View>(R.id.btn_cancel).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    /**
     * 检查相机权限并启动相机
     */
    private fun checkCameraPermissionAndLaunch() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    /**
     * 启动相机拍照
     */
    private fun launchCamera() {
        val imageFile = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "avatar_${System.currentTimeMillis()}.jpg")
        cameraImageUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", imageFile)
        takePictureLauncher.launch(cameraImageUri!!)
    }

    /**
     * 保存头像 URI
     */
    private fun saveAvatarUri(uriString: String) {
        prefs.edit().putString(KEY_AVATAR_URI, uriString).apply()
        loadAvatar()
        Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
    }

    /**
     * 加载并显示头像
     */
    private fun loadAvatar() {
        val uriString = prefs.getString(KEY_AVATAR_URI, null)
        if (uriString != null) {
            try {
                val uri = Uri.parse(uriString)
                ivAvatar.setImageURI(uri)
                ivAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
            } catch (e: Exception) {
                ivAvatar.setImageResource(R.drawable.shape_bg_avatar_large)
            }
        } else {
            ivAvatar.setImageResource(R.drawable.shape_bg_avatar_large)
        }
    }

    // ==================== 编辑用户名 ====================

    /**
     * 显示编辑用户名底部弹出面板
     */
    private fun showEditUsernameBottomSheet() {
        val dialog = BottomSheetDialog(this, R.style.Theme_FitLife_BottomSheet)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_username, null)
        dialog.setContentView(dialogView)

        val etUsername = dialogView.findViewById<EditText>(R.id.et_username)
        val tvCharCount = dialogView.findViewById<TextView>(R.id.tv_char_count)
        val btnCancel = dialogView.findViewById<TextView>(R.id.btn_cancel)
        val btnSave = dialogView.findViewById<TextView>(R.id.btn_save)

        // 填充当前用户名
        val currentName = prefs.getString(KEY_USERNAME, "") ?: ""
        etUsername.setText(currentName)
        etUsername.setSelection(currentName.length)
        tvCharCount.text = "${currentName.length}/20"

        // 监听输入字数
        etUsername.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val len = s?.length ?: 0
                tvCharCount.text = "$len/20"
                if (len > 20) {
                    etUsername.text?.delete(20, len)
                }
            }
        })

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val newName = etUsername.text.toString().trim()
            if (newName.isNotEmpty()) {
                prefs.edit().putString(KEY_USERNAME, newName).apply()
                tvUsernameValue.text = newName
                Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "用户名不能为空", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    // ==================== 选择性别 ====================

    /**
     * 显示选择性别底部弹出面板
     */
    private fun showGenderBottomSheet() {
        val dialog = BottomSheetDialog(this, R.style.Theme_FitLife_BottomSheet)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_gender, null)
        dialog.setContentView(dialogView)

        val optionMale = dialogView.findViewById<View>(R.id.option_male)
        val optionFemale = dialogView.findViewById<View>(R.id.option_female)
        val optionSecret = dialogView.findViewById<View>(R.id.option_secret)

        val checkMale = dialogView.findViewById<ImageView>(R.id.check_male)
        val checkFemale = dialogView.findViewById<ImageView>(R.id.check_female)
        val checkSecret = dialogView.findViewById<ImageView>(R.id.check_secret)

        val genders = listOf(
            getString(R.string.settings_gender_male),
            getString(R.string.settings_gender_female),
            getString(R.string.settings_gender_secret)
        )
        val currentGender = prefs.getString(KEY_GENDER, "") ?: ""

        val textMale = (optionMale as android.widget.LinearLayout).getChildAt(0) as TextView
        val textFemale = (optionFemale as android.widget.LinearLayout).getChildAt(0) as TextView
        val textSecret = (optionSecret as android.widget.LinearLayout).getChildAt(0) as TextView

        fun updateSelection(selected: String) {
            val accentColor = ContextCompat.getColor(this, R.color.icon_accent)
            val primaryColor = ContextCompat.getColor(this, R.color.text_primary)
            checkMale.visibility = View.GONE
            checkFemale.visibility = View.GONE
            checkSecret.visibility = View.GONE
            textMale.setTextColor(primaryColor)
            textFemale.setTextColor(primaryColor)
            textSecret.setTextColor(primaryColor)

            when (selected) {
                genders[0] -> { checkMale.visibility = View.VISIBLE; textMale.setTextColor(accentColor) }
                genders[1] -> { checkFemale.visibility = View.VISIBLE; textFemale.setTextColor(accentColor) }
                genders[2] -> { checkSecret.visibility = View.VISIBLE; textSecret.setTextColor(accentColor) }
            }
        }

        updateSelection(currentGender)

        fun selectAndDismiss(gender: String) {
            prefs.edit().putString(KEY_GENDER, gender).apply()
            tvGenderValue.text = gender
            Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        optionMale.setOnClickListener { selectAndDismiss(genders[0]) }
        optionFemale.setOnClickListener { selectAndDismiss(genders[1]) }
        optionSecret.setOnClickListener { selectAndDismiss(genders[2]) }

        dialog.show()
    }

    // ==================== 编辑年龄 ====================

    /**
     * 显示编辑年龄底部弹出面板 - 滑动选择
     */
    private fun showEditAgeBottomSheet() {
        val dialog = BottomSheetDialog(this, R.style.Theme_FitLife_BottomSheet)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_age, null)
        dialog.setContentView(dialogView)

        val tvAgeDisplay = dialogView.findViewById<TextView>(R.id.tv_age_display)
        val seekbarAge = dialogView.findViewById<SeekBar>(R.id.seekbar_age)
        val btnCancel = dialogView.findViewById<TextView>(R.id.btn_cancel)
        val btnConfirm = dialogView.findViewById<TextView>(R.id.btn_confirm)

        val currentAge = prefs.getInt(KEY_AGE, 25).coerceIn(10, 110)
        seekbarAge.progress = currentAge
        tvAgeDisplay.text = currentAge.toString()

        seekbarAge.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvAgeDisplay.text = progress.toString()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnConfirm.setOnClickListener {
            val age = seekbarAge.progress
            prefs.edit().putInt(KEY_AGE, age).apply()
            tvAgeValue.text = "${age}岁"
            Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    // ==================== 退出登录 ====================

    private fun showLogoutConfirmDialog() {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.settings_logout_confirm))
            .setPositiveButton(getString(R.string.settings_logout_confirm_yes)) { _, _ -> performLogout() }
            .setNegativeButton(getString(R.string.settings_logout_confirm_no), null)
            .show()
    }

    private fun performLogout() {
        val loginPrefs = getSharedPreferences("login_prefs", MODE_PRIVATE)
        loginPrefs.edit().clear().apply()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
