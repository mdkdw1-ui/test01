package com.example.test01

import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import kotlin.concurrent.thread

class SimpleImeService : InputMethodService() {

    private var korean = true
    private var shiftOn = false
    private var symbolMode = false
    private var clipboardMode = false
    private var composing = ""
    private val mainHandler = Handler(Looper.getMainLooper())
    private var backspaceRepeating = false

    private val numberRow = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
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
    private val symbolRows = listOf(
        listOf("!", "?", "@", "#", "$", "%", "^", "&", "*", "(", ")"),
        listOf("-", "_", "=", "+", "[", "]", "{", "}", ";", ":", "'"),
        listOf("\"", "/", "\\", "|", "<", ">", "~", "`", "₩", "⌫")
    )

    override fun onCreateInputView(): View {
        rememberClipboard()
        return if (clipboardMode) clipboardView() else keyboardView()
    }

    private fun keyboardView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF222222.toInt())
            setPadding(4, 4, 4, 4)
        }
        root.addView(keyRow(numberRow, heightDp = 44))
        val rows = when {
            symbolMode -> symbolRows
            korean -> koRows
            else -> enRows
        }
        rows.forEach { row -> root.addView(keyRow(row)) }
        root.addView(
            keyRow(
                listOf("한/영", "?!", "📋", "AI", ",", " ", ".", "⏎"),
                weights = listOf(1.4f, 1f, 1f, 1f, 0.8f, 3.2f, 0.8f, 1.4f)
            )
        )
        return root
    }

    private fun keyRow(
        keys: List<String>,
        weights: List<Float>? = null,
        heightDp: Int = 56
    ): LinearLayout {
        val rowView = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)
            )
        }
        keys.forEachIndexed { index, key ->
            val label = when {
                key == " " -> "space"
                key == "?!" -> if (symbolMode) "한글" else "?!"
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
            }
            if (key == "⌫") attachBackspaceRepeat(btn)
            else btn.setOnClickListener { onKey(key) }
            rowView.addView(btn)
        }
        return rowView
    }

    /** 백스페이스 길게 누르면 연속 삭제 */
    @SuppressLint("ClickableViewAccessibility")
    private fun attachBackspaceRepeat(btn: Button) {
        btn.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    onBackspace()
                    backspaceRepeating = true
                    mainHandler.postDelayed(object : Runnable {
                        override fun run() {
                            if (backspaceRepeating) {
                                onBackspace()
                                mainHandler.postDelayed(this, 60)
                            }
                        }
                    }, 400)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    backspaceRepeating = false
                    true
                }
                else -> false
            }
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun aiEnabled(): Boolean =
        getSharedPreferences("ai_prefs", MODE_PRIVATE).getBoolean("ai_enabled", false)

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        composing = ""
        clipboardMode = false
        setInputView(onCreateInputView())
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        finishComposing()
        backspaceRepeating = false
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
                symbolMode = false
                setInputView(onCreateInputView())
            }
            "?!" -> {
                finishComposing()
                symbolMode = !symbolMode
                setInputView(onCreateInputView())
            }
            "📋" -> {
                finishComposing()
                clipboardMode = true
                setInputView(onCreateInputView())
            }
            "AI" -> {
                val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
                prefs.edit().putBoolean("ai_enabled", !aiEnabled()).apply()
                setInputView(onCreateInputView())
            }
            " " -> commitWordWithSpace()
            else -> {
                if (symbolMode || key.length == 1 && key[0].isDigit() ||
                    key in listOf(",", ".")
                ) {
                    finishComposing()
                    ic.commitText(key, 1)
                    return
                }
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
        ic.setComposingText(composing, 1)
    }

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

    // ---------- 클립보드 기록 ----------

    private fun clipboardHistory(): MutableList<String> {
        val raw = getSharedPreferences("clip_prefs", MODE_PRIVATE)
            .getString("history", "[]") ?: "[]"
        val list = mutableListOf<String>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) list.add(arr.getString(i))
        } catch (_: Exception) {
        }
        return list
    }

    private fun saveClipboardHistory(list: List<String>) {
        val arr = JSONArray()
        list.take(20).forEach { arr.put(it) }
        getSharedPreferences("clip_prefs", MODE_PRIVATE)
            .edit().putString("history", arr.toString()).apply()
    }

    /** 현재 클립보드 내용을 기록 맨 앞에 추가 */
    private fun rememberClipboard() {
        try {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = clipboard.primaryClip ?: return
            if (clip.itemCount == 0) return
            val text = clip.getItemAt(0).coerceToText(this)?.toString()
            if (text.isNullOrBlank()) return
            val history = clipboardHistory()
            history.remove(text)
            history.add(0, text)
            saveClipboardHistory(history)
        } catch (_: Exception) {
        }
    }

    private fun clipboardView(): View {
        rememberClipboard()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF222222.toInt())
            setPadding(4, 4, 4, 4)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
            )
        }
        header.addView(Button(this).apply {
            text = "← 키보드"
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            setOnClickListener {
                clipboardMode = false
                setInputView(onCreateInputView())
            }
        })
        header.addView(Button(this).apply {
            text = "기록 지우기"
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            setOnClickListener {
                saveClipboardHistory(emptyList())
                setInputView(onCreateInputView())
            }
        })
        root.addView(header)

        val history = clipboardHistory()
        val listLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        if (history.isEmpty()) {
            listLayout.addView(TextView(this).apply {
                text = "클립보드 기록이 없습니다. 다른 앱에서 복사한 뒤 키보드를 열면 여기에 쌓입니다."
                setTextColor(0xFFFFFFFF.toInt())
                setPadding(dp(12), dp(12), dp(12), dp(12))
            })
        } else {
            history.forEach { item ->
                listLayout.addView(Button(this).apply {
                    text = item.replace("\n", " ").take(80)
                    isAllCaps = false
                    gravity = Gravity.START or Gravity.CENTER_VERTICAL
                    setPadding(dp(12), 0, dp(12), 0)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(52)
                    )
                    setOnClickListener {
                        currentInputConnection?.commitText(item, 1)
                        clipboardMode = false
                        setInputView(onCreateInputView())
                    }
                })
            }
        }
        root.addView(ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56 * 4)
            )
            addView(listLayout)
        })
        return root
    }
}
