package com.example.test01

import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Context
import android.content.res.ColorStateList
import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.graphics.drawable.RippleDrawable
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
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.util.Size
import android.view.inputmethod.InlineSuggestionsRequest
import android.view.inputmethod.InlineSuggestionsResponse
import android.widget.inline.InlinePresentationSpec
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

class SimpleImeService : InputMethodService() {

    private var korean = true
    private var shiftOn = false
    private var symbolMode = false
    private var clipboardMode = false
    private var punctuationMode = false
    private var pendingAccidentalPunct = false
    private var lastTapAt = 0L
    private var lastTapPos = -1
    private var lastKeyAt = 0L
    private var symbolPage2 = false
    // v2.26: 아래줄 왼쪽 기호 버튼을 길게 눌러 여는 빠른 기호 팝업.
    private var quickSymbolMode = false
    private var composing = ""
    private var composingStart = -1
    private var composingEnd = -1
    // 직전 조합 길이입니다. 선택 변경이 되울림인지 커서 이동인지
    // SelectionSync가 시간(350ms)이 아니라 위치로 판정할 때 씁니다.
    private var prevComposingLength = 0
    // 추천 줄에서 사용자가 직접 고른 후보는 확정 때 자동 교정으로
    // 다시 바꾸지 않습니다.
    private var composingChosen = false
    // 기록 지우기 직후 현재 클립이 다시 기록에 쌓이지 않게 막습니다.
    private var suppressedClipText: String? = null
    // AI 요청은 한 번에 하나만 보냅니다. 빨리 칠 때 단어마다
    // 스레드와 API 요청이 쌓이는 것을 막습니다.
    private val aiInFlight = AtomicBoolean(false)
    // 숫자·비밀번호 입력창에서 영문으로 강제하기 전의 한글 상태입니다.
    // 일반 입력창으로 돌아오면 원래 상태로 되돌립니다.
    private var koreanBeforeForcedEnglish: Boolean? = null
    // v2.22: 설정 화면 '내 단어 사전'을 마지막으로 불러온 원문입니다.
    // 입력창을 열 때마다 비교해 바뀌었으면 다시 적재합니다.
    private var lastUserDictRaw: String? = null
    private var userDictLoaded = false
    private val pressHistory = mutableListOf<String>()
    // 누른 키의 터치 좌표입니다(KeyGeometry 8칸 좌표계). pressHistory와
    // 같은 길이로 유지하고, 교정·백스페이스로 조합을 다시 맞춘 자리는
    // 좌표가 없으니 null입니다.
    private val pressTouches = mutableListOf<Pair<Float, Float>?>()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var backspaceRepeating = false
    private var speechRecognizer: SpeechRecognizer? = null
    private var voiceContinuous = false
    private var keyPreview: TextView? = null
    private var inlineStrip: LinearLayout? = null
    private var suggestionStrip: LinearLayout? = null
    private val previewHandler = Handler(Looper.getMainLooper())
    private var clipListener: ClipboardManager.OnPrimaryClipChangedListener? = null
    private val suggestionRefresh = Runnable { refreshSuggestions() }
    // 추천 후보 계산은 키 눌림 경로(메인 스레드)에서 빼서
    // 백그라운드에서 합니다. 계산이 늦게 끝나도 그 사이 친
    // 글자와 다르면 결과를 버립니다.
    private val suggestionExecutor = Executors.newSingleThreadExecutor()
    // AI 교정·OOV 근사 검색은 전용 단일 스레드에서 돌립니다.
    // thread {}를 매번 만들면 요청이 쌓일 때 스레드가 늘어납니다.
    private val aiExecutor = Executors.newSingleThreadExecutor()
    // 교정 직후 추천 줄 ↺ 원문 되돌리기용입니다.
    private var pendingUndoOriginal: String? = null
    private var pendingUndoCorrected: String? = null
    private var pendingUndoAtMs = 0L
    private val suggestionGeneration = AtomicInteger(0)
    // 시프트는 화면을 통째로 다시 만들지 않고 키 글자만 바꿉니다.
    // 다시 만들면 키 수십 개를 새로 그리는 동안 다음 터치가
    // 옛 화면으로 가서 씹힐 수 있습니다.
    private val keyButtons = mutableListOf<Pair<Button, String>>()
    private var cachedVibrator: Vibrator? = null
    // 누르는 순간 입력한 키를 길게 누르기로 바꿀 때 되돌릴 상태입니다.
    private var keyPressGeneration = 0
    private var undoGeneration = -1
    private var undoComposing = ""
    private var undoPresses: List<String> = emptyList()
    private var undoTouches: List<Pair<Float, Float>?> = emptyList()
    private var undoChosen = false
    private var undoPrevLength = 0
    private var undoShiftOn = false
    private var backspaceRunnable: Runnable? = null

    override fun onCreate() {
        super.onCreate()
        // 구간 교정 색인은 배경에서 미리 만들어 확정 순간을 늦추지 않습니다.
        Thread { TypoCorrector.warmUpSegmentedCorrection() }.start()
        // 복사할 때마다 기록에 쌓습니다. 키보드를 열 때 한 번만
        // 읽으면 두 번째 복사가 기록에 안 남습니다.
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val listener = ClipboardManager.OnPrimaryClipChangedListener {
            // 새로 복사한 경우입니다. 기록 지우기로 막아 둔 같은
            // 내용이라도 다시 복사하면 기록에 남아야 합니다.
            suppressedClipText = null
            rememberClipboard()
            if (clipboardMode) setInputView(onCreateInputView())
        }
        clipListener = listener
        clipboard.addPrimaryClipChangedListener(listener)
        rememberClipboard()
        // 교정 거부(학습 금지) 목록을 불러옵니다.
        // 사용자 사전이 저장돼 있으면 검증해 얹습니다.
        val savedDict = getSharedPreferences(
            UserDictionaryUi.PREFS, MODE_PRIVATE
        ).getString(UserDictionaryUi.KEY_TEXT, null)
        lastUserDictRaw = savedDict
        userDictLoaded = true
        TypoCorrector.loadUserDictionary(savedDict)
        CorrectionGuard.loadBlocked(
            getSharedPreferences(UserDictionaryUi.GUARD_PREFS, MODE_PRIVATE)
                .getStringSet(UserDictionaryUi.KEY_BLOCKED, emptySet())
                ?: emptySet()
        )
    }

    override fun onDestroy() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipListener?.let { clipboard.removePrimaryClipChangedListener(it) }
        backspaceRepeating = false
        backspaceRunnable?.let { mainHandler.removeCallbacks(it) }
        backspaceRunnable = null
        suggestionGeneration.incrementAndGet()
        suggestionExecutor.shutdownNow()
        aiExecutor.shutdownNow()
        voiceContinuous = false
        speechRecognizer?.destroy()
        speechRecognizer = null
        mainHandler.removeCallbacksAndMessages(null)
        previewHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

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
    // !#1 기호 배치 (사진 기준)
    private val symbolRows = listOf(
        listOf("+", "×", "÷", "=", "/", "_", "<", ">", "[", "]"),
        listOf("!", "@", "#", "₩", "%", "^", "&", "*", "(", ")"),
        listOf("1/2", "-", "'", "\"", ":", ";", ",", "?", "⌫")
    )
    private val symbolRows2 = listOf(
        listOf("{", "}", "$", "\\", "|", "~", "`", "•", "○", "●"),
        listOf("■", "□", "▲", "△", "▼", "▽", "◆", "◇", "★", "☆"),
        listOf("2/2", "←", "→", "↑", "↓", "♥", "♡", "♪", "⌫")
    )

    private fun lastPunct(): String =
        InputGuard.sanitizePunct(
            getSharedPreferences("kb_prefs", MODE_PRIVATE)
                .getString("last_punct", ".")
        )

    private fun setLastPunct(mark: String) {
        getSharedPreferences("kb_prefs", MODE_PRIVATE)
            .edit().putString("last_punct", InputGuard.sanitizePunct(mark)).apply()
    }

