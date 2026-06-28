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
 * 设置页面 Activity。
 *
 * 为用户提供个人信息管理和应用设置的入口，包含以下功能模块：
 * - **头像设置**：支持拍照（调用系统相机）和从相册中选择两种方式更换头像。
 * - **个人信息编辑**：支持编辑用户名（20 字限制）、选择性别（男/女/保密）、设置年龄（10-110 岁滑动选择）。
 * - **关于**：展示版本号信息、跳转隐私政策页面。
 * - **退出登录**：清除登录状态并跳转回登录页。
 *
 * 所有用户设置数据通过 SharedPreferences 持久化存储，
 * 键名定义在 [Companion] 对象中。
 *
 * 继承自 [BaseActivity]，复用公共基础逻辑。
 *
 * @property prefs 用户偏好设置的 SharedPreferences 实例，在 [onCreate] 中初始化
 * @property tvUsernameValue 显示当前用户名的 TextView
 * @property tvGenderValue 显示当前性别的 TextView
 * @property tvAgeValue 显示当前年龄的 TextView
 * @property ivAvatar 显示当前头像的 ImageView
 * @property cameraImageUri 拍照时生成的临时图片文件 URI，拍照成功后用于保存头像
 *
 * @see BaseActivity
 * @see PersonalActivity
 */
class SettingsActivity : BaseActivity() {

    /**
     * 伴生对象：定义 SharedPreferences 相关常量。
     *
     * @property PREF_NAME SharedPreferences 文件名
     * @property KEY_USERNAME 用户名的存储键
     * @property KEY_GENDER 性别的存储键
     * @property KEY_AGE 年龄的存储键
     * @property KEY_AVATAR_URI 头像 URI 的存储键
     */
    companion object {
        /** SharedPreferences 文件名 */
        const val PREF_NAME = "user_prefs"
        /** 用户名键 */
        const val KEY_USERNAME = "user_name"
        /** 性别键 */
        const val KEY_GENDER = "user_gender"
        /** 年龄键 */
        const val KEY_AGE = "user_age"
        /** 头像 URI 键 */
        const val KEY_AVATAR_URI = "avatar_uri"
    }

    /** 用户偏好设置的 SharedPreferences 实例 */
    private lateinit var prefs: SharedPreferences
    /** 用户名显示控件 */
    private lateinit var tvUsernameValue: TextView
    /** 性别显示控件 */
    private lateinit var tvGenderValue: TextView
    /** 年龄显示控件 */
    private lateinit var tvAgeValue: TextView
    /** 头像显示控件 */
    private lateinit var ivAvatar: ImageView

    /** 拍照时用于存储临时图片文件的 URI，拍照成功后写入 SharedPreferences */
    private var cameraImageUri: Uri? = null

    // ==================== Activity Result 回调 ====================

