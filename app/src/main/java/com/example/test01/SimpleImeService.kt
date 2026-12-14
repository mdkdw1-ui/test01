package com.example.test01

import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
---찾기---
val frame = FrameLayout(this)
frame.addView(column)
val preview = TextView(this).apply {
---바꾸기---
val frame = FrameLayout(this)
frame.addView(column)
ViewCompat.setOnApplyWindowInsetsListener(frame) { v, insets ->
val bars = insets.getInsets(
WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
)
v.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
insets
}
val preview = TextView(this).apply {
---찾기---
else -> {
// 영문 세 줄 모두 10칸 기준으로 글자 키 크기를 같게 맞춥니다.
root.addView(keyRow(enRows[0], stagger = 0))
root.addView(
keyRow(
listOf("") + enRows[1] + listOf(""),
weights = listOf(0.5f) + List(9) { 1f } + listOf(0.5f)
)
)
---바꾸기---
else -> {
// 첫째 줄(10키)과 둘째 줄(9키)의 글자 키 너비를 다르게 하고 약간 엇갈리게 배치합니다.
root.addView(
keyRow(
enRows[0],
weights = List(10) { 0.96f },
leftSpacer = 0.2f
)
)
root.addView(
keyRow(
enRows[1],
weights = List(9) { 1.04f },
leftSpacer = 0.6f
)
)
---END===

=FILE: app/build.gradle.kts=
plugins {
id("com.android.application")
id("org.jetbrains.kotlin.android")
}

// 고정 서명 키: GitHub Secrets(KEYSTORE_BASE64 등)가 있으면 그 키로 서명해
// 덮어쓰기 업데이트가 가능하게 하고, 없으면 디버그 키로 폴백합니다.
// 버전은 0.01씩 올립니다 (1.01 -> 1.02 ...), versionCode도 함께 1씩 올립니다.
val ksFile = file(System.getenv("KEYSTORE_PATH") ?: "release.keystore")
val ksPassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
val ksAlias = System.getenv("KEY_ALIAS") ?: ""
val ksKeyPassword = System.getenv("KEY_PASSWORD") ?: ""
val hasKeystore = ksFile.exists()

android {
namespace = "com.example.test01"
compileSdk = 34

defaultConfig {
    applicationId = "com.example.test01"
    minSdk = 24
    targetSdk = 34
    versionCode = 137
    versionName = "1.37"
}

signingConfigs {
    if (hasKeystore) {
        create("release") {
            storeFile = ksFile
            storePassword = ksPassword
            storeType = "PKCS12"
            keyAlias = ksAlias
            keyPassword = ksKeyPassword
        }
    }
}

buildTypes {
    debug {
        if (hasKeystore) {
            signingConfig = signingConfigs.getByName("release")
        }
    }
    release {
        isMinifyEnabled = false
        if (hasKeystore) {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}

compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlinOptions {
    jvmTarget = "17"
}


}

dependencies {
implementation("androidx.core:core-ktx:1.12.0")
implementation("androidx.activity:activity-ktx:1.8.2")
implementation("androidx.appcompat:appcompat:1.7.0")
implementation("com.google.android.material:material:1.12.0")
}
import android.util.Size
import android.view.inputmethod.InlineSuggestionsRequest
import android.view.inputmethod.InlineSuggestionsResponse
import android.widget.inline.InlinePresentationSpec
import android.widget.Button
import android.widget.FrameLayout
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
    private var punctuationMode = false
    private var composing = ""
    private val pressHistory = mutableListOf<String>()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var backspaceRepeating = false
    private var speechRecognizer: SpeechRecognizer? = null
    private var voiceContinuous = false
    private var keyPreview: TextView? = null
    private var inlineStrip: LinearLayout? = null
    private val previewHandler = Handler(Looper.getMainLooper())

    private val numberRow = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    private val koRows = listOf(
        listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅗ", "ㅐ", "ㅔ"),
        listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅓ", "ㅏ", "ㅣ"),
        listOf("ㅋ", "ㅌ", "ㅊ", "ㅍ", "ㅜ", "ㅡ", "⌫")
    )
    // 길게 누르면 나오는 기호 (사진의 작은 표시)
    private val longPressSymbols = mapOf(
        "ㅂ" to "+", "ㅈ" to "×", "ㄷ" to "÷", "ㄱ" to "=", "ㅅ" to "/",
        "ㅗ" to "-", "ㅐ" to "(", "ㅔ" to ")",
        "ㅁ" to "!", "ㄴ" to "@", "ㅇ" to "#", "ㄹ" to "₩", "ㅎ" to "%",
        "ㅓ" to "&", "ㅏ" to "*", "ㅣ" to "-",
        "ㅋ" to "'", "ㅌ" to "\"", "ㅊ" to ":", "ㅍ" to ";",
        "ㅜ" to ",", "ㅡ" to "?"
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
        listOf("!", "?", "@", "#", "$", "%", "^", "&", "*", "-"),
        listOf("(", ")", "[", "]", "{", "}", "<", ">", "_", "="),
        listOf("+", ":", "'", "\"", "/", "\\", "|", "~", "`", "⌫")
    )

    override fun onCreateInputView(): View {
        rememberClipboard()
        val content = when {
            clipboardMode -> clipboardView()
            punctuationMode -> punctuationView()
            else -> keyboardView()
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val strip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(4), dp(6), dp(4))
            visibility = View.GONE
        }
        inlineStrip = strip
        column.addView(strip)
        column.addView(content)
        val frame = FrameLayout(this)
        frame.addView(column)
        val preview = TextView(this).apply {
            textSize = 34f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xEE3D5A80.toInt(), 0xEE2B3245.toInt())
            ).apply { cornerRadius = dp(16).toFloat() }
            elevation = dp(8).toFloat()
            visibility = View.GONE
            layoutParams = FrameLayout.LayoutParams(dp(64), dp(64)).apply {
                gravity = Gravity.TOP or Gravity.START
            }
        }
        keyPreview = preview
        frame.addView(preview)
        return frame
    }

    private fun showKeyPreview(key: String, anchor: View? = null) {
        val preview = keyPreview ?: return
        preview.text = when (key) {
            " " -> "space"
            else -> key
        }
        // 누른 키 근처(바로 위)에 표시합니다.
        if (anchor != null) {
            val anchorLoc = IntArray(2)
            anchor.getLocationOnScreen(anchorLoc)
            val parent = preview.parent as? View
            val parentLoc = IntArray(2)
            parent?.getLocationOnScreen(parentLoc)
            // 누른 키 한가운데를 중심으로 확대되어 보이게 합니다.
            preview.translationX = (anchorLoc[0] - parentLoc[0] +
                anchor.width / 2 - dp(32)).coerceAtLeast(0).toFloat()
            preview.translationY = (anchorLoc[1] - parentLoc[1] +
                anchor.height / 2 - dp(32)).coerceAtLeast(0).toFloat()
        }
        preview.visibility = View.VISIBLE
        preview.alpha = 1f
        previewHandler.removeCallbacksAndMessages(null)
        previewHandler.postDelayed({
            preview.animate().alpha(0f).setDuration(180)
                .withEndAction { preview.visibility = View.GONE }
        }, 320)
    }

    override fun onCreateInlineSuggestionsRequest(
        uiExtras: Bundle
    ): InlineSuggestionsRequest? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val spec = InlinePresentationSpec.Builder(
            Size(dp(120), dp(40)), Size(dp(320), dp(44))
        ).setStyle(Bundle()).build()
        return InlineSuggestionsRequest.Builder(listOf(spec))
            .setMaxSuggestionCount(6)
            .build()
    }

    override fun onInlineSuggestionsResponse(
        response: InlineSuggestionsResponse
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        val strip = inlineStrip ?: return false
        strip.removeAllViews()
        val suggestions = response.inlineSuggestions
        if (suggestions.isEmpty()) {
            strip.visibility = View.GONE
            return true
        }
        strip.visibility = View.VISIBLE
        for (suggestion in suggestions) {
            suggestion.inflate(
                this, Size(dp(280), dp(44)), mainExecutor
            ) { view ->
                if (view != null) strip.addView(view)
            }
        }
        return true
    }

    private fun keyboardView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF2B3245.toInt(), 0xFF171B26.toInt())
            )
            setPadding(4, 4, 4, 4)
        }
        root.addView(keyRow(numberRow, heightDp = 44, stagger = 0))
        when {
            symbolMode -> {
                symbolRows.take(2).forEachIndexed { index, row ->
                    root.addView(keyRow(row, stagger = index + 1))
                }
                root.addView(bottomRow())
            }
            korean -> {
                root.addView(keyRow(koRows[0], heightDp = 54, gridUnits = 8))
                root.addView(keyRow(koRows[1], heightDp = 54, gridUnits = 8))
                // ㅋ줄은 이전 위치 그대로, 백스페이스만 오른쪽 끝에 붙입니다.
                root.addView(
                    keyRow(
                        koRows[2].dropLast(1) + listOf("", "⌫"),
                        weights = listOf(1f, 1f, 1f, 1f, 1f, 1f, 0.5f, 1f),
                        heightDp = 54,
                        gridUnits = 8,
                        leftSpacer = 0.5f
                    )
                )
                root.addView(bottomRow())
            }
            else -> {
                // 영문 세 줄 모두 10칸 기준으로 글자 키 크기를 같게 맞춥니다.
                root.addView(keyRow(enRows[0], stagger = 0))
                root.addView(
                    keyRow(
                        listOf("") + enRows[1] + listOf(""),
                        weights = listOf(0.5f) + List(9) { 1f } + listOf(0.5f)
                    )
                )
                // zxcv 줄: 양쪽 기능키(⇧·⌫)는 반 칸 띄우고, 위 줄과 엇갈리게 둡니다.
                root.addView(
                    keyRow(
                        listOf("⇧", "") + enRows[2].subList(1, 8) +
                            listOf("", "⌫"),
                        weights = listOf(1f, 0.5f) + List(7) { 1f } +
                            listOf(0.5f, 1f)
                    )
                )
                root.addView(bottomRow())
            }
        }
        return root
    }

    /** 아래 줄: 한글/영어/기호 모두 같은 위치 */
    private fun bottomRow(): LinearLayout = keyRow(
        listOf("?!", "한/영", "📋", " ", ".", "🎤", "⏎"),
        weights = listOf(1f, 1f, 1f, 3f, 1f, 1f, 1f)
    )

    private fun keyRow(
        keys: List<String>,
        weights: List<Float>? = null,
        heightDp: Int = 56,
        stagger: Int = -1,
        gridUnits: Int = 10,
        leftSpacer: Float = -1f
    ): LinearLayout {
        val rowView = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)
            )
        }
        if (leftSpacer >= 0f) {
            rowView.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, leftSpacer
                )
            })
        } else if (stagger >= 0 && stagger % 2 == 1) {
            rowView.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 0.5f
                )
            })
        } else if (weights == null && keys.size < gridUnits) {
            val spacerWeight = (gridUnits - keys.size) / 2f
            rowView.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, spacerWeight
                )
            })
        }
        keys.forEachIndexed { index, key ->
            val label = when {
                key == " " && weights != null && weights.size == 8 -> ""
                key == " " -> "space"
                key == "?!" -> if (symbolMode) "한글" else "!#1"
                key == "AI" -> if (aiEnabled()) "AI ON" else "AI OFF"
                shiftOn && korean && koShift.containsKey(key) -> koShift[key]!!
                shiftOn && !korean && key.length == 1 -> key.uppercase()
                else -> key
            }
            if (key.isEmpty()) {
                rowView.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT,
                        weights?.getOrNull(index) ?: 1f
                    )
                })
                return@forEachIndexed
            }
            val btn = Button(this).apply {
                text = label
                minHeight = 0
                minimumHeight = 0
                stateListAnimator = null
                isSoundEffectsEnabled = false
                isAllCaps = false
                textSize = if (label.length > 2) 12f else 15f
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT,
                    weights?.getOrNull(index) ?: 1f
                )
            }
            styleKey(btn, key)
            if (key == "⌫") attachBackspaceRepeat(btn)
            else {
                attachKeyTouch(btn, key)
                if (key == ".") {
                    btn.setOnLongClickListener {
                        vibrate()
                        finishComposing()
                        punctuationMode = true
                        setInputView(onCreateInputView())
                        true
                    }
                }
                longPressSymbols[key]?.let { symbol ->
                    btn.setOnLongClickListener {
                        vibrate()
                        finishComposing()
                        currentInputConnection?.commitText(symbol, 1)
                        true
                    }
                }
                if (key == " ") {
                    btn.setOnLongClickListener {
                        vibrate()
                        correctWholeText()
                        true
                    }
                }
            }
            rowView.addView(btn)
        }
        if (stagger >= 0 && stagger % 2 == 0) {
            rowView.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 0.5f
                )
            })
        } else if (weights == null && keys.size < gridUnits) {
            val spacerWeight = (gridUnits - keys.size) / 2f
            rowView.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, spacerWeight
                )
            })
        }
        return rowView
    }

    /** 누르는 순간 반응하게 해 터치 누락을 줄입니다. 길게 누르기는 타이머로 처리합니다. */
    @SuppressLint("ClickableViewAccessibility")
    private fun attachKeyTouch(btn: Button, key: String) {
        var longPressed = false
        var longPressRunnable: Runnable? = null
        btn.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    showKeyPreview(key, btn)
                    longPressed = false
                    val runnable = Runnable {
                        longPressed = true
                        btn.performLongClick()
                    }
                    longPressRunnable = runnable
                    mainHandler.postDelayed(runnable, 450)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    longPressRunnable?.let { mainHandler.removeCallbacks(it) }
                    if (!longPressed) onKey(key)
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    longPressRunnable?.let { mainHandler.removeCallbacks(it) }
                    true
                }
                else -> false
            }
        }
    }

    /** 백스페이스 길게 누르면 연속 삭제 */
    @SuppressLint("ClickableViewAccessibility")
    private fun attachBackspaceRepeat(btn: Button) {
        btn.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    vibrate()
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

    private val vowelKeys = setOf("ㅐ", "ㅔ", "ㅗ", "ㅓ", "ㅏ", "ㅣ", "ㅜ", "ㅡ")
    private val specialKeys = setOf("⇧", "⌫", "한/영", "?!", "📋", "AI", "⏎", " ")

    private fun styleKey(btn: Button, key: String) {
        val colors = when {
            key in vowelKeys -> intArrayOf(0xFF3D5A80.toInt(), 0xFF2C4460.toInt())
            key in specialKeys -> intArrayOf(0xFF4A4E69.toInt(), 0xFF343850.toInt())
            key.length == 1 && key[0].isDigit() ->
                intArrayOf(0xFF3A4157.toInt(), 0xFF2A2F42.toInt())
            else -> intArrayOf(0xFFF4F6FB.toInt(), 0xFFD8DEEB.toInt())
        }
        btn.background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, colors
        ).apply {
            cornerRadius = dp(8).toFloat()
            setStroke(dp(1), 0x33000000)
        }
        btn.setTextColor(
            if (key in vowelKeys || key in specialKeys ||
                (key.length == 1 && key[0].isDigit())
            ) Color.WHITE else 0xFF1B2130.toInt()
        )
        btn.elevation = dp(3).toFloat()
        val margin = dp(1)
        (btn.layoutParams as LinearLayout.LayoutParams).setMargins(
            margin, margin, margin, margin
        )
    }

    private fun vibrate() {
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(12)
            }
        } catch (_: Exception) {
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun aiEnabled(): Boolean =
        getSharedPreferences("ai_prefs", MODE_PRIVATE).getBoolean("ai_enabled", false)

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        composing = ""
        clipboardMode = false
        punctuationMode = false
        setInputView(onCreateInputView())
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(
            oldSelStart, oldSelEnd, newSelStart, newSelEnd,
            candidatesStart, candidatesEnd
        )
        // 커서를 다른 곳으로 옮기면 조합을 확정해, 백스페이스가 옮긴 곳에서 동작하게 합니다.
        if (composing.isNotEmpty() && candidatesStart >= 0 &&
            (newSelStart < candidatesStart || newSelStart > candidatesEnd)
        ) {
            currentInputConnection?.finishComposingText()
            composing = ""
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        finishComposing()
        backspaceRepeating = false
        super.onFinishInputView(finishingInput)
    }

    private fun onKey(key: String) {
        vibrate()
        val ic = currentInputConnection ?: return
        when (key) {
            "⌫" -> onBackspace()
            "⏎" -> {
                if (voiceContinuous) stopVoiceInput()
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
            "🎤" -> startVoiceInput()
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
                if (korean) pressHistory.add(input)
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
        if (pressHistory.isNotEmpty()) {
            pressHistory.removeAt(pressHistory.lastIndex)
        }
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
            ic.commitText(
                TypoCorrector.correctWithPresses(composing, pressHistory), 1
            )
            composing = ""
        }
        pressHistory.clear()
    }

    // 비밀번호 입력창에서는 AI 교정으로 내용을 밖으로 보내지 않습니다.
    private fun isSensitiveField(): Boolean {
        val type = currentInputEditorInfo?.inputType ?: return false
        val variation = type and android.text.InputType.TYPE_MASK_VARIATION
        val cls = type and android.text.InputType.TYPE_MASK_CLASS
        if (cls == android.text.InputType.TYPE_CLASS_NUMBER ||
            cls == android.text.InputType.TYPE_CLASS_PHONE ||
            cls == android.text.InputType.TYPE_CLASS_DATETIME
        ) return true
        return variation == android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            (cls == android.text.InputType.TYPE_CLASS_NUMBER &&
                variation == android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    private fun commitWordWithSpace() {
        val ic = currentInputConnection ?: return
        val word = composing
        composing = ""
        val presses = pressHistory.toList()
        pressHistory.clear()
        if (word.isEmpty()) {
            ic.commitText(" ", 1)
            return
        }
        val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
        val endpoint = prefs.getString("endpoint", "") ?: ""
        val apiKey = prefs.getString("api_key", "") ?: ""
        val model = prefs.getString("model", "") ?: ""
        if (aiEnabled() && !isSensitiveField() && word.none { it.isDigit() } && endpoint.isNotBlank() && apiKey.isNotBlank()) {
            ic.commitText("$word ", 1)
            thread {
                val corrected = AiCorrector.correct(word, endpoint, apiKey, model)
                    ?: TypoCorrector.correctWithPresses(word, presses)
                if (corrected != word) {
                    mainHandler.post {
                        val conn = currentInputConnection ?: return@post
                        conn.deleteSurroundingText(word.length + 1, 0)
                        conn.commitText("$corrected ", 1)
                    }
                }
            }
        } else {
            ic.commitText(TypoCorrector.correctWithPresses(word, presses) + " ", 1)
        }
    }

    /** 마침표 길게 누르기: 입력한 전체 텍스트 맞춤법 교정 */
    private fun correctWholeText() {
        val ic = currentInputConnection ?: return
        finishComposing()
        val before = ic.getTextBeforeCursor(2000, 0)?.toString() ?: return
        if (before.isBlank()) return
        val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
        val endpoint = prefs.getString("endpoint", "") ?: ""
        val apiKey = prefs.getString("api_key", "") ?: ""
        val model = prefs.getString("model", "") ?: ""
        if (aiEnabled() && !isSensitiveField() && endpoint.isNotBlank() && apiKey.isNotBlank()) {
            thread {
                val corrected = AiCorrector.correct(before, endpoint, apiKey, model)
                if (!corrected.isNullOrBlank() && corrected != before) {
                    mainHandler.post {
                        val conn = currentInputConnection ?: return@post
                        conn.deleteSurroundingText(before.length, 0)
                        conn.commitText(corrected, 1)
                    }
                }
            }
        } else {
            val corrected = before.split(" ").joinToString(" ") {
                TypoCorrector.correct(it)
            }
            if (corrected != before) {
                ic.deleteSurroundingText(before.length, 0)
                ic.commitText(corrected, 1)
            }
        }
    }

    private fun punctuationView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF2B3245.toInt(), 0xFF171B26.toInt())
            )
            setPadding(4, 4, 4, 4)
        }
        val marks = listOf("?", "!", ",", ".", ";", ":", "'", "\"", "(", ")")
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(64)
            )
        }
        marks.forEach { mark ->
            row.addView(Button(this).apply {
                text = mark
                isAllCaps = false
                textSize = 18f
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f
                )
                styleKey(this, mark)
                setOnClickListener {
                    vibrate()
                    currentInputConnection?.commitText(mark, 1)
                    punctuationMode = false
                    setInputView(onCreateInputView())
                }
            })
        }
        root.addView(row)
        root.addView(Button(this).apply {
            text = "← 키보드"
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)
            )
            setOnClickListener {
                punctuationMode = false
                setInputView(onCreateInputView())
            }
        })
        return root
    }

    // ---------- 음성 인식 ----------

    private fun startVoiceInput() {
        if (voiceContinuous) {
            stopVoiceInput()
            return
        }
        voiceContinuous = true
        finishComposing()
        listenOnce()
    }

    private fun stopVoiceInput() {
        voiceContinuous = false
        speechRecognizer?.stopListening()
        speechRecognizer?.destroy()
        speechRecognizer = null
        Toast.makeText(this, "음성 인식 종료", Toast.LENGTH_SHORT).show()
    }

    private fun listenOnce() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "음성 인식을 쓸 수 없습니다", Toast.LENGTH_SHORT).show()
            return
        }
        speechRecognizer?.destroy()
        val recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Toast.makeText(
                    this@SimpleImeService,
                    "말씀하세요 · 🎤나 엔터로 종료",
                    Toast.LENGTH_SHORT
                ).show()
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                if (voiceContinuous &&
                    (error == SpeechRecognizer.ERROR_NO_MATCH ||
                        error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
                ) {
                    listenOnce()
                    return
                }
                voiceContinuous = false
                val message = when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        "마이크 권한이 필요합니다. 앱을 열어 권한을 허용하세요"
                    SpeechRecognizer.ERROR_NO_MATCH -> "인식하지 못했습니다"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "소리가 없습니다"
                    else -> "음성 인식 오류 ($error)"
                }
                Toast.makeText(this@SimpleImeService, message, Toast.LENGTH_SHORT).show()
            }
            override fun onResults(results: Bundle?) {
                val texts = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )
                val text = texts?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    currentInputConnection?.commitText(text, 1)
                }
                if (voiceContinuous) listenOnce()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                if (korean) "ko-KR" else "en-US"
            )
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        recognizer.startListening(intent)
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

    private fun pinnedClips(): MutableList<String> {
        val raw = getSharedPreferences("clip_prefs", MODE_PRIVATE)
            .getString("pinned", "[]") ?: "[]"
        val list = mutableListOf<String>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) list.add(arr.getString(i))
        } catch (_: Exception) {
        }
        return list
    }

    private fun savePinnedClips(list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        getSharedPreferences("clip_prefs", MODE_PRIVATE)
            .edit().putString("pinned", arr.toString()).apply()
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
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF2B3245.toInt(), 0xFF171B26.toInt())
            )
            setPadding(dp(8), dp(8), dp(8), dp(8))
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
            text = "기록 지우기 (고정 제외)"
        })
        root.addView(header)

        val pinned = pinnedClips()
        val history = pinned + clipboardHistory().filter { it !in pinned }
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
                    text = (if (item in pinned) "📌 " else "") +
                        item.replace("\n", " ").take(80)
                    isAllCaps = false
                    gravity = Gravity.START or Gravity.CENTER_VERTICAL
                    setPadding(dp(12), 0, dp(12), 0)
                    background = GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        intArrayOf(0xFF3D465E.toInt(), 0xFF2A3040.toInt())
                    ).apply {
                        cornerRadius = dp(12).toFloat()
                        setStroke(dp(1), 0xFF4A5570.toInt())
                    }
                    elevation = dp(4).toFloat()
                    setTextColor(0xFFF4F6FB.toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(52)
                    ).apply {
                        setMargins(0, dp(4), 0, dp(4))
                    }
                    setOnClickListener {
                        vibrate()
                        currentInputConnection?.commitText(item, 1)
                        clipboardMode = false
                        setInputView(onCreateInputView())
                    }
                    setOnLongClickListener {
                        vibrate()
                        val current = pinnedClips()
                        if (item in current) current.remove(item) else current.add(0, item)
                        savePinnedClips(current)
                        setInputView(onCreateInputView())
                        true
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
