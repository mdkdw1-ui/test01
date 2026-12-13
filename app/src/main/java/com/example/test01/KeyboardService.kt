package com.example.test01

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import kotlin.concurrent.thread

class KeyboardService : InputMethodService() {

    private val currentWord = StringBuilder()
    private val mainHandler = Handler(Looper.getMainLooper())

    private var aiEnabled = false
    private var endpoint = ""
    private var apiKey = ""
    private var model = "gpt-4o-mini"

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_view, null)
        loadAiSettings()

        val letterIds = intArrayOf(
            R.id.k_q, R.id.k_w, R.id.k_e, R.id.k_r, R.id.k_t,
            R.id.k_y, R.id.k_u, R.id.k_i, R.id.k_o, R.id.k_p,
            R.id.k_a, R.id.k_s, R.id.k_d, R.id.k_f, R.id.k_g,
            R.id.k_h, R.id.k_j, R.id.k_k, R.id.k_l,
            R.id.k_z, R.id.k_x, R.id.k_c, R.id.k_v, R.id.k_b,
            R.id.k_n, R.id.k_m
        )
        for (id in letterIds) {
            val btn = view.findViewById<Button>(id)
            btn.setOnClickListener { commitLetter(btn.text.toString()) }
        }

        val aiToggle = view.findViewById<Button>(R.id.btn_ai_toggle)
        aiToggle.text = if (aiEnabled) "AI ON" else "AI OFF"
        aiToggle.setOnClickListener {
            aiEnabled = !aiEnabled
            (it as Button).text = if (aiEnabled) "AI ON" else "AI OFF"
            getSharedPreferences("ai_prefs", MODE_PRIVATE)
                .edit().putBoolean("ai_enabled", aiEnabled).apply()
        }

        view.findViewById<Button>(R.id.k_space).setOnClickListener {
            commitWordAndSpace()
        }

        view.findViewById<Button>(R.id.k_enter).setOnClickListener {
            commitWordOnly()
            val ic = currentInputConnection ?: return@setOnClickListener
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }

        view.findViewById<Button>(R.id.k_backspace).setOnClickListener {
            val ic = currentInputConnection ?: return@setOnClickListener
            if (currentWord.isNotEmpty()) {
                currentWord.deleteCharAt(currentWord.length - 1)
            }
            ic.deleteSurroundingText(1, 0)
        }

        return view
    }

    override fun onStartInputView(
        info: android.view.inputmethod.EditorInfo?,
        restarting: Boolean
    ) {
        super.onStartInputView(info, restarting)
        currentWord.clear()
        loadAiSettings()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        commitWordOnly()
        currentWord.clear()
        super.onFinishInputView(finishingInput)
    }

    private fun loadAiSettings() {
        val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
        endpoint = prefs.getString("endpoint", "") ?: ""
        apiKey = prefs.getString("api_key", "") ?: ""
        model = prefs.getString("model", "gpt-4o-mini") ?: "gpt-4o-mini"
        aiEnabled = prefs.getBoolean("ai_enabled", false)
    }

    private fun commitLetter(letter: String) {
        val ic = currentInputConnection ?: return
        currentWord.append(letter)
        ic.commitText(letter, 1)
    }

    private fun commitWordAndSpace() {
        val ic = currentInputConnection ?: return
        val word = currentWord.toString()
        currentWord.clear()
        if (word.isEmpty()) {
            ic.commitText(" ", 1)
            return
        }
        applyCorrection(word, suffix = " ")
    }

    private fun commitWordOnly() {
        val word = currentWord.toString()
        currentWord.clear()
        if (word.isEmpty()) return
        applyCorrection(word, suffix = "")
    }

    /**
     * 이미 입력된 단어를 교정 결과로 교체합니다.
     * AI가 켜져 있으면 비동기로 AI 교정을 시도하고, 실패하면 사전 교정을 씁니다.
     */
    private fun applyCorrection(word: String, suffix: String) {
        val ic = currentInputConnection ?: return
        if (aiEnabled && endpoint.isNotBlank() && apiKey.isNotBlank()) {
            if (suffix.isNotEmpty()) ic.commitText(suffix, 1)
            val ep = endpoint
            val key = apiKey
            val md = model
            thread {
                val corrected = AiCorrector.correct(word, ep, key, md)
                    ?: TypoCorrector.correct(word)
                if (corrected != word) {
                    mainHandler.post {
                        val conn = currentInputConnection ?: return@post
                        conn.deleteSurroundingText(word.length + suffix.length, 0)
                        conn.commitText(corrected + suffix, 1)
                    }
                }
            }
        } else {
            val corrected = TypoCorrector.correct(word)
            if (corrected != word) {
                ic.deleteSurroundingText(word.length, 0)
                ic.commitText(corrected, 1)
            }
            if (suffix.isNotEmpty()) ic.commitText(suffix, 1)
        }
    }
}