    /**
     * 从系统相册选择图片的 Activity Result Launcher。
     *
     * 使用 [ActivityResultContracts.GetContent] 契约，允许用户选择任意 `image/*` 类型的内容。
     * 选择成功后调用 [saveAvatarUri] 保存头像 URI。
     */
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { saveAvatarUri(it.toString()) }
    }

    /**
     * 调用系统相机拍照的 Activity Result Launcher。
     *
     * 使用 [ActivityResultContracts.TakePicture] 契约。
     * 拍照成功后，通过 [cameraImageUri] 获取临时文件的 URI 并调用 [saveAvatarUri] 保存。
     *
     * @param success 拍照是否成功
     */
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            cameraImageUri?.let { saveAvatarUri(it.toString()) }
        }
    }

    /**
     * 请求相机权限的 Activity Result Launcher。
     *
     * 使用 [ActivityResultContracts.RequestPermission] 契约请求 `CAMERA` 权限。
     * 权限被授予后自动调用 [launchCamera] 打开相机；被拒绝则弹出 Toast 提示。
     *
     * @param granted 权限是否被用户授予
     */
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(this, "需要相机权限才能拍照", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Activity 创建生命周期回调。
     *
     * 执行以下初始化流程：
     * 1. 启用边到边显示。
     * 2. 加载 `activity_settings` 布局。
     * 3. 为顶部 header 设置系统窗口内边距。
     * 4. 初始化 SharedPreferences 实例。
     * 5. 调用 [initViews] 绑定 UI 事件。
     * 6. 调用 [loadUserInfo] 从 SharedPreferences 加载并显示当前用户信息。
     *
     * @param savedInstanceState 如果 Activity 是重建的，包含之前保存的状态；否则为 null
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        // 处理顶部状态栏内边距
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
     * 初始化所有视图组件，绑定各设置项的点击事件。
     *
     * 绑定逻辑：
     * - **返回按钮** (`iv_back`)：关闭当前页面。
     * - **头像设置项** (`item_avatar`)：点击调用 [showAvatarPicker] 弹出选择面板。
     * - **用户名编辑项** (`item_username`)：点击调用 [showEditUsernameBottomSheet]。
     * - **性别选择项** (`item_gender`)：点击调用 [showGenderBottomSheet]。
     * - **年龄编辑项** (`item_age`)：点击调用 [showEditAgeBottomSheet]。
     * - **隐私政策项** (`item_privacy`)：点击弹出 Toast 提示信息。
     * - **退出登录按钮** (`btn_logout`)：点击调用 [showLogoutConfirmDialog]。
     *
     * 所有可点击项均预先绑定 Android 系统的 ripple 触摸反馈背景。
     */
    private fun initViews() {
        // 返回按钮
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        // 用户信息显示：将布局中的控件与成员变量绑定
        tvUsernameValue = findViewById(R.id.tv_username_value)
        tvGenderValue = findViewById(R.id.tv_gender_value)
        tvAgeValue = findViewById(R.id.tv_age_value)
        ivAvatar = findViewById(R.id.iv_avatar)

        // 获取 ripple 背景（代码中解析，避免 XML inflate 时找不到属性的问题）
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
     * 从 SharedPreferences 加载并显示当前用户的所有信息。
     *
     * 加载内容包括：用户名、性别、年龄和头像。
     * 年龄为 0 时显示"未设置"文本。
     *
     * @see loadAvatar 头像加载子方法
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
     * 显示头像选择底部弹出面板（BottomSheetDialog）。
     *
     * 面板包含三个选项：
     * - **拍照**：检查相机权限后调用系统相机。
     * - **从相册选择**：调用系统图片选择器。
     * - **取消**：关闭面板。
     *
     * 使用 `R.style.Theme_FitLife_BottomSheet` 自定义样式。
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
     * 检查相机权限状态并根据结果决定下一步操作。
     *
     * - 如果相机权限已被授予，直接调用 [launchCamera] 打开相机。
     * - 如果未被授予，通过 [cameraPermissionLauncher] 发起权限请求，
     *   用户同意后会在回调中自动调用 [launchCamera]。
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
     * 启动系统相机拍照。
     *
     * 创建一个以当前时间戳命名的临时图片文件，存放在应用的外部私有图片目录中。
     * 通过 [FileProvider] 生成安全的 content URI 并传递给相机应用。
     * 拍照结果由 [takePictureLauncher] 处理。
     */
    private fun launchCamera() {
        val imageFile = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "avatar_${System.currentTimeMillis()}.jpg")
        cameraImageUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", imageFile)
        takePictureLauncher.launch(cameraImageUri!!)
    }

    /**
     * 将头像 URI 字符串保存到 SharedPreferences 并刷新界面显示。
     *
     * @param uriString 头像图片的 URI 字符串表示
     */
    private fun saveAvatarUri(uriString: String) {
        prefs.edit().putString(KEY_AVATAR_URI, uriString).apply()
        loadAvatar()
        Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
    }

    /**
     * 从 SharedPreferences 加载头像 URI 并显示到 ImageView。
     *
     * 如果 URI 为空或解析失败，则使用默认占位图 `shape_bg_avatar_large`。
     * 成功加载后 scaleType 设为 [ImageView.ScaleType.CENTER_CROP]。
     */
    private fun loadAvatar() {
        val uriString = prefs.getString(KEY_AVATAR_URI, null)
        if (uriString != null) {
            try {
                val uri = Uri.parse(uriString)
                ivAvatar.setImageURI(uri)
                ivAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
            } catch (e: Exception) {
                // 解析失败，使用默认占位图
                ivAvatar.setImageResource(R.drawable.shape_bg_avatar_large)
            }
        } else {
            ivAvatar.setImageResource(R.drawable.shape_bg_avatar_large)
        }
    }

    // ==================== 编辑用户名 ====================

    /**
     * 显示编辑用户名的 BottomSheetDialog。
     *
     * 功能细节：
     * - 预填当前用户名，光标定位到文本末尾。
     * - 实时显示字数统计（格式：`当前字符数/20`）。
     * - 超过 20 字符自动截断。
     * - 保存时校验非空，空值弹出提示。
     * - 保存成功后更新界面显示并弹出成功 Toast。
     *
     * 使用 `R.layout.dialog_edit_username` 布局。
     */
    private fun showEditUsernameBottomSheet() {
        val dialog = BottomSheetDialog(this, R.style.Theme_FitLife_BottomSheet)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_username, null)
        dialog.setContentView(dialogView)

        val etUsername = dialogView.findViewById<EditText>(R.id.et_username)
        val tvCharCount = dialogView.findViewById<TextView>(R.id.tv_char_count)
        val btnCancel = dialogView.findViewById<TextView>(R.id.btn_cancel)
        val btnSave = dialogView.findViewById<TextView>(R.id.btn_save)

        // 填充当前用户名，并将光标移至末尾
        val currentName = prefs.getString(KEY_USERNAME, "") ?: ""
        etUsername.setText(currentName)
        etUsername.setSelection(currentName.length)
        tvCharCount.text = "${currentName.length}/20"

        // 监听输入字数变化，实时更新计数并限制最大 20 字
        etUsername.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val len = s?.length ?: 0
                tvCharCount.text = "$len/20"
                if (len > 20) {
                    // 超过 20 字时删除超出部分
                    etUsername.text?.delete(20, len)
                }
            }
        })

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val newName = etUsername.text.toString().trim()
            if (newName.isNotEmpty()) {
                // 保存用户名并刷新显示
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
     * 显示选择性别的 BottomSheetDialog。
     *
     * 面板包含三个选项：男、女、保密。
     * - 当前已选择的性别高亮显示（文字变色 + 勾选图标可见）。
     * - 点击任一选项后自动保存并关闭面板。
     *
     * 使用 `R.layout.dialog_edit_gender` 布局。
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

        // 获取选项容器内的文字控件（容器是 LinearLayout，第一个子 View 是 TextView）
        val textMale = (optionMale as android.widget.LinearLayout).getChildAt(0) as TextView
        val textFemale = (optionFemale as android.widget.LinearLayout).getChildAt(0) as TextView
        val textSecret = (optionSecret as android.widget.LinearLayout).getChildAt(0) as TextView

        /**
         * 根据当前选中的性别更新 UI 高亮状态。
         *
         * 选中的选项：勾选图标可见 + 文字使用强调色。
         * 未选中的选项：勾选图标隐藏 + 文字使用主文字色。
         *
         * @param selected 当前选中的性别文本
         */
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

        // 初始化选中状态
        updateSelection(currentGender)

        /**
         * 保存选择的性别并关闭面板。
         *
         * @param gender 用户选择的性别文本
         */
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
     * 显示编辑年龄的 BottomSheetDialog，通过 [SeekBar] 滑动选择。
     *
     * 功能细节：
     * - SeekBar 范围对应年龄 10-110 岁（在布局中定义）。
     * - 初始值从 SharedPreferences 读取，默认 25 岁。
     * - 拖动时实时更新显示的数字。
     * - 点击确认后保存并刷新界面。
     *
     * 使用 `R.layout.dialog_edit_age` 布局。
     */
    private fun showEditAgeBottomSheet() {
        val dialog = BottomSheetDialog(this, R.style.Theme_FitLife_BottomSheet)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_age, null)
        dialog.setContentView(dialogView)

        val tvAgeDisplay = dialogView.findViewById<TextView>(R.id.tv_age_display)
        val seekbarAge = dialogView.findViewById<SeekBar>(R.id.seekbar_age)
        val btnCancel = dialogView.findViewById<TextView>(R.id.btn_cancel)
        val btnConfirm = dialogView.findViewById<TextView>(R.id.btn_confirm)

        // 读取当前年龄，限制在 10-110 范围内
        val currentAge = prefs.getInt(KEY_AGE, 25).coerceIn(10, 110)
        seekbarAge.progress = currentAge
        tvAgeDisplay.text = currentAge.toString()

        // SeekBar 拖动时实时更新显示数字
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
            // 保存年龄并刷新显示
            prefs.edit().putInt(KEY_AGE, age).apply()
            tvAgeValue.text = "${age}岁"
            Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    // ==================== 退出登录 ====================

    /**
     * 显示退出登录确认对话框。
     *
     * 使用 [AlertDialog] 弹出确认提示，包含"确认"和"取消"两个按钮。
     * 点击"确认"后调用 [performLogout] 执行退出操作。
     */
    private fun showLogoutConfirmDialog() {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.settings_logout_confirm))
            .setPositiveButton(getString(R.string.settings_logout_confirm_yes)) { _, _ -> performLogout() }
            .setNegativeButton(getString(R.string.settings_logout_confirm_no), null)
            .show()
    }

    /**
     * 执行退出登录操作。
     *
     * 具体步骤：
     * 1. 清空 `login_prefs` SharedPreferences 中的登录状态数据。
     * 2. 创建跳转到 [LoginActivity] 的 Intent，设置 `FLAG_ACTIVITY_NEW_TASK` 和
     *    `FLAG_ACTIVITY_CLEAR_TASK` 标志以清空整个 Activity 任务栈。
     * 3. 启动 LoginActivity 并关闭当前页面。
     */
    private fun performLogout() {
        // 清除登录状态
        val loginPrefs = getSharedPreferences("login_prefs", MODE_PRIVATE)
        loginPrefs.edit().clear().apply()
        // 跳转到登录页，清空回退栈
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
