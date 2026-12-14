package com.example.test01

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    companion object {
        const val GEMINI_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"
        const val GEMINI_MODEL = "gemini-3.5-flash-lite"
        const val GROQ_ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
        const val GROQ_MODEL = "openai/gpt-oss-120b"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)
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

        endpointInput.setText(prefs.getString("endpoint", GEMINI_ENDPOINT))
        modelInput.setText(prefs.getString("model", GEMINI_MODEL))
        keyInput.setText(prefs.getString("api_key", ""))

        findViewById<Button>(R.id.btn_gemini).setOnClickListener {
            endpointInput.setText(GEMINI_ENDPOINT)
            modelInput.setText(GEMINI_MODEL)
            testResult.text = "Gemini 선택됨. aistudio.google.com에서 무료 키를 발급받아 붙여넣으세요."
        }
        findViewById<Button>(R.id.btn_groq).setOnClickListener {
            endpointInput.setText(GROQ_ENDPOINT)
            modelInput.setText(GROQ_MODEL)
            testResult.text = "Groq 선택됨. console.groq.com에서 무료 키를 발급받아 붙여넣으세요."
        }
        findViewById<Button>(R.id.btn_custom).setOnClickListener {
            endpointInput.setText("")
            modelInput.setText("")
            testResult.text = "엔드포인트와 모델을 직접 입력하세요."
        }

        fun saveSettings() {
            prefs.edit()
                .putString("endpoint", endpointInput.text.toString().trim())
                .putString("model", modelInput.text.toString().trim())
                .putString("api_key", keyInput.text.toString().trim())
                .putBoolean("ai_enabled", true)
                .apply()
        }

        findViewById<Button>(R.id.btn_save).setOnClickListener {
            saveSettings()
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btn_test).setOnClickListener {
            saveSettings()
            val endpoint = endpointInput.text.toString().trim()
            val model = modelInput.text.toString().trim()
            val apiKey = keyInput.text.toString().trim()
            if (endpoint.isBlank() || model.isBlank() || apiKey.isBlank()) {
                testResult.text = "엔드포인트, 모델, API Key를 모두 입력하세요."
                return@setOnClickListener
            }
            testResult.text = "테스트 중..."
            thread {
                val corrected = AiCorrector.correct("됬습니다", endpoint, apiKey, model)
                runOnUiThread {
                    testResult.text = if (corrected != null) {
                        "연결 성공: 됬습니다 → $corrected"
                    } else {
                        "연결 실패: ${AiCorrector.lastError}"
                    }
                }
            }
        }
    }
}
