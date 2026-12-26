package com.example.test01

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    companion object {
        const val GEMINI_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"
        const val GEMINI_MODEL = "gemini-3.5-flash-lite"
        const val GROQ_ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
        const val GROQ_MODEL = "openai/gpt-oss-120b"
    }

    private lateinit var tvVersionBadge: TextView
    private lateinit var tvImeStatus: TextView
    private lateinit var tvImeStatusHint: TextView
    private lateinit var tvUserDictStatus: TextView
    private lateinit var tvUserDictResult: TextView
    private lateinit var etUserDict: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContentView(R.layout.activity_main)

        tvVersionBadge = findViewById(R.id.tv_version_badge)
        tvImeStatus = findViewById(R.id.tv_ime_status)
        tvImeStatusHint = findViewById(R.id.tv_ime_status_hint)
        applyVersionBadge()
        setupUserDictionaryCard()

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }

        val root = findViewById<View>(R.id.root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<Button>(R.id.btn_enable).setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        findViewById<Button>(R.id.btn_switch).setOnClickListener {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        // 삼성 패스를 기본 자동완성 서비스로 고를 수 있게 설정 화면을 엽니다.
        findViewById<Button>(R.id.btn_autofill).setOnClickListener {
            try {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE).apply {
                        data = android.net.Uri.parse("package:$packageName")
                    }
                )
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }

        val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
        val endpointInput = findViewById<EditText>(R.id.et_endpoint)
        val modelInput = findViewById<EditText>(R.id.et_model)
        val keyInput = findViewById<EditText>(R.id.et_key)
        val testResult = findViewById<TextView>(R.id.tv_test_result)
        val btnGemini = findViewById<Button>(R.id.btn_gemini)
        val btnGroq = findViewById<Button>(R.id.btn_groq)
        val btnCustom = findViewById<Button>(R.id.btn_custom)

        endpointInput.setText(
            InputGuard.sanitizeEndpoint(prefs.getString("endpoint", GEMINI_ENDPOINT))
                .ifEmpty { GEMINI_ENDPOINT }
        )
        modelInput.setText(
            InputGuard.sanitizeModel(prefs.getString("model", GEMINI_MODEL))
                .ifEmpty { GEMINI_MODEL }
        )
        keyInput.setText(
            InputGuard.sanitizeApiKey(prefs.getString("api_key", ""))
        )

        fun showTestResult(message: String) {
            testResult.text = message
            testResult.visibility = View.VISIBLE
        }

        val providerButtons = listOf(btnGemini, btnGroq, btnCustom)
        fun refreshProviderSelection() {
            val endpoint = endpointInput.text.toString().trim()
            val selectedIndex = when (endpoint) {
                GEMINI_ENDPOINT -> 0
                GROQ_ENDPOINT -> 1
                else -> 2
            }
            providerButtons.forEachIndexed { index, button ->
                val selected = index == selectedIndex
                button.isSelected = selected
                button.setTextColor(
                    ContextCompat.getColor(
                        this,
                        if (selected) R.color.settings_on_gold else R.color.settings_gold_light
                    )
                )
            }
        }
        refreshProviderSelection()
        endpointInput.doAfterTextChanged { refreshProviderSelection() }

        btnGemini.setOnClickListener {
            endpointInput.setText(GEMINI_ENDPOINT)
            modelInput.setText(GEMINI_MODEL)
            refreshProviderSelection()
            showTestResult("Gemini 선택됨. aistudio.google.com에서 무료 키를 발급받아 붙여넣으세요.")
        }
        btnGroq.setOnClickListener {
            endpointInput.setText(GROQ_ENDPOINT)
            modelInput.setText(GROQ_MODEL)
            refreshProviderSelection()
            showTestResult("Groq 선택됨. console.groq.com에서 무료 키를 발급받아 붙여넣으세요.")
        }
        btnCustom.setOnClickListener {
            endpointInput.setText("")
            modelInput.setText("")
            refreshProviderSelection()
            showTestResult("엔드포인트와 모델을 직접 입력하세요.")
        }

        fun saveSettings() {
            // https 주소·허용 문자만 저장합니다. 잘못된 값은 빈 문자열이
            // 되어 입력기에서 AI 요청을 보내지 않습니다.
            prefs.edit()
                .putString(
                    "endpoint",
                    InputGuard.sanitizeEndpoint(endpointInput.text.toString())
                )
                .putString(
                    "model",
                    InputGuard.sanitizeModel(modelInput.text.toString())
                )
                .putString(
                    "api_key",
                    InputGuard.sanitizeApiKey(keyInput.text.toString())
                )
                .putBoolean("ai_enabled", true)
                .apply()
        }

        findViewById<Button>(R.id.btn_save).setOnClickListener {
            saveSettings()
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btn_test).setOnClickListener {
            saveSettings()
            val endpoint = InputGuard.sanitizeEndpoint(endpointInput.text.toString())
            val model = InputGuard.sanitizeModel(modelInput.text.toString())
            val apiKey = InputGuard.sanitizeApiKey(keyInput.text.toString())
            if (endpoint.isBlank() || model.isBlank() || apiKey.isBlank()) {
                showTestResult("https:// 주소의 엔드포인트, 모델, API Key를 모두 입력하세요.")
                return@setOnClickListener
            }
            showTestResult("테스트 중...")
            thread {
                val corrected = AiCorrector.correct("됬습니다", endpoint, apiKey, model)
                runOnUiThread {
                    showTestResult(
                        if (corrected != null) {
                            "연결 성공: 됬습니다 → $corrected"
                        } else {
                            "연결 실패: ${AiCorrector.lastError}"
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshImeStatus()
        refreshUserDictionaryStatus()
    }

    // ------------------------------------------------- v2.22 내 단어 사전

    /**
     * 설정 화면의 '내 단어 사전' 카드를 연결합니다.
     * 저장하는 SharedPreferences(`user_dictionary` / `words_text`)는 키보드
     * 서비스가 읽는 것과 같고, 같은 프로세스의 [TypoCorrector] 오버레이도
     * 바로 다시 적재해 키보드를 껐다 켜지 않아도 다음 단어부터 반영됩니다.
     */
    private fun setupUserDictionaryCard() {
        val dictPrefs = getSharedPreferences(UserDictionaryUi.PREFS, MODE_PRIVATE)
        val guardPrefs = getSharedPreferences(UserDictionaryUi.GUARD_PREFS, MODE_PRIVATE)
        tvUserDictStatus = findViewById(R.id.tv_user_dict_status)
        tvUserDictResult = findViewById(R.id.tv_user_dict_result)
        etUserDict = findViewById(R.id.et_user_dict)
        etUserDict.setText(dictPrefs.getString(UserDictionaryUi.KEY_TEXT, "") ?: "")

        TypoCorrector.loadUserDictionary(dictPrefs.getString(UserDictionaryUi.KEY_TEXT, null))
        refreshUserDictionaryStatus()

        findViewById<Button>(R.id.btn_user_dict_save).setOnClickListener {
            val result = UserDictionaryUi.save(etUserDict.text?.toString())
            dictPrefs.edit().putString(UserDictionaryUi.KEY_TEXT, result.savedText).apply()
            val loaded = TypoCorrector.loadUserDictionary(result.savedText)
            etUserDict.setText(result.savedText)
            showUserDictionaryResult(
                if (loaded == result.wordCount) {
                    result.message
                } else {
                    result.message + " 학습 금지 단어는 빼고 ${loaded}개를 적용했습니다."
                }
            )
            refreshUserDictionaryStatus()
            Toast.makeText(this, R.string.user_dict_saved_toast, Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btn_blocked_clear).setOnClickListener {
            val blocked = guardPrefs.getStringSet(
                UserDictionaryUi.KEY_BLOCKED, emptySet()
            )?.toSet() ?: emptySet()
            if (blocked.isEmpty()) {
                showUserDictionaryResult(UserDictionaryUi.blockedClearMessage(0))
                return@setOnClickListener
            }
            AlertDialog.Builder(this)
                .setTitle(R.string.btn_blocked_clear)
                .setMessage(
                    "교정 직후 백스페이스로 거부해 자동 교정을 막아 둔 단어 " +
                        blocked.size + "개를 비울까요?\n비우면 이 단어들도 다시 자동 교정됩니다."
                )
                .setPositiveButton("비우기") { _, _ ->
                    guardPrefs.edit().remove(UserDictionaryUi.KEY_BLOCKED).apply()
                    CorrectionGuard.loadBlocked(emptyList())
                    showUserDictionaryResult(
                        UserDictionaryUi.blockedClearMessage(blocked.size) +
                            " (" + UserDictionaryUi.blockedPreview(blocked) + ")"
                    )
                    refreshUserDictionaryStatus()
                }
                .setNegativeButton("취소", null)
                .show()
        }
    }

    private fun refreshUserDictionaryStatus() {
        if (!::tvUserDictStatus.isInitialized) return
        val blocked = getSharedPreferences(UserDictionaryUi.GUARD_PREFS, MODE_PRIVATE)
            .getStringSet(UserDictionaryUi.KEY_BLOCKED, emptySet())?.size ?: 0
        tvUserDictStatus.text = UserDictionaryUi.statusLine(
            TypoCorrector.userDictionarySize(), blocked
        )
    }

    private fun showUserDictionaryResult(message: String) {
        tvUserDictResult.text = message
        tvUserDictResult.visibility = View.VISIBLE
    }

    @Suppress("DEPRECATION")
    private fun applyVersionBadge() {
        try {
            val versionName = packageManager.getPackageInfo(packageName, 0).versionName
            if (!versionName.isNullOrBlank()) {
                tvVersionBadge.text = "v$versionName"
            }
        } catch (_: Exception) {
            // XML의 기본 버전 배지를 그대로 둡니다.
        }
    }

    private fun refreshImeStatus() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val enabledIds = imm.enabledInputMethodList.map { it.id }
        val selectedId = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        )
        val status = ImeStatusHelper.evaluate(
            enabledIds = enabledIds,
            selectedId = selectedId,
            serviceId = "$packageName/.SimpleImeService"
        )
        tvImeStatus.text = ImeStatusHelper.label(status)
        when (status) {
            ImeStatus.ACTIVE -> {
                tvImeStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_active_text)
                )
                tvImeStatus.setBackgroundResource(R.drawable.bg_status_active)
                tvImeStatusHint.setText(R.string.ime_hint_active)
            }
            ImeStatus.ENABLED_NOT_SELECTED -> {
                tvImeStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_pending_text)
                )
                tvImeStatus.setBackgroundResource(R.drawable.bg_status_pending)
                tvImeStatusHint.setText(R.string.ime_hint_pending)
            }
            ImeStatus.NOT_ENABLED -> {
                tvImeStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.status_off_text)
                )
                tvImeStatus.setBackgroundResource(R.drawable.bg_status_off)
                tvImeStatusHint.setText(R.string.ime_hint_off)
            }
        }
    }
}
