package com.example.test01

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import kotlin.concurrent.thread

class SimpleImeService : InputMethodService() {

    private var korean = true
    private var shiftOn = false
    private var composing = ""
    private val mainHandler = Handler(Looper.getMainLooper())

    // 모음은 단모음만 둡니다. ㅑ=ㅏ 두 번, ㅕ=ㅓ 두 번, ㅛ=ㅗ 두 번, ㅠ=ㅜ 두 번으로 입력합니다.
    private val koRows = listOf(
        listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅐ", "ㅔ"),
        listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ", "ㅣ"),
        listOf("⇧", "ㅋ", "ㅌ", "ㅊ", "ㅍ", "ㅜ", "ㅡ", "⌫")
    )
    private val koShift = mapOf(
        "ㅂ" to "ㅃ", "ㅈ" to "ㅉ", "ㄷ" to "ㄸ", "ㄱ" to "ㄲ", "ㅅ" to "ㅆ",
        "ㅐ" to "ㅒ", "ㅔ" to "ㅖ"
    )
    private val enRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫")
    )

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF222222.toInt())
            setPadding(4, 4, 4, 4)
        }
        val rows = if (korean) koRows else enRows
        rows.forEach { row -> root.addView(keyRow(row)) }
        root.addView(
            keyRow(
                listOf("한/영", "📋", "AI", ",", " ", ".", "⏎"),
                weights = listOf(1.4f, 1f, 1f, 0.8f, 3.5f, 0.8f, 1.4f)
            )
        )
        return root
    }

    private fun keyRow(keys: List<String>, weights: List<Float>? = null): LinearLayout {
        val rowView = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)
            )
        }
        keys.forEachIndexed { index, key ->
            val label = when {
                key == " " -> "space"
                key == "AI" -> if (aiEnabled()) "AI ON" else "AI OFF"
                shiftOn && korean && koShift.containsKey(key) -> koShift[key]!!
                shiftOn && !korean && key.length == 1 -> key.uppercase()
                else -> key
            }
            val btn = Button(this).apply {
                text = label
                isAllCaps = false
                textSize = if (label.length > 2) 12f else 15f
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT,
                    weights?.getOrNull(index) ?: 1f
                )
                setOnClickListener { onKey(key) }
            }
            rowView.addView(btn)
        }
        return rowView
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun aiEnabled(): Boolean =
        getSharedPreferences("ai_prefs", MODE_PRIVATE).getBoolean("ai_enabled", false)

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        composing = ""
        setInputView(onCreateInputView())
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        finishComposing()
        super.onFinishInputView(finishingInput)
    }

    private fun onKey(key: String) {
        val ic = currentInputConnection ?: return
        when (key) {
            "⌫" -> onBackspace()
            "⏎" -> {
                finishComposing()
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            "⇧" -> {
                shiftOn = !shiftOn
                setInputView(onCreateInputView())
            }
            "한/영" -> {
                finishComposing()
                korean = !korean
                shiftOn = false
                setInputView(onCreateInputView())
            }
            "📋" -> pasteClipboard()
            "AI" -> {
                val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
                prefs.edit().putBoolean("ai_enabled", !aiEnabled()).apply()
                setInputView(onCreateInputView())
            }
            " " -> commitWordWithSpace()
            ",", "." -> {
                finishComposing()
                ic.commitText(key, 1)
            }
            else -> {
                val input = when {
                    korean && shiftOn -> koShift[key] ?: key
                    !korean && shiftOn -> key.uppercase()
                    else -> key
                }
                composing = if (korean) {
                    HangulComposer.append(composing, input)
                } else {
                    composing + input
                }
                ic.setComposingText(composing, 1)
                if (shiftOn) {
                    shiftOn = false
                    setInputView(onCreateInputView())
                }
            }
        }
    }

    private fun onBackspace() {
        val ic = currentInputConnection ?: return
        if (composing.isEmpty()) {
            ic.deleteSurroundingText(1, 0)
            return
        }
        composing = dropLastJamo(composing)
        if (composing.isEmpty()) ic.setComposingText("", 1)
        else ic.setComposingText(composing, 1)
    }

    /** 마지막 음절에서 자모 하나만 제거 */
    private fun dropLastJamo(text: String): String {
        if (text.isEmpty()) return text
        val last = text.last()
        val prefix = text.dropLast(1)
        val decomp = HangulComposer.decompose(last) ?: return prefix
        val (cho, jung, jong) = decomp
        return when {
            jong.isNotEmpty() -> {
                val split = HangulComposer.splitJongseong(jong)
                if (split != null) prefix + HangulComposer.compose(cho, jung, split.first)
                else prefix + HangulComposer.compose(cho, jung)
            }
            else -> prefix + cho
        }
    }

    private fun finishComposing() {
        val ic = currentInputConnection ?: return
        if (composing.isNotEmpty()) {
            ic.commitText(composing, 1)
            composing = ""
        }
    }

    private fun commitWordWithSpace() {
        val ic = currentInputConnection ?: return
        val word = composing
        composing = ""
        if (word.isEmpty()) {
            ic.commitText(" ", 1)
            return
        }
        val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
        val endpoint = prefs.getString("endpoint", "") ?: ""
        val apiKey = prefs.getString("api_key", "") ?: ""
        val model = prefs.getString("model", "") ?: ""
        if (aiEnabled() && endpoint.isNotBlank() && apiKey.isNotBlank()) {
            ic.commitText("$word ", 1)
            thread {
                val corrected = AiCorrector.correct(word, endpoint, apiKey, model)
                    ?: TypoCorrector.correct(word)
                if (corrected != word) {
                    mainHandler.post {
                        val conn = currentInputConnection ?: return@post
                        conn.deleteSurroundingText(word.length + 1, 0)
                        conn.commitText("$corrected ", 1)
                    }
                }
            }
        } else {
            ic.commitText(TypoCorrector.correct(word) + " ", 1)
        }
    }

    private fun pasteClipboard() {
        val ic = currentInputConnection ?: return
        finishComposing()
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip: ClipData? = clipboard.primaryClip
        val text = clip?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)?.coerceToText(this)?.toString()
        if (!text.isNullOrEmpty()) ic.commitText(text, 1)
    }
}