    override fun onCreateInputView(): View {
        // 클립보드 기록은 복사 리스너와 서비스 시작 때만 쌓습니다.
        // 화면을 다시 만들 때마다(시프트·모드 전환) 읽으면 느려지고,
        // 기록 지우기 직후에는 지운 내용이 바로 되살아납니다.
        val content = if (clipboardMode) clipboardView() else keyboardView()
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
        val suggestions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(2), dp(6), dp(2))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40)
            )
        }
        suggestionStrip = suggestions
        column.addView(suggestions)
        column.addView(content)
        // 마침표 팝업·빠른 기호 팝업: 추천 줄까지 원래 키보드 전체를
        // 약간 블러 처리하고 사진처럼 가운데 카드로 띄웁니다.
        if ((punctuationMode || quickSymbolMode) && Build.VERSION.SDK_INT >= 31) {
            column.setRenderEffect(
                android.graphics.RenderEffect.createBlurEffect(
                    14f, 14f, android.graphics.Shader.TileMode.CLAMP
                )
            )
        }
        refreshSuggestions()
        val frame = FrameLayout(this)
        frame.addView(column)
        // 시스템 내비게이션 바와 겹치지 않도록 루트 뷰에 여백 적용
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        frame.setOnApplyWindowInsetsListener { v, insets ->
        val bars = insets.getInsets(
        WindowInsets.Type.systemBars() or WindowInsets.Type.ime()
        )
        v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        insets
        }
        }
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
        if (punctuationMode || quickSymbolMode) {
            // 스크림 높이를 고정값으로 두면 그만큼 입력 창이 커져
            // 키보드가 위로 밀려 올라갑니다. 실제 키보드 높이를 재서
            // 딱 그만큼만 덮어야 키보드가 아래쪽에 그대로 있습니다.
            column.measure(
                View.MeasureSpec.makeMeasureSpec(
                    resources.displayMetrics.widthPixels,
                    View.MeasureSpec.EXACTLY
                ),
                View.MeasureSpec.makeMeasureSpec(
                    0, View.MeasureSpec.UNSPECIFIED
                )
            )
            // 팝업 바깥을 누르면 닫히고, 블러된 키보드가
            // 팝업 아래에서 눌리지 않도록 전체를 덮습니다.
            val scrim = View(this).apply {
                setBackgroundColor(0x33000000)
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    column.measuredHeight
                )
                setOnClickListener {
                    punctuationMode = false
                    quickSymbolMode = false
                    setInputView(onCreateInputView())
                }
            }
            frame.addView(scrim)
            val popup = if (quickSymbolMode) quickSymbolView() else punctuationView()
            popup.elevation = dp(16).toFloat()
            // 빠른 기호는 7칸 두 줄이라 조금 더 넓게 펼쳐 글자가 잘리지
            // 않게 하고, 기존 구두점 팝업은 원래 너비 그대로 둡니다.
            val popupWidth = (resources.displayMetrics.widthPixels *
                (if (quickSymbolMode) 0.86f else 0.72f)).toInt()
            popup.layoutParams = FrameLayout.LayoutParams(
                popupWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                // 프레임 높이가 키보드 높이와 같으므로 가운데 정렬이
                // 곧 키보드 영역 한가운데입니다.
                gravity = Gravity.CENTER
            }
            frame.addView(popup)
        }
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
        // 키마다 애니메이터를 새로 만들면 빠른 입력에서 그만큼
        // 메인 스레드가 바빠집니다. 그냥 잠깐 보여 주고 숨깁니다.
        previewHandler.removeCallbacksAndMessages(null)
        previewHandler.postDelayed({
            preview.visibility = View.GONE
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
        keyButtons.clear()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF2B3245.toInt(), 0xFF171B26.toInt())
            )
            setPadding(4, 4, 4, 4)
        }
        root.addView(keyRow(numberRow, heightDp = 50, stagger = 0))
        when {
            symbolMode -> {
                val rows = if (symbolPage2) symbolRows2 else symbolRows
                root.addView(keyRow(rows[0], stagger = 0))
                root.addView(keyRow(rows[1], stagger = 0))
                root.addView(
                    keyRow(
                        rows[2],
                        weights = listOf(1.5f) + List(7) { 1f } + listOf(1.5f)
                    )
                )
                root.addView(bottomRow())
            }
            korean -> {
                root.addView(keyRow(koRows[0], heightDp = 60, gridUnits = 8))
                root.addView(keyRow(koRows[1], heightDp = 60, gridUnits = 8))
                // ㅋ줄은 이전 위치 그대로, 백스페이스는 ㅡ 오른쪽의
                // 빈 0.5칸까지 합쳐 1.5칸으로 넓혔습니다. ㅡ와 ⌫ 사이에
                // 터치가 먹히지 않던 틈이 없어지고 ⌫를 누르려다 빗나가는
                // 일이 줄어듭니다. ㅡ의 터치 영역은 그대로입니다.
                // 좌표는 KeyGeometry와 같습니다.
                root.addView(
                    keyRow(
                        koRows[2].dropLast(1) + listOf("⌫"),
                        weights = listOf(1f, 1f, 1f, 1f, 1f, 1f, 1.5f),
                        heightDp = 60,
                        gridUnits = 8,
                        leftSpacer = 0.5f
                    )
                )
                root.addView(bottomRow())
            }
            else -> {
                // qwer 10키 좌우 꽉 차게, asdf 9키는 같은 키 너비로
                // 양쪽 반 칸 여백을 둬 약간 엇갈리게 배치합니다.
                root.addView(keyRow(enRows[0], stagger = 0))
                root.addView(
                    keyRow(
                        listOf("") + enRows[1] + listOf(""),
                        weights = listOf(0.5f) + List(9) { 1f } + listOf(0.5f)
                    )
                )
                // zxcv 줄: 양쪽 기능키(⇧·⌫)를 넓게, 글자 키는 위 줄과
                // 같은 너비로 두고 약간 엇갈리게 배치합니다.
                root.addView(
                    keyRow(
                        listOf("⇧") + enRows[2].subList(1, 8) + listOf("⌫"),
                        weights = listOf(1.5f) + List(7) { 1f } + listOf(1.5f)
                    )
                )
                root.addView(bottomRow())
            }
        }
        return root
    }

    /**
     * 아래 줄: 한글/영어/기호 모두 같은 위치.
     * 맨 왼쪽 기호 버튼은 짧게 누르면 기호 레이어를 열고 닫으며,
     * 길게 누르면 빠른 기호 팝업(? ! . , ~ - / @ ' " ( ) : ;)을 엽니다.
     * 오른쪽 구두점 버튼은 예전처럼 마지막 기호를 기억하고 길게 누르면
     * 구두점 팝업이 열립니다 — 왼쪽 버튼이 생겨도 그대로 살립니다.
     */
    private fun bottomRow(): LinearLayout =
        if (symbolMode) {
            keyRow(
                listOf("가", "한/영", ",", " ", lastPunct(), "⏎"),
                weights = SymbolPopup.symbolBottomWeights,
                punctPopupKey = lastPunct(),
                quickSymbolKey = SymbolPopup.LEFT_KEY_SYMBOL_MODE
            )
        } else {
            keyRow(
                listOf("?!", "한/영", "📋", " ", lastPunct(), "🎤", "⏎"),
                weights = SymbolPopup.normalBottomWeights,
                punctPopupKey = lastPunct(),
                quickSymbolKey = SymbolPopup.LEFT_KEY
            )
        }

    private fun keyRow(
        keys: List<String>,
        weights: List<Float>? = null,
        heightDp: Int = 58,
        stagger: Int = -1,
        gridUnits: Int = 10,
        leftSpacer: Float = -1f,
        // 아래줄 구두점 키입니다. 팝업에서 #·♡ 같은 기호를 골라
        // 이 키가 그 기호로 바뀌어도 길게 눌러 팝업을 다시 열 수
        // 있어야 합니다. 예전에는 . , ! ? 일 때만 열려서, 다른
        // 기호를 고르면 팝업으로 돌아갈 길이 없었습니다.
        punctPopupKey: String? = null,
        // 아래줄 맨 왼쪽 기호 버튼의 키 토큰입니다. 이 키만 누르는
        // 순간이 아니라 손을 뗄 때 동작하게 따로 붙입니다.
        quickSymbolKey: String? = null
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
            val label = keyLabel(key)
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
            keyButtons.add(btn to key)
            if (key == "⌫") attachBackspaceRepeat(btn)
            else if (quickSymbolKey != null && key == quickSymbolKey) {
                // 맨 아래 왼쪽 기호 버튼: 짧은 탭은 기존 기호 레이어 전환을
                // 그대로 하고, 길게 누르면 빠른 기호 팝업을 엽니다.
                // 누르는 순간 레이어를 바꾸면 화면이 다시 만들어져 버튼이
                // 사라지므로, 이 키만 손을 뗄 때(탭) 동작하게 합니다.
                attachSymbolKeyTouch(btn, key)
            } else {
                // 모든 키를 누르는 순간 입력합니다. 스페이스·구두점도
                // 마찬가지라, 빠르게 겹쳐 쳐도 누른 순서대로 들어갑니다.
                // 길게 누르기가 되면 방금 들어간 스페이스·구두점을
                // 지우고 전체 교정·팝업을 엽니다.
                attachKeyTouch(btn, key)
                longPressSymbols[key]?.let { symbol ->
                    btn.setOnLongClickListener {
                        vibrate()
                        // 누르는 순간 이미 들어간 글자를 되돌리고
                        // 기호로 바꿉니다.
                        undoLastKeyInput()
                        finishComposing()
                        currentInputConnection?.commitText(symbol, 1)
                        true
                    }
                }
                // 구두점 팝업은 아래줄 키에서만, 기억된 기호가
                // 무엇이든 길게 눌러 열 수 있게 합니다.
                if (punctPopupKey != null && key == punctPopupKey) {
                    btn.setOnLongClickListener {
                        vibrate()
                        // 누르는 순간 들어간 구두점을 지우고 팝업을 엽니다.
                        val ic = currentInputConnection
                        if (ic?.getTextBeforeCursor(1, 0)?.toString() ==
                            key
                        ) {
                            ic.deleteSurroundingText(1, 0)
                        }
                        finishComposing()
                        punctuationMode = true
                        quickSymbolMode = false
                        setInputView(onCreateInputView())
                        true
                    }
                }
                if (key == " ") {
                    btn.setOnLongClickListener {
                        vibrate()
                        // 누르는 순간 들어간 스페이스를 지우고
                        // 전체 교정을 합니다.
                        val ic = currentInputConnection
                        if (ic?.getTextBeforeCursor(1, 0)?.toString() ==
                            " "
                        ) {
                            ic.deleteSurroundingText(1, 0)
                        }
                        correctWholeText()
                        true
                    }
                }
            }
            rowView.addView(btn)
        }
        if (weights == null && keys.size < gridUnits) {
            val spacerWeight = (gridUnits - keys.size) / 2f
            rowView.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, spacerWeight
                )
            })
        }
        return rowView
    }

    private fun keyLabel(key: String): String = when {
        key == " " -> "space"
        // v2.26: 맨 아래 왼쪽 기호 버튼. 짧게 누르면 기호 레이어를 열고
        // 닫고, 길게 누르면 빠른 기호 팝업(? ! . , …)이 열립니다.
        key == "?!" -> "기호"
        key == "AI" -> if (aiEnabled()) "AI ON" else "AI OFF"
        shiftOn && korean && koShift.containsKey(key) -> koShift[key]!!
        shiftOn && !korean && key.length == 1 &&
            key[0].isLetter() -> key.uppercase()
        else -> key
    }

    /** 시프트 상태만 키 글자에 반영합니다. 화면 재생성은 하지 않습니다. */
    private fun updateShiftLabels() {
        for ((btn, key) in keyButtons) {
            if (!btn.isAttachedToWindow) continue
            val label = keyLabel(key)
            if (btn.text.toString() != label) btn.text = label
            if (key == "⇧") styleKey(btn, key)
        }
    }

    /**
     * 누르는 순간 입력한 마지막 키 하나를 입력 전 상태로 되돌립니다.
     * 길게 눌러 기호로 바꿀 때 씁니다. 그 사이 다른 키를 눌렀으면
     * generation이 달라져 되돌리지 않습니다.
     */
    private fun undoLastKeyInput() {
        if (undoGeneration != keyPressGeneration) return
        undoGeneration = -1
        composing = undoComposing
        pressHistory.clear()
        pressHistory.addAll(undoPresses)
        pressTouches.clear()
        if (undoTouches.size == undoPresses.size) {
            pressTouches.addAll(undoTouches)
        } else {
            repeat(undoPresses.size) { pressTouches.add(null) }
        }
        composingChosen = undoChosen
        prevComposingLength = undoPrevLength
        if (shiftOn != undoShiftOn) {
            shiftOn = undoShiftOn
            updateShiftLabels()
        }
        currentInputConnection?.setComposingText(composing, 1)
    }

    /** 누른 키 기록과 터치 좌표를 함께 비우고 새 기록에 맞춥니다. */
    private fun resetPressHistory(presses: List<String> = emptyList()) {
        pressHistory.clear()
        pressHistory.addAll(presses)
        pressTouches.clear()
        repeat(presses.size) { pressTouches.add(null) }
    }

    /**
     * 확정 순간의 교정입니다. 기존 자동 교정 대상이면 전체 교정을
     * 보고, 아니면 터치 지점이 키 경계에 가까운 자리의 이웃 키
     * (자음·모음) 교정만 따로 봅니다.
     */
    private fun finalCorrection(
        word: String,
        presses: List<String>,
        touches: List<Pair<Float, Float>?>
    ): String {
        return if (shouldAutoCorrect(word, presses)) {
            TypoCorrector.correctWithPresses(
                word, presses, autoOnly = true, final = true,
                touches = touches, korean = korean
            )
        } else {
            TypoCorrector.correctTouchOnly(
                word, presses, touches, korean = korean
            )
        }
    }

    private fun saveBlockedWords() {
        getSharedPreferences("correction_guard", MODE_PRIVATE)
            .edit()
            .putStringSet(
                "never_auto_correct", CorrectionGuard.blockedWords()
            )
            .apply()
    }

    /**
     * 자동 교정이 확정됐을 때 기록합니다. 교정 직후 백스페이스나
     * 추천 줄 ↺ 원문 되돌리기로 거부하면 학습 금지 목록에
     * 들어갑니다. 민감 입력창·숫자 섞인 단어는 기록하지 않습니다.
     */
    private fun recordFinalCorrection(original: String, corrected: String) {
        if (original == corrected) return
        val sensitive = isSensitiveField()
        CorrectionGuard.recordCorrection(original, corrected, sensitive)
        if (!sensitive && original.none { it.isDigit() }) {
            pendingUndoOriginal = original
            pendingUndoCorrected = corrected
            pendingUndoAtMs = System.currentTimeMillis()
        }
    }

    /**
     * 누르는 순간(ACTION_DOWN) 바로 입력합니다. 예전에는 손을 뗄 때
     * 입력해서 반응이 한 박자 늦었고, 빠르게 치다 손가락이 미끄러지거나
     * 다른 키를 먼저 누르면 입력이 씹혔습니다. 두 손가락으로 번갈아
     * 칠 때의 두 번째 손가락(ACTION_POINTER_DOWN)도 같은 키 입력으로
     * 봅니다. 길게 누르기는 타이머로 처리하고, 기호로 바꿀 때는
     * 누르는 순간 들어간 글자를 되돌립니다.
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun attachKeyTouch(btn: Button, key: String) {
        var activePointerId = -1
        var longPressed = false
        var firedOnDown = false
        var longPressRunnable: Runnable? = null
        btn.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN,
                MotionEvent.ACTION_POINTER_DOWN -> {
                    // 같은 키를 두 손가락으로 눌러도 한 번만 입력합니다.
                    if (activePointerId != -1) return@setOnTouchListener true
                    activePointerId =
                        event.getPointerId(event.actionIndex)
                    showKeyPreview(key, btn)
                    longPressed = false
                    firedOnDown = false
                    keyPressGeneration++
                    val generation = keyPressGeneration
                    // 누른 키 안의 터치 위치를 KeyGeometry 좌표로 옮겨
                    // 키 기록과 함께 남깁니다. 키 경계에 가까운 탭이면
                    // 교정이 이웃 키(자음·모음)를 후보로 봅니다.
                    val touch = KeyGeometry.toGridPoint(
                        key,
                        event.getX(event.actionIndex),
                        event.getY(event.actionIndex),
                        btn.width.toFloat(),
                        btn.height.toFloat(),
                        korean
                    )
                    // 길게 누르기 기호가 있는 키만 되돌릴 상태를 둡니다.
                    if (longPressSymbols.containsKey(key)) {
                        undoGeneration = generation
                        undoComposing = composing
                        undoPresses = pressHistory.toList()
                        undoTouches = pressTouches.toList()
                        undoChosen = composingChosen
                        undoPrevLength = prevComposingLength
                        undoShiftOn = shiftOn
                    }
                    firedOnDown = true
                    onKey(key, touch)
                    val runnable = Runnable {
                        // 화면이 다시 만들어졌거나 그 사이 다른 키를
                        // 눌렀으면 옛 길게 누르기가 뒤늦게 입력되지
                        // 않게 합니다.
                        if (btn.isAttachedToWindow &&
                            generation == keyPressGeneration
                        ) {
                            longPressed = btn.performLongClick()
                        }
                    }
                    longPressRunnable = runnable
                    mainHandler.postDelayed(runnable, 450)
                    true
                }
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_POINTER_UP -> {
                    if (event.getPointerId(event.actionIndex) !=
                        activePointerId
                    ) {
                        return@setOnTouchListener true
                    }
                    activePointerId = -1
                    longPressRunnable?.let {
                        mainHandler.removeCallbacks(it)
                    }
                    longPressRunnable = null
                    if (!firedOnDown && !longPressed) onKey(key)
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    activePointerId = -1
                    longPressRunnable?.let {
                        mainHandler.removeCallbacks(it)
                    }
                    longPressRunnable = null
                    // 누르는 순간 이미 입력한 키는 취소돼도 남습니다.
                    // 손가락이 미끄러져도 글자가 씹히지 않습니다.
                    true
                }
                else -> true
            }
        }
    }

    /**
     * 아래줄 맨 왼쪽 기호 버튼입니다.
     * - 짧은 탭(손을 뗄 때): 기존 기호 키 동작 그대로 — 일반 모드는
     *   기호 레이어(!#1) 열기, 기호 레이어는 한글("가")로 돌아가기.
     * - 길게 누르기: 빠른 기호 팝업(? ! . , ~ - / @ ' " ( ) : ;)을 엽니다.
     *   팝업에서 고른 기호는 조합 중인 글자를 확정한 뒤 바로 입력됩니다.
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun attachSymbolKeyTouch(btn: Button, key: String) {
        var activePointerId = -1
        var longPressed = false
        var longPressRunnable: Runnable? = null
        btn.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN,
                MotionEvent.ACTION_POINTER_DOWN -> {
                    if (activePointerId != -1) return@setOnTouchListener true
                    activePointerId =
                        event.getPointerId(event.actionIndex)
                    longPressed = false
                    showKeyPreview(key, btn)
                    val runnable = Runnable {
                        // 화면이 그 사이 바뀌었으면 옛 버튼에서 팝업을
                        // 다시 열지 않습니다.
                        if (btn.isAttachedToWindow) {
                            longPressed = true
                            vibrate()
                            quickSymbolMode = true
                            punctuationMode = false
                            setInputView(onCreateInputView())
                        }
                    }
                    longPressRunnable = runnable
                    mainHandler.postDelayed(runnable, 400)
                    true
                }
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_POINTER_UP -> {
                    if (event.getPointerId(event.actionIndex) !=
                        activePointerId
                    ) {
                        return@setOnTouchListener true
                    }
                    activePointerId = -1
                    longPressRunnable?.let {
                        mainHandler.removeCallbacks(it)
                    }
                    longPressRunnable = null
                    // 길게 누르기가 이미 팝업을 열었으면 탭 동작은 하지
                    // 않습니다. 짧은 탭일 때만 기존 기호 키 동작을 합니다.
                    if (!longPressed) onKey(key)
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    activePointerId = -1
                    longPressRunnable?.let {
                        mainHandler.removeCallbacks(it)
                    }
                    longPressRunnable = null
                    true
                }
                else -> true
            }
        }
    }

    /** 백스페이스 길게 누르면 연속 삭제 */
    @SuppressLint("ClickableViewAccessibility")
    private fun attachBackspaceRepeat(btn: Button) {
        var activePointerId = -1
        btn.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN,
                MotionEvent.ACTION_POINTER_DOWN -> {
                    if (activePointerId != -1) return@setOnTouchListener true
                    activePointerId =
                        event.getPointerId(event.actionIndex)
                    keyPressGeneration++
                    showKeyPreview("⌫", btn)
                    vibrate()
                    onBackspace()
                    backspaceRepeating = true
                    // 예약해 둔 반복이 겹치지 않게 이전 것을 지웁니다.
                    // 예전에는 빨리 눌렀다 떼고 다시 누르면 반복
                    // 타이머가 두 개 돌아 두 배로 지워졌습니다.
                    backspaceRunnable?.let {
                        mainHandler.removeCallbacks(it)
                    }
                    val runnable = object : Runnable {
                        override fun run() {
                            // 버튼이 화면에서 떨어졌는데 UP을 못 받으면
                            // 연속 삭제가 멈추지 않고 계속 지웁니다.
                            if (backspaceRepeating &&
                                btn.isAttachedToWindow
                            ) {
                                onBackspace()
                                mainHandler.postDelayed(this, 60)
                            } else {
                                backspaceRepeating = false
                            }
                        }
                    }
                    backspaceRunnable = runnable
                    mainHandler.postDelayed(runnable, 400)
                    true
                }
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_POINTER_UP -> {
                    if (event.getPointerId(event.actionIndex) !=
                        activePointerId
                    ) {
                        return@setOnTouchListener true
                    }
                    activePointerId = -1
                    backspaceRepeating = false
                    backspaceRunnable?.let {
                        mainHandler.removeCallbacks(it)
                    }
                    backspaceRunnable = null
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    activePointerId = -1
                    backspaceRepeating = false
                    backspaceRunnable?.let {
                        mainHandler.removeCallbacks(it)
                    }
                    backspaceRunnable = null
                    true
                }
                else -> true
            }
        }
    }

    private val vowelKeys = setOf("ㅐ", "ㅔ", "ㅗ", "ㅓ", "ㅏ", "ㅣ", "ㅜ", "ㅡ")
    private val specialKeys =
        setOf("⇧", "⌫", "한/영", "?!", "가", "📋", "🎤", "AI", "⏎", " ")

    private fun styleKey(btn: Button, key: String) {
        val colors = when {
            key == "⇧" && shiftOn ->
                intArrayOf(0xFF5B8DEF.toInt(), 0xFF3D5A80.toInt())
            key in vowelKeys -> intArrayOf(0xFF3D5A80.toInt(), 0xFF2C4460.toInt())
            key in specialKeys -> intArrayOf(0xFF4A4E69.toInt(), 0xFF343850.toInt())
            key.length == 1 && key[0].isDigit() ->
                intArrayOf(0xFF3A4157.toInt(), 0xFF2A2F42.toInt())
            else -> intArrayOf(0xFFF4F6FB.toInt(), 0xFFD8DEEB.toInt())
        }
        val shape = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, colors
        ).apply {
            cornerRadius = dp(8).toFloat()
            setStroke(dp(1), 0x33000000)
        }
        // 보이는 틈은 배경 안쪽 여백으로 만들고 버튼 자체는 칸을
        // 꽉 채웁니다. 예전에는 버튼 여백만큼 키 사이 틈이 터치를
        // 먹어서 가장자리를 누르면 키가 씹혔습니다.
        val inset = dp(1)
        btn.background = InsetDrawable(shape, inset, inset, inset, inset)
        // 배경을 GradientDrawable로 바꾸면 버튼 기본 리플이 사라집니다.
        // 누르는 동안 밝은 물결을 앞면(foreground)에 얹어, 키가 눌렸다는
        // 걸 손끝에서 바로 보이게 합니다.
        btn.foreground = RippleDrawable(
            ColorStateList.valueOf(0x40FFFFFF), null, null
        )
        btn.setTextColor(
            if (key in vowelKeys || key in specialKeys ||
                (key.length == 1 && key[0].isDigit())
            ) Color.WHITE else 0xFF1B2130.toInt()
        )
        btn.elevation = dp(3).toFloat()
        (btn.layoutParams as? LinearLayout.LayoutParams)?.setMargins(
            0, 0, 0, 0
        )
    }

    private fun vibrate() {
        try {
            val vibrator = cachedVibrator ?: (
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            ).also { cachedVibrator = it }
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

    /**
     * v2.22: 설정 화면의 '내 단어 사전'을 바꿨으면 키보드를 다시
     * 열 때 바로 반영합니다. 마지막으로 불러온 원문과 다를 때만
     * 검증·적재하므로 입력창을 열 때마다 드는 비용은 문자열 비교뿐입니다.
     */
    private fun syncUserDictionaryFromPrefs() {
        val raw = getSharedPreferences(
            UserDictionaryUi.PREFS, MODE_PRIVATE
        ).getString(UserDictionaryUi.KEY_TEXT, null)
        if (!userDictLoaded || raw != lastUserDictRaw) {
            lastUserDictRaw = raw
            userDictLoaded = true
            TypoCorrector.loadUserDictionary(raw)
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        syncUserDictionaryFromPrefs()
        composing = ""
        composingStart = -1
        composingEnd = -1
        prevComposingLength = 0
        composingChosen = false
        // A new editor must not inherit correction context from the previous field.
        resetPressHistory()
        pendingAccidentalPunct = false
        // 이전 입력창의 탭 기록이 새 입력창의 첫 선택과 합쳐져
        // 클립보드가 예상치 못하게 뜨지 않게 합니다.
        lastTapAt = 0L
        lastTapPos = -1
        backspaceRepeating = false
        clipboardMode = false
        punctuationMode = false
        quickSymbolMode = false
        symbolMode = false
        symbolPage2 = false
        shiftOn = false
        // 숫자·전화·날짜·이메일·비밀번호 입력창은 영문 쪽으로
        // 시작하되, 일반 입력창으로 돌아오면 원래 한글/영문
        // 상태를 되돌립니다. 예전에는 숫자 입력창을 한 번 거치면
        // 그 뒤로 계속 영문으로 남아 있었습니다.
        val type = info?.inputType ?: 0
        val cls = type and android.text.InputType.TYPE_MASK_CLASS
        val variation = type and android.text.InputType.TYPE_MASK_VARIATION
        val forcedEnglish = cls == android.text.InputType.TYPE_CLASS_NUMBER ||
            cls == android.text.InputType.TYPE_CLASS_PHONE ||
            cls == android.text.InputType.TYPE_CLASS_DATETIME ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_URI ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        if (forcedEnglish) {
            if (koreanBeforeForcedEnglish == null) {
                koreanBeforeForcedEnglish = korean
            }
            korean = false
        } else {
            koreanBeforeForcedEnglish?.let { korean = it }
            koreanBeforeForcedEnglish = null
        }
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
        // 선택 변경이 방금 넣은 조합 글자의 되울림인지, 사용자가
        // 커서를 옮긴 것인지 시간(350ms)이 아니라 커서 위치와
        // 조합 영역으로 판정합니다. 되울림이 늦게 도착해도 조합이
        // 확정돼 자모가 낱자로 끊기지 않고, 반대로 입력 직후
        // 커서를 옮기면 바로 확정됩니다. 판정 로직은 SelectionSync에
        // 있고 단위 테스트로 검증합니다.
        if (composing.isNotEmpty()) {
            val trackedEnd = if (composingStart >= 0) {
                composingStart + composing.length
            } else {
                composingEnd
            }
            val hasCandidateRange = candidatesStart >= 0 &&
                candidatesEnd > candidatesStart
            // 커서 앞 글자는 판정에 꼭 필요할 때만 읽습니다.
            val textBeforeCursor = if (!hasCandidateRange &&
                !(newSelStart == newSelEnd && trackedEnd >= 0 &&
                    newSelStart == trackedEnd)
            ) {
                currentInputConnection
                    ?.getTextBeforeCursor(composing.length, 0)?.toString()
            } else {
                null
            }
            when (
                SelectionSync.decide(
                    composingLength = composing.length,
                    composingStart = composingStart,
                    composingEnd = composingEnd,
                    oldSelStart = oldSelStart,
                    newSelStart = newSelStart,
                    newSelEnd = newSelEnd,
                    candidatesStart = candidatesStart,
                    candidatesEnd = candidatesEnd,
                    prevComposingLength = prevComposingLength,
                    textBeforeCursor = textBeforeCursor,
                    composingText = composing
                )
            ) {
                SelectionAction.ECHO_KEEP -> return
                SelectionAction.ECHO_LEARN -> {
                    if (hasCandidateRange) {
                        composingStart = candidatesStart
                        composingEnd = candidatesEnd
                    } else if (newSelStart == newSelEnd) {
                        composingEnd = newSelStart
                        composingStart = newSelStart - composing.length
                    }
                    return
                }
                SelectionAction.CLEAR_ONLY -> {
                    // 편집기가 이미 조합을 확정하고 커서를 옮긴
                    // 상태입니다. 여기서 다시 확정하거나 선택을
                    // 되돌리면 교정본이 탭한 위치에 복제될 수 있어
                    // 로컬 상태만 비웁니다.
                    composing = ""
                    composingStart = -1
                    composingEnd = -1
                    prevComposingLength = 0
                    composingChosen = false
                    resetPressHistory()
                    clearSuggestions()
                    return
                }
                SelectionAction.FINISH_COMMIT -> {
                    // 단모음·단자음·쌍자음 자동 교정은 커서를 옮겨
                    // 확정할 때도 똑같이 적용하고, 추천 줄도 함께
                    // 비웁니다. 맞춤법은 자동 교체하지 않습니다.
                    val ic = currentInputConnection
                    val regionStart = if (candidatesStart >= 0) {
                        candidatesStart
                    } else {
                        composingStart
                    }
                    val regionEnd = if (candidatesStart >= 0) {
                        candidatesEnd
                    } else {
                        composingEnd
                    }
                    var lengthDelta = 0
                    if (ic != null && regionStart >= 0) {
                        val corrected = finalCorrection(
                            composing, pressHistory, pressTouches.toList()
                        )
                        if (corrected != composing) {
                            if (candidatesStart < 0 &&
                                regionEnd > regionStart
                            ) {
                                ic.setComposingRegion(regionStart, regionEnd)
                            }
                            ic.setComposingText(corrected, 1)
                            lengthDelta = corrected.length - composing.length
                        }
                    }
                    ic?.finishComposingText()
                    // 확정 과정에서 커서가 단어 끝으로 가 버리므로,
                    // 사용자가 탭한 위치로 되돌립니다. 교정으로
                    // 길이가 바뀌었으면 조합 영역 뒤 위치만 그만큼
                    // 밀어 줍니다.
                    if (ic != null && regionStart >= 0) {
                        fun adjusted(pos: Int): Int = when {
                            pos <= regionStart -> pos
                            pos >= regionEnd -> pos + lengthDelta
                            else -> minOf(
                                pos,
                                regionStart + composing.length + lengthDelta
                            )
                        }
                        ic.setSelection(
                            adjusted(newSelStart), adjusted(newSelEnd)
                        )
                    }
                    composing = ""
                    composingStart = -1
                    composingEnd = -1
                    prevComposingLength = 0
                    composingChosen = false
                    resetPressHistory()
                    clearSuggestions()
                    return
                }
                SelectionAction.NONE -> Unit
            }
        }
        // 글자 칠 곳을 두 번 누르면 붙여넣기 패널을 띄웁니다.
        // 타이핑 직후의 커서 이동은 탭으로 세지 않습니다.
        val now = System.currentTimeMillis()
        // 예상치 못하게 뜨지 않도록, 더블클릭으로 단어가 선택된
        // 경우에만 붙여넣기 패널을 띄웁니다.
        if (composing.isEmpty() && !clipboardMode &&
            now - lastKeyAt > 600 && newSelEnd > newSelStart
        ) {
            if (now - lastTapAt < 700 &&
                kotlin.math.abs(newSelStart - lastTapPos) <= 10
            ) {
                lastTapAt = 0L
                clipboardMode = true
                setInputView(onCreateInputView())
            } else {
                lastTapAt = now
                lastTapPos = newSelStart
            }
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        finishComposing()
        backspaceRepeating = false
        // 입력창을 떠나면 음성 인식도 멈춥니다. 계속 듣고 있으면
        // 다음 입력창에 말한 내용이 들어갈 수 있습니다.
        if (voiceContinuous) stopVoiceInput()
        super.onFinishInputView(finishingInput)
    }

    private fun onKey(key: String, touch: Pair<Float, Float>? = null) {
        lastKeyAt = System.currentTimeMillis()
        vibrate()
        val ic = currentInputConnection ?: return
        if (key in listOf("⏎", "한/영", "?!", "가", "🎤", "📋")) {
            pendingAccidentalPunct = false
        }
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
                updateShiftLabels()
            }
            "한/영" -> {
                finishComposing()
                // 사용자가 직접 바꾼 상태는 강제 전환 복원으로
                // 덮어쓰지 않습니다.
                koreanBeforeForcedEnglish = null
                korean = !korean
                shiftOn = false
                symbolMode = false
                setInputView(onCreateInputView())
            }
            "?!" -> {
                finishComposing()
                symbolMode = !symbolMode
                symbolPage2 = false
                setInputView(onCreateInputView())
            }
            "가" -> {
                finishComposing()
                symbolMode = false
                symbolPage2 = false
                setInputView(onCreateInputView())
            }
            "1/2", "2/2" -> {
                symbolPage2 = !symbolPage2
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
            " " -> { pendingAccidentalPunct = false; commitWordWithSpace() }
            else -> {
                if (symbolMode || key.length == 1 && key[0].isDigit() ||
                    // 오른쪽 구두점 버튼에 기억된 기호(; : # ♡ 등)는
                    // 조합 글자가 아니라 바로 입력합니다. 목록은 팝업
                    // 기호(SymbolPopup.punctSymbols)와 한곳에서 맞춥니다.
                    SymbolPopup.isPunctSymbol(key)
                ) {
                    finishComposing()
                    ic.commitText(key, 1)
                    // 스페이스를 누르다 마침표·느낌표 등을 잘못 누른 경우를
                    // 다음 글자가 바로 이어질 때 알아채기 위해 표시합니다.
                    // 기호 패널에서 일부러 찍은 구두점과 영어 입력
                    // (example.com, test01.apk 등)은 건드리지 않습니다.
                    // 한글 모드 아래줄에서 스페이스 옆 키를 잘못 누른
                    // 경우만 자동 수정 후보로 표시합니다.
                    pendingAccidentalPunct = !symbolMode && korean &&
                        key in listOf(",", ".", "!", "?", ";", ":")
                    return
                }
                val input = when {
                    korean && shiftOn -> koShift[key] ?: key
                    !korean && shiftOn -> key.uppercase()
                    else -> key
                }
                if (pendingAccidentalPunct) {
                    pendingAccidentalPunct = false
                    val before = ic.getTextBeforeCursor(2, 0)?.toString() ?: ""
                    if (korean && before.length == 2 &&
                        before.last() in listOf(',', '.', '!', '?', ';', ':') &&
                        before[0].code in 0xAC00..0xD7A3
                    ) {
                        // 문장 끝이 아닌데 찍힌 구두점은 스페이스로 바꿉니다.
                        ic.deleteSurroundingText(1, 0)
                        ic.commitText(" ", 1)
                    }
                }
                prevComposingLength = composing.length
                composingChosen = false
                // 영문 모드에서도 누른 키·터치 좌표를 기록합니다.
                // 영문 터치 경계 교정과 영타 추천에 씁니다.
                pressHistory.add(input)
                pressTouches.add(touch)
                composing = if (korean) {
                    HangulComposer.append(composing, input)
                } else {
                    composing + input
                }
                // 스페이스 길게 누르기만이 아니라, 자음·모음만 입력됐거나
                // 같은 자음을 두 번 눌러 쌍자음이 된 경우에도 즉시 교정합니다.
                if (korean && composing.isNotEmpty()) {
                    val lastChar = composing.last()
                    val standaloneJamo = lastChar.code in 0x3131..0x3163
                    val doublePress = pressHistory.size >= 2 &&
                        pressHistory[pressHistory.lastIndex] ==
                            pressHistory[pressHistory.lastIndex - 1]
                    if (standaloneJamo || doublePress) {
                        val corrected = TypoCorrector.correctWithPresses(
                            composing, pressHistory, autoOnly = true,
                            touches = pressTouches.toList(), korean = korean
                        )
                        if (corrected != composing) {
                            composing = corrected
                            // 글자가 바뀌었으면 누른 키 기록도 지금
                            // 글자 기준으로 맞춥니다. 옛 기록이 남으면
                            // 다음 확정 때 엉뚱한 교정이 다시 걸립니다.
                            resetPressHistory(
                                HangulComposer.pressesFor(composing)
                            )
                        }
                    }
                }
                ic.setComposingText(composing, 1)
                // 추천 줄은 매 키마다 다시 만들지 않고 잠깐 모아서
                // 갱신해 키 반응을 빠르게 합니다.
                mainHandler.removeCallbacks(suggestionRefresh)
                mainHandler.postDelayed(suggestionRefresh, 140)
                if (shiftOn) {
                    shiftOn = false
                    updateShiftLabels()
                }
            }
        }
    }

    private fun onBackspace() {
        pendingAccidentalPunct = false
        val ic = currentInputConnection ?: return
        // 교정 직후 백스페이스는 거부 신호입니다. 원문을 학습
        // 금지 목록에 넣고, 삭제 자체는 평소대로 진행합니다.
        if (composing.isEmpty() || composing == pendingUndoCorrected) {
            val rejected = CorrectionGuard.onBackspace(isSensitiveField())
            if (rejected != null) {
                saveBlockedWords()
                pendingUndoOriginal = null
                pendingUndoCorrected = null
            }
        }
        // 전체 선택 등 선택 영역이 있으면 그 영역을 지웁니다.
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            composing = ""
            composingStart = -1
            composingEnd = -1
            prevComposingLength = 0
            composingChosen = false
            resetPressHistory()
            ic.commitText("", 1)
            return
        }
        if (composing.isEmpty()) {
            ic.deleteSurroundingText(1, 0)
            return
        }
        prevComposingLength = composing.length
        composingChosen = false
        // 백스페이스 한 번은 마지막 키 입력 하나만 되돌립니다.
        // 과 -> 고, 야 -> 아, 밖 -> 박, 있 -> 잇처럼 성분 하나로
        // 줄이고, 누른 키 기록도 남은 글자 기준으로 다시 맞춥니다.
        // 예전에는 과가 ㄱ으로, 야가 ㅇ으로 한 번에 사라졌습니다.
        composing = HangulComposer.dropLastJamo(
            composing, pressHistory.lastOrNull()
        )
        // 단독 자음(ㅇ 등)·단독 모음도 여기서 빈 문자열로 지워지고,
        // 누른 키 기록과 터치 좌표도 남은 조합 글자 기준으로 맞춥니다.
        resetPressHistory(
            if (korean) {
                HangulComposer.pressesFor(composing)
            } else {
                composing.map { it.toString() }
            }
        )
        // 밑줄 조합 영역을 다시 지정한 뒤 지웁니다. 커서가 다른 곳에
        // 있어도 원래 커서 위치가 아니라 조합 중인 글자가 지워집니다.
        if (composingStart >= 0 && composingEnd > composingStart) {
            ic.setComposingRegion(composingStart, composingEnd)
        }
        ic.setComposingText(composing, 1)
        // 영역 끝을 줄어든 길이에 맞게 바로 갱신합니다. 백스페이스 길게
        // 누르기(60ms 반복)처럼 onUpdateSelection이 오기 전에 다음 삭제가
        // 오면, 옛 영역 끝이 뒤 글자까지 포함해 그 글자까지 지워 버립니다.
        if (composingStart >= 0) {
            composingEnd = composingStart + composing.length
            if (composing.isEmpty()) {
                composingStart = -1
                composingEnd = -1
            }
        }
        // 조합이 비었으면 지난 글자의 추천 후보를 비우고,
        // 남아 있으면 줄어든 글자 기준으로 추천 줄을 다시
        // 계산합니다. 예전에는 조합이 완전히 빌 때만 정리해
        // 지운 글자의 후보가 추천 줄에 남았습니다.
        if (composing.isEmpty()) {
            clearSuggestions()
        } else {
            mainHandler.removeCallbacks(suggestionRefresh)
            mainHandler.postDelayed(suggestionRefresh, 140)
        }
    }

    // 단모음·단자음 오타와 쌍자음만 묻지 않고 고치고,
    // 맞춤법 오타는 추천 줄에서 골라야 바꿉니다.
    // ㅔ·ㅣ가 든 단어도 자동 경로를 타야 합니다. 이게 없으면
    // 이지(→이제)처럼 낱자도 쌍자음도 없는 ㅔ/ㅣ 오타는
    // correctWithPresses의 ㅔ↔ㅣ 교환까지 도달하지 못합니다.
    // ㅡ·ㅜ도 마찬가지입니다. 스정(→수정)은 누른 키가 5개라
    // 아래 6개 조건에 걸리지 않아, 이게 없으면 자동 교정까지
    // 도달하지 못합니다. 교환 자체는 사전에 있는 후보일 때만
    // 적용되므로, 제대로 친 단어는 사전에 있으면 그대로 둡니다.
    private fun shouldAutoCorrect(word: String, presses: List<String>): Boolean {
        // 추천 줄에서 직접 고른 후보는 자동 교정으로 되돌리지 않습니다.
        if (composingChosen) return false
        if (word.any { it.code in 0x3131..0x3163 }) return true
        if (presses.any { it == "ㅔ" || it == "ㅣ" || it == "ㅡ" || it == "ㅜ" }) return true
        // 백스페이스를 누르려다 근처 모음이 더 눌려 복합모음이
        // 된 경우도 자동 경로를 타야 합니다. 예: 서벼(서버+ㅓ),
        // 해셔(해서+ㅓ)는 누른 키가 5개라 아래 조건에 걸리지
        // 않습니다. 끝 두 키가 모두 모음일 때만 봅니다.
        if (presses.size >= 2) {
            val vowels = setOf("ㅗ", "ㅐ", "ㅔ", "ㅓ", "ㅏ", "ㅣ", "ㅜ", "ㅡ")
            if (presses.last() in vowels &&
                presses[presses.lastIndex - 1] in vowels
            ) {
                return true
            }
        }
        // 네 글자 이상은 확정 순간의 일반 교정(수장되며누->수정되면)
        // 까지 도달해야 합니다. 건련->관련처럼 두 글자라도 누른 키가
        // 6개 이상이면 같은 일반 교정을 봅니다. 세 글자 이하에서는
        // 빠진 키를 끼워 넣은 후보만 인정하므로 전화 같은 제대로
        // 친 짧은 단어는 바뀌지 않습니다.
        if (word.length >= 4) return true
        if (word.length >= 2 && presses.size >= 6) return true
        for (i in 0 until presses.size - 1) {
            if (presses[i] == presses[i + 1]) return true
        }
        return false
    }

    // 맥락에 따른 다음 단어 추천 (앞 단어 -> 자주 이어지는 말)
    private val nextWords = mapOf(
        "감사" to listOf("합니다", "해요"),
        "죄송" to listOf("합니다", "해요"),
        "안녕" to listOf("하세요", "하십니까"),
        "오늘" to listOf("날씨", "저녁", "밤", "하루"),
        "내일" to listOf("아침", "저녁", "봐요", "만나요"),
        "지금" to listOf("바로", "어디", "뭐해요"),
        "정말" to listOf("감사합니다", "좋아요", "미안해요"),
        "너무" to listOf("좋아요", "많아요", "힘들어요"),
        "같이" to listOf("가요", "먹어요", "해요"),
        "먼저" to listOf("갈게요", "먹어요", "하세요"),
        "나중에" to listOf("봐요", "연락해요", "해요"),
        "확인" to listOf("했어요", "해주세요", "부탁해요"),
        "수정" to listOf("했어요", "해주세요", "부탁해요"),
        "빌드" to listOf("성공", "실패", "해줘"),
        "키보드" to listOf("오타", "수정", "추천"),
        "추천" to listOf("단어", "해줘", "부탁해요"),
        "맞춤법" to listOf("교정", "검사", "추천"),
        "오타" to listOf("수정", "교정", "때문에"),
        "마침표" to listOf("팝업", "키", "선택"),
        "숫자" to listOf("줄", "키", "입력"),
        "안녕하세요" to listOf("감사합니다", "반갑습니다"),
        "감사합니다" to listOf("정말", "많이"),
        "죄송합니다" to listOf("정말", "많이"),
        "괜찮아요" to listOf("감사합니다", "걱정 마세요"),
        "알겠습니다" to listOf("감사합니다", "확인할게요"),
        "확인했어요" to listOf("감사합니다", "수정할게요"),
        "수정했어요" to listOf("확인해주세요", "빌드해줘"),
        "빌드" to listOf("성공", "실패", "해줘"),
        "성공" to listOf("했어요", "했습니다"),
        "실패" to listOf("했어요", "원인", "로그"),
        "로그" to listOf("확인", "보여줘", "읽어줘"),
        "파일" to listOf("확인", "보내줘", "수정"),
        "사진" to listOf("보여줘", "확인", "처럼"),
        "처럼" to listOf("해줘", "만들어줘", "보이게"),
        "자동" to listOf("수정", "교정", "으로"),
        "추천" to listOf("단어", "해줘", "부탁해요"),
        "다음" to listOf("단어", "추천", "으로"),
        "스페이스" to listOf("누르면", "키", "옆"),
        "눌리는" to listOf("거", "경우", "문제"),
        "경우" to listOf("자동", "수정", "에는"),
        "문제" to listOf("수정", "해결", "확인"),
        "해결" to listOf("해줘", "했어요", "방법"),
        "방법" to listOf("알려줘", "으로", "은"),
        "알려줘" to listOf("자세히", "빨리"),
        "보여줘" to listOf("자세히", "다시"),
        "해줘" to listOf("빨리", "자세히", "다시"),
        "해주세요" to listOf("감사합니다", "부탁해요"),
        "부탁해요" to listOf("감사합니다"),
        "걱정" to listOf("마세요", "돼요", "없어요"),
        "생각" to listOf("해요", "나서", "보다"),
        "시간" to listOf("있어요", "없어요", "돼요"),
        "사람" to listOf("들이", "마다", "은"),
        "여기" to listOf("있어요", "에서", "까지"),
        "저기" to listOf("있어요", "에서", "까지"),
        "어디" to listOf("있어요", "예요", "까지"),
        "무엇" to listOf("인가요", "을", "이"),
        "왜" to listOf("그런지", "안", "그래요"),
        "다시" to listOf("해줘", "확인", "시작"),
        "먼저" to listOf("갈게요", "먹어요", "하세요"),
        "함께" to listOf("가요", "해요", "먹어요"),
        "설정" to listOf("확인", "변경", "에서"),
        "화면" to listOf("확인", "크기", "위치"),
        "위치" to listOf("확인", "조정", "이동"),
        "크기" to listOf("조정", "확인", "변경"),
        "배치" to listOf("변경", "확인", "조정"),
        "오른쪽" to listOf("끝", "위", "아래"),
        "왼쪽" to listOf("끝", "위", "아래"),
        "위쪽" to listOf("으로", "에", "확인"),
        "아래쪽" to listOf("으로", "에", "확인")
    )

    /** 추천 줄을 비우고, 계산 중인 낡은 결과도 버리게 합니다. */
    private fun clearSuggestions() {
        suggestionGeneration.incrementAndGet()
        mainHandler.removeCallbacks(suggestionRefresh)
        suggestionStrip?.removeAllViews()
    }

    /**
     * 추천 줄 갱신입니다. 후보 계산(교정·완성·다음 단어)은
     * 백그라운드에서 하고, 결과만 메인 스레드에서 그립니다.
     * 예전에는 계산과 버튼 만들기가 메인 스레드에서 돌아서,
     * 추천 줄이 갱신되는 순간 다음 키 터치가 늦어졌습니다.
     * 계산하는 사이 더 쳤으면 낡은 결과는 버립니다.
     */
    private fun refreshSuggestions() {
        val strip = suggestionStrip ?: return
        val generation = suggestionGeneration.incrementAndGet()
        val composingSnapshot = composing
        val pressesSnapshot = pressHistory.toList()
        val touchesSnapshot = pressTouches.toList()
        val beforeSnapshot = if (composingSnapshot.isEmpty()) {
            currentInputConnection
                ?.getTextBeforeCursor(50, 0)?.toString()
        } else {
            null
        }
        try {
            suggestionExecutor.execute {
            val candidates: List<String>
            val nextWordMode: Boolean
            if (composingSnapshot.isEmpty()) {
                nextWordMode = true
                val before = beforeSnapshot
                candidates = if (before == null) {
                    emptyList()
                } else {
                    val lastWord = before.trim()
                        .trimEnd('.', ',', '!', '?', ';', ':')
                        .split(" ").lastOrNull()
                        ?.trimEnd('.', ',', '!', '?')
                    val next = lastWord?.let { word ->
                        nextWords[word] ?: nextWords.entries
                            .firstOrNull { word.endsWith(it.key) }?.value
                    }
                    val undo = pendingUndoOriginal?.takeIf {
                        System.currentTimeMillis() - pendingUndoAtMs <=
                            CorrectionGuard.REJECT_WINDOW_MS
                    }?.let { listOf("↺ $it") } ?: emptyList()
                    (undo + (next ?: emptyList())).distinct().take(5)
                }
            } else {
                nextWordMode = false
                val corrected = TypoCorrector.correctWithPresses(
                    composingSnapshot, pressesSnapshot,
                    touches = touchesSnapshot, korean = korean
                )
                candidates = (listOf(composingSnapshot, corrected) +
                    TypoCorrector.completions(composingSnapshot))
                    .distinct().take(5)
            }
            mainHandler.post {
                // 그 사이 더 쳤거나 화면이 바뀌었으면 버립니다.
                if (generation != suggestionGeneration.get()) return@post
                if (suggestionStrip !== strip) return@post
                if (composing != composingSnapshot) return@post
                strip.removeAllViews()
                candidates.forEach { candidate ->
                    strip.addView(Button(this).apply {
                        text = candidate
                        isAllCaps = false
                        isSoundEffectsEnabled = false
                        stateListAnimator = null
                        textSize = 15f
                        setPadding(dp(10), 0, dp(10), 0)
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        styleKey(this, candidate)
                        setOnClickListener {
                            vibrate()
                            if (candidate.startsWith("↺ ")) {
                                // 원문 되돌리기 + 학습 금지입니다.
                                val original = candidate.drop(2)
                                val correctedWord = pendingUndoCorrected
                                CorrectionGuard.reject(
                                    original, isSensitiveField()
                                )
                                saveBlockedWords()
                                pendingUndoOriginal = null
                                pendingUndoCorrected = null
                                val conn = currentInputConnection
                                if (conn != null && correctedWord != null) {
                                    val withSpace = "$correctedWord "
                                    val before = conn.getTextBeforeCursor(
                                        withSpace.length, 0
                                    )?.toString()
                                    if (before == withSpace) {
                                        conn.deleteSurroundingText(
                                            withSpace.length, 0
                                        )
                                        conn.commitText("$original ", 1)
                                    } else {
                                        val beforeWord = conn
                                            .getTextBeforeCursor(
                                                correctedWord.length, 0
                                            )?.toString()
                                        if (beforeWord == correctedWord) {
                                            conn.deleteSurroundingText(
                                                correctedWord.length, 0
                                            )
                                            conn.commitText(original, 1)
                                        }
                                    }
                                }
                                refreshSuggestions()
                            } else if (nextWordMode) {
                                currentInputConnection
                                    ?.commitText(candidate + " ", 1)
                                mainHandler.post {
                                    refreshSuggestions()
                                }
                            } else {
                                prevComposingLength = composing.length
                                composing = candidate
                                // 직접 고른 후보는 확정 때 자동 교정으로
                                // 되돌리지 않고, 누른 키 기록도 후보
                                // 기준으로 맞춥니다.
                                composingChosen = true
                                resetPressHistory(
                                    if (korean) {
                                        HangulComposer.pressesFor(composing)
                                    } else {
                                        composing.map { it.toString() }
                                    }
                                )
                                currentInputConnection
                                    ?.setComposingText(composing, 1)
                                refreshSuggestions()
                            }
                        }
                    })
                }
            }
            }
        } catch (_: RejectedExecutionException) {
            // 서비스가 종료된 뒤 늦게 온 갱신 요청은 버립니다.
        }
    }

    private fun finishComposing() {
        val ic = currentInputConnection ?: return
        if (composing.isNotEmpty()) {
            val original = composing
            val corrected = finalCorrection(
                composing, pressHistory, pressTouches.toList()
            )
            recordFinalCorrection(original, corrected)
            ic.commitText(corrected, 1)
            composing = ""
        }
        composingStart = -1
        composingEnd = -1
        prevComposingLength = 0
        composingChosen = false
        resetPressHistory()
        clearSuggestions()
    }

    // 비밀번호·숫자·이메일 등 민감한 입력창에서는 AI 교정으로
    // 내용을 밖으로 보내지 않습니다.
    private fun isSensitiveField(): Boolean {
        val type = currentInputEditorInfo?.inputType ?: return false
        // 제안 금지 플래그가 붙은 입력창은 학습·전송 대상이 아닙니다.
        if (type and android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0) {
            return true
        }
        val variation = type and android.text.InputType.TYPE_MASK_VARIATION
        val cls = type and android.text.InputType.TYPE_MASK_CLASS
        if (cls == android.text.InputType.TYPE_CLASS_NUMBER ||
            cls == android.text.InputType.TYPE_CLASS_PHONE ||
            cls == android.text.InputType.TYPE_CLASS_DATETIME
        ) return true
        return variation == android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_URI ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_PERSON_NAME ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS ||
            (cls == android.text.InputType.TYPE_CLASS_NUMBER &&
                variation == android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    private fun commitWordWithSpace() {
        val ic = currentInputConnection ?: return
        val word = composing
        composing = ""
        composingStart = -1
        composingEnd = -1
        val presses = pressHistory.toList()
        val touches = pressTouches.toList()
        resetPressHistory()
        if (word.isEmpty()) {
            composingChosen = false
            prevComposingLength = 0
            ic.commitText(" ", 1)
            mainHandler.post { refreshSuggestions() }
            return
        }
        val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
        // 저장소에서 읽을 때도 한 번 검증합니다. https가 아닌 주소나
        // 제어문자가 섞인 값이면 빈 문자열이 되어 AI 요청을 건너뜁니다.
        val endpoint = InputGuard.sanitizeEndpoint(
            prefs.getString("endpoint", "")
        )
        val apiKey = InputGuard.sanitizeApiKey(
            prefs.getString("api_key", "")
        )
        val model = InputGuard.sanitizeModel(
            prefs.getString("model", "")
        )
        // 추천 줄에서 직접 고른 후보는 AI로도 다시 바꾸지 않습니다.
        if (!composingChosen && aiEnabled() && !isSensitiveField() &&
            word.none { it.isDigit() } &&
            endpoint.isNotBlank() && apiKey.isNotBlank() && model.isNotBlank() &&
            aiInFlight.compareAndSet(false, true)
        ) {
            // 기기 내 자동 교정(ㅔ/ㅣ 교환 등)을 먼저 적용합니다.
            // AI가 같은 단어를 돌려주면 폴백이 실행되지 않아
            // 로컬 교정이 통째로 빠지기 때문입니다.
            val local = finalCorrection(word, presses, touches)
            recordFinalCorrection(word, local)
            composingChosen = false
            prevComposingLength = 0
            ic.commitText("$local ", 1)
            mainHandler.post { refreshSuggestions() }
            aiExecutor.execute {
                try {
                val corrected = AiCorrector.correct(local, endpoint, apiKey, model)
                    ?.takeIf {
                        // AI가 다른 낱말로 바꿔 쓰거나 구두점을
                        // 덧붙인 결과는 적용하지 않습니다.
                        TypoCorrector.isSafeAiCorrection(local, it)
                    } ?: local
                if (corrected != local) {
                    mainHandler.post {
                        val conn = currentInputConnection ?: return@post
                        // AI 응답이 늦게 오면 그 사이 다음 단어를
                        // 치고 있을 수 있습니다. 커서 앞이 아직
                        // 원래 단어+스페이스일 때만 교체하고,
                        // 아니면 새로 친 글자를 지우지 않게 건너뜁니다.
                        val beforeCursor = conn
                            .getTextBeforeCursor(local.length + 1, 0)
                            ?.toString()
                        if (beforeCursor == "$local ") {
                            conn.deleteSurroundingText(local.length + 1, 0)
                            conn.commitText("$corrected ", 1)
                            recordFinalCorrection(word, corrected)
                            refreshSuggestions()
                        }
                    }
                }
                } finally {
                    aiInFlight.set(false)
                }
            }
        } else {
            val chosen = composingChosen
            val committed = finalCorrection(word, presses, touches)
            recordFinalCorrection(word, committed)
            composingChosen = false
            prevComposingLength = 0
            ic.commitText(committed + " ", 1)
            mainHandler.post { refreshSuggestions() }
            // OOV 근사 검색은 확정 순간 메인 스레드를 막지 않고
            // 백그라운드에서 돌립니다. 1·2위 마진이 충분하고
            // 비용이 낮을 때만, 커서 앞이 아직 원문+공백일 때
            // 교체합니다. 민감 입력창·숫자·직접 고른 후보는 제외.
            if (!chosen && committed == word && korean &&
                !isSensitiveField() && word.none { it.isDigit() }
            ) {
                try {
                    aiExecutor.execute {
                        val oov = TypoCorrector.oovAutoCorrection(
                            word, presses, touches
                        )
                        if (oov != null && oov != word) {
                            mainHandler.post {
                                val conn = currentInputConnection
                                    ?: return@post
                                val beforeCursor = conn
                                    .getTextBeforeCursor(
                                        word.length + 1, 0
                                    )?.toString()
                                if (beforeCursor == "$word ") {
                                    conn.deleteSurroundingText(
                                        word.length + 1, 0
                                    )
                                    conn.commitText("$oov ", 1)
                                    recordFinalCorrection(word, oov)
                                    refreshSuggestions()
                                }
                            }
                        }
                    }
                } catch (_: RejectedExecutionException) {
                    // 서비스 종료 뒤 늦은 요청은 버립니다.
                }
            }
        }
    }

    /** 마침표 길게 누르기: 입력한 전체 텍스트 맞춤법 교정 */
    private fun correctWholeText() {
        val ic = currentInputConnection ?: return
        finishComposing()
        val before = ic.getTextBeforeCursor(2000, 0)?.toString() ?: return
        if (before.isBlank()) return
        val prefs = getSharedPreferences("ai_prefs", MODE_PRIVATE)
        val endpoint = InputGuard.sanitizeEndpoint(
            prefs.getString("endpoint", "")
        )
        val apiKey = InputGuard.sanitizeApiKey(
            prefs.getString("api_key", "")
        )
        val model = InputGuard.sanitizeModel(
            prefs.getString("model", "")
        )
        // 숫자가 섞인 전체 텍스트도 AI로 보내지 않습니다.
        if (aiEnabled() && !isSensitiveField() && before.none { it.isDigit() } &&
            endpoint.isNotBlank() && apiKey.isNotBlank() && model.isNotBlank() &&
            aiInFlight.compareAndSet(false, true)
        ) {
            aiExecutor.execute {
                try {
                val corrected = AiCorrector.correct(before, endpoint, apiKey, model)
                    ?.takeIf {
                        // AI가 내용을 다시 써 버린 결과는 적용하지 않습니다.
                        TypoCorrector.isSafeWholeTextCorrection(before, it)
                    }
                if (!corrected.isNullOrBlank() && corrected != before) {
                    mainHandler.post {
                        val conn = currentInputConnection ?: return@post
                        // 전체 교정도 응답을 기다리는 사이 더 쳤으면
                        // 커서 앞이 원래 텍스트와 다릅니다. 그때는
                        // 새로 친 글자까지 지우지 않게 건너뜁니다.
                        val beforeCursor = conn
                            .getTextBeforeCursor(before.length, 0)
                            ?.toString()
                        if (beforeCursor == before) {
                            conn.deleteSurroundingText(before.length, 0)
                            conn.commitText(corrected, 1)
                        }
                    }
                }
                } finally {
                    aiInFlight.set(false)
                }
            }
        } else if (!isSensitiveField()) {
            // 줄바꿈·탭·붙은 구두점을 지키면서 단어만 교정합니다.
            val corrected = TypoCorrector.correctWholeTextLocal(before)
            if (corrected != before) {
                ic.deleteSurroundingText(before.length, 0)
                ic.commitText(corrected, 1)
            }
        }
    }

    /**
     * 팝업 카드(블러 위에 뜨는 둥근 어두운 판). 기존 구두점 팝업과
     * v2.26 빠른 기호 팝업이 같은 모양을 씁니다.
     */
    private fun symbolPopupCard(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0xCC2B3245.toInt(), 0xCC171B26.toInt())
        ).apply { cornerRadius = dp(18).toFloat() }
        setPadding(dp(10), dp(10), dp(10), dp(10))
    }

    private fun popupTitle(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 12f
        gravity = Gravity.CENTER
        setTextColor(0xCCFFFFFF.toInt())
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(28)
        )
    }

    /**
     * 팝업 안의 기호 칸들. 마지막 줄이 덜 차면 빈 칸으로 채워
     * 모든 기호 칸의 너비가 같도록 맞춥니다.
     * 고른 기호는 조합 중인 글자를 먼저 확정한 뒤 입력하고 팝업을 닫습니다.
     * (예전에는 구두점 팝업이 조합 글자를 확정하지 않고 commitText를 해서
     *  조합 중인 한 글자를 고른 기호가 덮어썼습니다.)
     */
    private fun symbolGrid(
        rows: List<List<String>>,
        columns: Int,
        heightDp: Int,
        textSp: Float,
        rememberAsPunct: Boolean
    ): List<View> {
        val views = mutableListOf<View>()
        rows.forEach { chunk ->
            val chunkRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)
                )
            }
            chunk.forEach { mark ->
                chunkRow.addView(Button(this).apply {
                    text = mark
                    isAllCaps = false
                    textSize = textSp
                    setPadding(0, 0, 0, 0)
                    layoutParams = LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f
                    )
                    styleKey(this, mark)
                    setOnClickListener {
                        vibrate()
                        if (rememberAsPunct) setLastPunct(mark)
                        pendingAccidentalPunct = false
                        finishComposing()
                        currentInputConnection?.commitText(mark, 1)
                        punctuationMode = false
                        quickSymbolMode = false
                        setInputView(onCreateInputView())
                    }
                })
            }
            repeat(columns - chunk.size) {
                chunkRow.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f
                    )
                })
            }
            views.add(chunkRow)
        }
        return views
    }

    private fun popupCloseButton(): Button = Button(this).apply {
        text = "← 키보드"
        isAllCaps = false
        textSize = 14f
        setPadding(0, 0, 0, 0)
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(40)
        ).apply { topMargin = dp(4) }
        styleKey(this, "한/영")
        setOnClickListener {
            punctuationMode = false
            quickSymbolMode = false
            setInputView(onCreateInputView())
        }
    }

    /** 오른쪽 아래 구두점 버튼을 길게 눌렀을 때 뜨는 기존 팝업. */
    private fun punctuationView(): View {
        val root = symbolPopupCard()
        root.addView(popupTitle("문장부호"))
        for (row in symbolGrid(
            SymbolPopup.punctRows(),
            SymbolPopup.PUNCT_COLUMNS,
            heightDp = 44,
            textSp = 16f,
            rememberAsPunct = true
        )) {
            root.addView(row)
        }
        root.addView(popupCloseButton())
        return root
    }

    /**
     * v2.26: 왼쪽 아래 기호 버튼을 길게 눌렀을 때 뜨는 빠른 기호 팝업.
     * ? ! . , 를 맨 앞에 두고 ~ - / @ ' " ( ) : ; 를 바로 입력합니다.
     * 오른쪽 구두점 버튼이 기억하는 마지막 기호는 건드리지 않습니다.
     */
    private fun quickSymbolView(): View {
        val root = symbolPopupCard()
        root.addView(popupTitle("빠른 기호"))
        for (row in symbolGrid(
            SymbolPopup.quickRows(),
            SymbolPopup.QUICK_COLUMNS,
            heightDp = 48,
            textSp = 17f,
            rememberAsPunct = false
        )) {
            root.addView(row)
        }
        root.addView(popupCloseButton())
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

    private fun listenOnce(showReadyToast: Boolean = true) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            // 켜진 상태로 남으면 다음 마이크 탭이 시작이 아니라
            // 종료로 먹혀 두 번 눌러야 합니다.
            voiceContinuous = false
            Toast.makeText(this, "음성 인식을 쓸 수 없습니다", Toast.LENGTH_SHORT).show()
            return
        }
        speechRecognizer?.destroy()
        val recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                // 연속 인식 재시작마다 토스트가 뜨지 않게 처음만 알립니다.
                if (showReadyToast) {
                    Toast.makeText(
                        this@SimpleImeService,
                        "말씀하세요 · 🎤나 엔터로 종료",
                        Toast.LENGTH_SHORT
                    ).show()
                }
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
                    // 곧바로 다시 만들면 인식기가 쉴 틈 없이
                    // 반복돼 배터리와 토스트를 낭비합니다.
                    mainHandler.postDelayed({
                        if (voiceContinuous) listenOnce(showReadyToast = false)
                    }, 350)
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
                if (voiceContinuous) {
                    mainHandler.postDelayed({
                        if (voiceContinuous) listenOnce(showReadyToast = false)
                    }, 250)
                }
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

    private fun clipboardHistory(): MutableList<String> =
        InputGuard.sanitizeClipEntries(
            getSharedPreferences("clip_prefs", MODE_PRIVATE)
                .getString("history", "[]"),
            maxEntries = InputGuard.MAX_CLIP_ENTRIES
        ).toMutableList()

    private fun pinnedClips(): MutableList<String> =
        InputGuard.sanitizeClipEntries(
            getSharedPreferences("clip_prefs", MODE_PRIVATE)
                .getString("pinned", "[]"),
            maxEntries = InputGuard.MAX_PINNED_ENTRIES
        ).toMutableList()

    private fun savePinnedClips(list: List<String>) {
        getSharedPreferences("clip_prefs", MODE_PRIVATE)
            .edit().putString(
                "pinned",
                InputGuard.encodeClipEntries(
                    list,
                    maxEntries = InputGuard.MAX_PINNED_ENTRIES
                )
            ).apply()
    }

    private fun saveClipboardHistory(list: List<String>) {
        getSharedPreferences("clip_prefs", MODE_PRIVATE)
            .edit().putString(
                "history",
                InputGuard.encodeClipEntries(
                    list,
                    maxEntries = InputGuard.MAX_CLIP_ENTRIES
                )
            ).apply()
    }

    /** 현재 클립보드 내용을 기록 맨 앞에 추가 */
    private fun rememberClipboard() {
        try {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = clipboard.primaryClip ?: return
            if (clip.itemCount == 0) return
            // 비밀번호 관리자 등이 민감하다고 표시한 클립은
            // 기록에 남기지 않습니다.
            if (Build.VERSION.SDK_INT >= 33 &&
                clip.description.extras?.getBoolean(
                    android.content.ClipDescription.EXTRA_IS_SENSITIVE
                ) == true
            ) {
                return
            }
            // 제어문자·보이지 않는 방향 문자만 지우고 글자 수는 자르지
            // 않습니다. v2.19~v2.22는 여기서 2,000자로 잘라 기록에 넣고
            // 그 잘린 글로 붙여넣어 "복사가 다 안 되는" 버그가 있었습니다.
            // 상한(MAX_CLIP_TEXT)을 넘는 클립은 자르지 않고 기록에만 넣지 않습니다.
            val text = InputGuard.sanitizeClipText(
                clip.getItemAt(0).coerceToText(this)?.toString()
            ) ?: return
            // 기록 지우기 직후에는 같은 내용이 바로 되살아나지
            // 않게 합니다. 새로 복사하면 리스너가 이 표시를 풉니다.
            if (text == suppressedClipText) return
            val history = clipboardHistory()
            // 이미 맨 위에 있는 내용이면 다시 쓰지 않습니다.
            // (패널을 열 때마다 불러오는 rememberClipboard가 저장소를
            // 불필요하게 다시 쓰지 않게 합니다.)
            if (history.firstOrNull() == text) return
            history.removeAll { it == text }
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
                // 지금 클립보드에 있는 내용이 화면을 다시 만들 때
                // 기록으로 되살아나지 않게 표시해 둡니다. rememberClipboard와
                // 같은 정리(제어문자 제거)를 거친 값으로 비교해야 원문에
                // 줄바꿈·공백이 섞여 있어도 확실히 막힙니다.
                suppressedClipText = InputGuard.sanitizeClipText(
                    try {
                        val clipboard = getSystemService(
                            Context.CLIPBOARD_SERVICE
                        ) as ClipboardManager
                        clipboard.primaryClip?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)?.coerceToText(this@SimpleImeService)
                            ?.toString()
                    } catch (_: Exception) {
                        null
                    }
                )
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
                    // 버튼에는 미리보기(앞 80글자 + 길면 전체 글자 수)만 보이고,
                    // 누르면 item 원문 전체를 붙여넣습니다.
                    text = ClipboardText.label(item, item in pinned)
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
                        commitClipText(item)
                        // 붙여넣으면 키보드로 돌아옵니다.
                        clipboardMode = false
                        setInputView(onCreateInputView())
                        val clipboard = getSystemService(
                            Context.CLIPBOARD_SERVICE
                        ) as ClipboardManager
                        clipboard.setPrimaryClip(
                            android.content.ClipData.newPlainText("clip", item)
                        )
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

    /**
     * 클립보드 항목 원문 전체를 입력창에 붙여넣습니다. 아주 긴 글은
     * Binder 트랜잭션 한도에 걸리지 않게 조각내어 보내고(ClipboardText),
     * 이모지처럼 두 글자(서로게이트 쌍)로 된 문자는 경계에서 쪼개지 않습니다.
     */
    private fun commitClipText(text: String) {
        val ic = currentInputConnection ?: return
        for (chunk in ClipboardText.chunksForCommit(text)) {
            ic.commitText(chunk, 1)
        }
    }
}
