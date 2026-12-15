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
import org.json.JSONArray
import kotlin.concurrent.thread

class SimpleImeService : InputMethodService() {

    private var korean = true
    private var shiftOn = false
    private var symbolMode = false
    private var clipboardMode = false
    private var punctuationMode = false
    private var symbolPage2 = false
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
        getSharedPreferences("kb_prefs", MODE_PRIVATE)
            .getString("last_punct", ".") ?: "."

    private fun setLastPunct(mark: String) {
        getSharedPreferences("kb_prefs", MODE_PRIVATE)
            .edit().putString("last_punct", mark).apply()
    }

    override fun onCreateInputView(): View {
        rememberClipboard()
        val content = when {
        clipboardMode -> clipboardView()
        punctuationMode -> punctuationView()
        else -> keyboardView()
        }
        ---END===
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
        ---END===
        =FILE: app/src/main/java/com/example/test01/TypoCorrector.kt=
        package com.example.test01

        object TypoCorrector {

        private val enDict: Set = setOf(
        "the","be","to","of","and","a","in","that","have","i",
        "it","for","not","on","with","he","as","you","do","at",
        "this","but","his","by","from","they","we","say","her","she",
        "or","an","will","my","one","all","would","there","their","what",
        "so","up","out","if","about","who","get","which","go","me",
        "hello","thanks","thank","please","sorry","yes","no","okay",
        "good","great","nice","bad","work","home","test","code","build",
        "keyboard","typo","correct","input","android","kotlin","project",
        "message","email","meeting","today","tomorrow","people","time",
        "when","where","why","how","because","really","very","much"
        )

        private val doublePressMap: Map<String, String> = mapOf(
        "ㅂ" to "ㅃ", "ㅈ" to "ㅉ", "ㄷ" to "ㄸ", "ㄱ" to "ㄲ", "ㅅ" to "ㅆ",
        "ㅃ" to "ㅂ", "ㅉ" to "ㅈ", "ㄸ" to "ㄷ", "ㄲ" to "ㄱ", "ㅆ" to "ㅅ"
        )

        private val koReplacements: List<Pair<String, String>> = listOf(
        "됬" to "됐", "됍" to "됨", "됬다" to "됐다", "됬어" to "됐어",
        "몇일" to "며칠", "오랫만" to "오랜만", "금새" to "금세",
        "어떻해" to "어떻게", "역활" to "역할", "할께" to "할게",
        "갈께" to "갈게", "올께" to "올게", "줄께" to "줄게", "볼께" to "볼게",
        "해븓고" to "해보고", "븓고" to "보고", "븓요" to "봐요",
        "않되" to "안 돼", "안되" to "안 돼", "않돼" to "안 돼",
        "되요" to "돼요", "됬요" to "됐어요",
        "왠지" to "왠지", "웬지" to "왠지", "왠만" to "웬만",
        "깨끗히" to "깨끗이", "솔직히" to "솔직히", "솔직이" to "솔직히",
        "일일히" to "일일이", "틈틈히" to "틈틈이", "곰곰히" to "곰곰이",
        "어의없" to "어이없", "희안" to "희한",
        "설겆이" to "설거지", "뒷치닥거리" to "뒤치다꺼리",
        "바램" to "바람", "설레임" to "설렘", "두루뭉실" to "두루뭉술",
        "삼가해" to "삼가", "일찌기" to "일찍이",
        "가까히" to "가까이", "멀리서" to "멀리서", "빨리빨리" to "빨리빨리",
        "구지" to "굳이", "굳히" to "굳이", "같이" to "같이",
        "맞추다" to "맞추다", "마추다" to "맞추다",
        "틀리다" to "틀리다", "다르다" to "다르다",
        "않고" to "않고", "안고" to "안고",
        "했읍니다" to "했습니다", "합니다" to "합니다",
        "이예요" to "이에요", "이애요" to "이에요",
        "뭐예요" to "뭐예요", "머예요" to "뭐예요",
        "그랫" to "그랬", "이랫" to "이랬", "저랫" to "저랬",
        "갔읍니다" to "갔습니다", "왔읍니다" to "왔습니다",
        "읍니다" to "습니다",
        "할수" to "할 수", "될수" to "될 수", "볼수" to "볼 수",
        "것같" to "것 같", "거같" to "거 같",
        "수있" to "수 있", "수없" to "수 없",
        "데로" to "대로", "대루" to "대로",
        "으로써" to "으로써", "로서" to "로서",
        "든지" to "든지", "던지" to "던지",
        "왠일" to "웬일", "웬일" to "웬일",
        "뵈요" to "봬요", "뵈어" to "봬어",
        "치루" to "치르", "치루다" to "치르다",
        "들리다" to "들리다", "들리" to "들리",
        "낳다" to "낳다", "낫다" to "낫다",
        "부치다" to "부치다", "붙이다" to "붙이다",
        "가르키" to "가리키", "가르치" to "가르치",
        "맞히다" to "맞히다", "맞추다" to "맞추다",
        "잃어버리" to "잃어버리", "일어버리" to "잃어버리",
        "어떡해" to "어떡해", "어떻해" to "어떻게",
        "그렇게" to "그렇게", "그러케" to "그렇게",
        "이렇게" to "이렇게", "이러케" to "이렇게",
        "저렇게" to "저렇게", "저러케" to "저렇게",
        "많이" to "많이", "만이" to "많이",
        "조금" to "조금", "조굼" to "조금",
        "지금" to "지금", "지굼" to "지금",
        "오늘" to "오늘", "오눌" to "오늘",
        "내일" to "내일", "네일" to "내일",
        "어제" to "어제", "어재" to "어제",
        "정말" to "정말", "정맬" to "정말",
        "진짜" to "진짜", "진자" to "진짜",
        "아니" to "아니", "아늬" to "아니",
        "그래" to "그래", "그레" to "그래",
        "그래서" to "그래서", "그레서" to "그래서",
        "하지만" to "하지만", "하지먄" to "하지만",
        "그리고" to "그리고", "그리구" to "그리고",
        "그런데" to "그런데", "그런대" to "그런데",
        "때문에" to "때문에", "때무네" to "때문에",
        "위해" to "위해", "위헤" to "위해",
        "대해" to "대해", "대헤" to "대해",
        "통해" to "통해", "통헤" to "통해",
        "처름" to "처럼",
        "부터" to "부터", "부텨" to "부터",
        "까지" to "까지", "까디" to "까지",
        "에게" to "에게", "에개" to "에게",
        "한테" to "한테", "한태" to "한테",
        "에서" to "에서", "에셔" to "에서",
        "하면" to "하면", "하먄" to "하면",
        "되면" to "되면", "되먄" to "되면",
        "보면" to "보면", "보먄" to "보면",
        "가면" to "가면", "가먄" to "가면",
        "오면" to "오면", "오먄" to "오면",
        "하고" to "하고", "하구" to "하고",
        "되고" to "되고", "되구" to "되고",
        "보고" to "보고", "보구" to "보고",
        "가고" to "가고", "가구" to "가고",
        "오고" to "오고", "오구" to "오고",
        "해서" to "해서", "헤서" to "해서",
        "돼서" to "돼서", "되서" to "돼서",
        "봐서" to "봐서", "바서" to "봐서",
        "가서" to "가서", "가셔" to "가서",
        "와서" to "와서", "와셔" to "와서",
        "해요" to "해요", "헤요" to "해요",
        "돼요" to "돼요", "되요" to "돼요",
        "봐요" to "봐요", "바요" to "봐요",
        "가요" to "가요", "가여" to "가요",
        "와요" to "와요", "와여" to "와요",
        "있어" to "있어", "잇어" to "있어",
        "없어" to "없어", "업어" to "없어",
        "했어" to "했어", "햇어" to "했어",
        "됐어" to "됐어", "됬어" to "됐어",
        "봤어" to "봤어", "밨어" to "봤어",
        "갔어" to "갔어", "갓어" to "갔어",
        "왔어" to "왔어", "왓어" to "왔어",
        "먹어" to "먹어", "머거" to "먹어",
        "읽어" to "읽어", "일거" to "읽어",
        "앉아" to "앉아", "안자" to "앉아",
        "놓아" to "놓아", "노아" to "놓아",
        "좋아" to "좋아", "조아" to "좋아",
        "많아" to "많아", "마나" to "많아",
        "싫어" to "싫어", "시러" to "싫어",
        "괜찮" to "괜찮", "괜찬" to "괜찮",
        "괜찮아" to "괜찮아", "괜찬아" to "괜찮아",
        "미안" to "미안", "미얀" to "미안",
        "고마워" to "고마워", "고마어" to "고마워",
        "감사" to "감사", "감샤" to "감사",
        "어쨌든" to "어쨌든", "어쨋든" to "어쨌든"
        )

        fun correctImmediate(text: String, presses: List = emptyList()): String {
        if (text.isEmpty()) return text
        if (presses.size >= 2) {
        val last = presses.last()
        val prev = presses[presses.size - 2]
        if (last == prev && last in doublePressMap) {
        val tense = doublePressMap[last] ?: last
        if (text.length == 1) return tense
        }
        }
        return correctWithPresses(text, presses)
        }

        fun correct(text: String): String {
        if (text.isBlank()) return text

        var result = text
        for ((wrong, right) in koReplacements) {
        if (result.contains(wrong)) result = result.replace(wrong, right)
        }
        if (result != text) return result

        if (text.length < 3) return text
        if (!text.all { it.isLetter() }) return text

        val lower = text.lowercase()
        if (lower in enDict) return text

        var best = lower
        var bestDist = Int.MAX_VALUE
        for (w in enDict) {
        val d = levenshtein(lower, w)
        if (d < bestDist) { bestDist = d; best = w }
        }
        if (bestDist == 1) {
        return when {
        text.all { it.isUpperCase() } -> best.uppercase()
        text[0].isUpperCase() -> best.replaceFirstChar { it.uppercase() }
        else -> best
        }
        }
        return text
        }

        private fun levenshtein(a: String, b: String): Int {

        val dp = Array(a.length + 1) { IntArray(b.length + 1) }

        for (i in 0..a.length) dp[i][0] = i

        for (j in 0..b.length) dp[0][j] = j

        for (i in 1..a.length) {

        for (j in 1..b.length) {

        val cost = if (a[i - 1] == b[j - 1]) 0 else 1

        dp[i][j] = minOf(

        dp[i - 
        1][j] + 1,

        dp[i][j - 1] + 1,

        dp[i - 1
        ][j - 1] + cost

        )

        }

        }

        return dp[a.length][b.length]

        }   

        private val keyPositions: Map<String, Pair<Int, Double>> = mapOf(
        "ㅂ" to (0 to 0.0), "ㅃ" to (0 to 0.0),
        "ㅈ" to (0 to 1.0), "ㅉ" to (0 to 1.0),
        "ㄷ" to (0 to 2.0), "ㄸ" to (0 to 2.0),
        "ㄱ" to (0 to 3.0), "ㄲ" to (0 to 3.0),
        "ㅅ" to (0 to 4.0), "ㅆ" to (0 to 4.0),
        "ㅗ" to (0 to 5.0), "ㅐ" to (0 to 6.0), "ㅔ" to (0 to 7.0),
        "ㅁ" to (1 to 0.0), "ㄴ" to (1 to 1.0), "ㅇ" to (1 to 2.0), "ㄹ" to (1 to 3.0),
        "ㅎ" to (1 to 4.0), "ㅓ" to (1 to 5.0), "ㅏ" to (1 to 6.0), "ㅣ" to (1 to 7.0),
        "ㅋ" to (2 to 0.5), "ㅌ" to (2 to 1.5), "ㅊ" to (2 to 2.5), "ㅍ" to (2 to 3.5),
        "ㅜ" to (2 to 4.5), "ㅡ" to (2 to 5.5)
        )

        private val koDict: Set by lazy {
        val words = mutableSetOf()
        for ((_, right) in koReplacements) words.addAll(right.split(" "))
        words.addAll(listOf(
        "안녕하세요", "감사합니다", "죄송합니다", "괜찮아요", "알겠습니다",
        "모르겠어요", "생각", "사람", "시간", "오늘", "내일", "어제", "지금",
        "여기", "저기", "어디", "무엇", "어떻게", "왜", "정말", "진짜",
        "많이", "조금", "빨리", "천천히", "다시", "먼저", "나중에", "함께",
        "키보드", "오타", "수정", "확인", "완료", "시작", "종료", "저장",
        "파일", "사진", "영상", "음성", "인식", "기능", "설정", "화면",
        "버튼", "위치", "크기", "배치", "오른쪽", "왼쪽", "위쪽", "아래쪽",
        "백스페이스", "스페이스", "마침표", "한글", "영어", "기호", "숫자",
        "해줘", "해주세요", "됐어요", "했어요", "갔어요", "왔어요", "봤어요",
        "먹었어요", "좋아요", "싫어요", "있어요", "없어요", "같아요", "달라요"
        ))
        words
        }

        private fun isWeird(text: String): Boolean {
        for (c in text) {
        if (c in 'ㄱ'..'ㅣ') return true
        HangulComposer.decompose(c) ?: continue
        }
        return false
        }

        private fun composePresses(presses: List): String {
        var result = ""
        for (press in presses) result = HangulComposer.append(result, press)
        return result
        }

        fun correctWithPresses(word: String, presses: List): String {
        val basic = correct(word)
        if (basic != word) return basic
        if (presses.isEmpty() || word in koDict) return word
        val wordWeird = isWeird(word)
        var best: String? = null
        var bestScore = -1
        for (i in presses.indices) {
        val pos = keyPositions[presses[i]] ?: continue
        for ((key, other) in keyPositions) {
        if (key == presses[i]) continue
        val rowDiff = kotlin.math.abs(pos.first - other.first)
        val colDiff = kotlin.math.abs(pos.second - other.second)
        if (rowDiff > 1 || colDiff > 1.5) continue
        val candidatePresses = presses.toMutableList()
        candidatePresses[i] = key
        val candidate = composePresses(candidatePresses)
        if (candidate.isEmpty() || candidate == word) continue
        var score = 0
        if (candidate in koDict) score += 10
        if (wordWeird && !isWeird(candidate)) score += 5
        if (score > bestScore) {
        bestScore = score
        best = candidate
        }
        }
        }
        return if (best != null && bestScore >= 5) best else word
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
                // ㅋ줄은 이전 위치 그대로, 백스페이스만 오른쪽 끝에 붙입니다.
                root.addView(
                    keyRow(
                        koRows[2].dropLast(1) + listOf("", "⌫"),
                        weights = listOf(1f, 1f, 1f, 1f, 1f, 1f, 0.5f, 1f),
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

    /** 아래 줄: 한글/영어/기호 모두 같은 위치 */
    private fun bottomRow(): LinearLayout =
        if (symbolMode) {
            keyRow(
                listOf("가", "한/영", ",", " ", lastPunct(), "⏎"),
                weights = listOf(1.5f, 1f, 1f, 4f, 1f, 1.5f)
            )
        } else {
            keyRow(
                listOf("?!", "한/영", "📋", " ", lastPunct(), "🎤", "⏎"),
                weights = listOf(1f, 1f, 1f, 3f, 1f, 1f, 1f)
            )
        }

    private fun keyRow(
        keys: List<String>,
        weights: List<Float>? = null,
        heightDp: Int = 58,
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
                if (key in listOf(".", ",", "!", "?")) {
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
            " " -> commitWordWithSpace()
            else -> {
                if (symbolMode || key.length == 1 && key[0].isDigit() ||
                    key in listOf(",", ".", "!", "?")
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
        // 전체 선택 등 선택 영역이 있으면 그 영역을 지웁니다.
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            composing = ""
            pressHistory.clear()
            ic.commitText("", 1)
            return
        }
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
        val marks = listOf(".", ",", "!", "?")
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)
            )
        }
        marks.forEach { mark ->
            row.addView(Button(this).apply {
                text = mark
                isAllCaps = false
                textSize = 16f
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f
                )
                styleKey(this, mark)
                setOnClickListener {
                    vibrate()
                    setLastPunct(mark)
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
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40)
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
