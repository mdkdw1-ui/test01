package com.example.test01

/**
 * 두벌식 키보드 좌표 모델입니다. (test01 배치를 그대로 옮긴 자체 설계)
 *
 * 오타 교정에서 "누른 키 근처"를 감으로 정하지 않고 키 사각형
 * 사이 거리로 계산하기 위해 둡니다. 특히 백스페이스(⌫) 주변과
 * 스페이스 주변 키가 어디까지인지 좌표로 정하고, 그 결과를
 * 백스페이스 근처 모음 오타 교정에 씁니다.
 *
 * 좌표는 한글 줄의 가로 8칸을 1로 두었습니다.
 * - 윗줄(ㅂ..ㅔ) y=1, 가운뎃줄(ㅁ..ㅣ) y=2,
 *   아랫줄(ㅋ..ㅡ,⌫) y=3, 아래 기능줄(space 등) y=4
 * - 숫자줄(1..0) y=0
 * 아랫줄은 왼쪽 여백 0.5칸 뒤에서 시작하고, 백스페이스는
 * ㅡ 오른쪽의 빈 0.5칸까지 합쳐 1.5칸 폭으로 넓혔습니다.
 * 그래서 예전에 터치가 먹히지 않던 ㅡ와 ⌫ 사이 빈칸이
 * 이제 ⌫ 영역에 들어옵니다. ㅡ의 터치 영역은 그대로입니다.
 */
object KeyGeometry {

    data class KeyRect(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float
    ) {
        val width: Float get() = right - left
        val centerX: Float get() = (left + right) / 2f
        val centerY: Float get() = (top + bottom) / 2f

        fun contains(x: Float, y: Float): Boolean =
            x >= left && x < right && y >= top && y < bottom
    }

    private fun rects(
        keys: List<String>,
        top: Float,
        startX: Float,
        widths: List<Float>
    ): Map<String, KeyRect> {
        val out = LinkedHashMap<String, KeyRect>()
        var x = startX
        keys.forEachIndexed { index, key ->
            val w = widths.getOrElse(index) { 1f }
            if (key.isNotEmpty()) {
                out[key] = KeyRect(x, top, x + w, top + 1f)
            }
            x += w
        }
        return out
    }

    private val bottomRow: Map<String, KeyRect> = run {
        // 아래줄 가중치 1,1,1,3,1,1,1(합 9)을 가로 8칸에 맞춥니다.
        val unit = 8f / 9f
        rects(
            listOf("?!", "한/영", "📋", " ", ".", "🎤", "⏎"),
            4f, 0f,
            listOf(unit, unit, unit, 3f * unit, unit, unit, unit)
        )
    }

    val koreanKeys: Map<String, KeyRect> = LinkedHashMap<String, KeyRect>().apply {
        putAll(
            rects(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                0f, 0f, List(10) { 0.8f }
            )
        )
        putAll(
            rects(
                listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅗ", "ㅐ", "ㅔ"),
                1f, 0f, emptyList()
            )
        )
        putAll(
            rects(
                listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅓ", "ㅏ", "ㅣ"),
                2f, 0f, emptyList()
            )
        )
        // 백스페이스는 1.5칸: 6.5~8.0 (예전에는 6.5~7.0 빈칸 + 7.0~8.0 ⌫)
        putAll(
            rects(
                listOf("ㅋ", "ㅌ", "ㅊ", "ㅍ", "ㅜ", "ㅡ", "⌫"),
                3f, 0.5f,
                listOf(1f, 1f, 1f, 1f, 1f, 1f, 1.5f)
            )
        )
        putAll(bottomRow)
    }

    val englishKeys: Map<String, KeyRect> = LinkedHashMap<String, KeyRect>().apply {
        putAll(
            rects(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                0f, 0f, List(10) { 0.8f }
            )
        )
        putAll(
            rects(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                1f, 0f, List(10) { 0.8f }
            )
        )
        putAll(
            rects(
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                2f, 0.4f, List(9) { 0.8f }
            )
        )
        // ⇧ 1.5칸 + 글자 7×0.8칸 + ⌫ 1.5칸 = 가로 8칸
        putAll(
            rects(
                listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"),
                3f, 0f,
                listOf(1.5f) + List(7) { 0.8f } + listOf(1.5f)
            )
        )
        putAll(bottomRow)
    }

    val backspace: KeyRect = koreanKeys.getValue("⌫")
    val space: KeyRect = koreanKeys.getValue(" ")

    // 백스페이스 바로 옆~한 칸 안쪽. ㅡ(0)·ㅣ(0)·ㅏ(0)·ㅓ(0.5)·
    // ㅔ(1.0)·ㅐ(1.0)·ㅜ(1.0)·ㅗ(1.118)이 들어옵니다.
    private const val NEAR_BACKSPACE = 1.2f
    // 스페이스에 맞닿거나 살짝 붙은 키. ㅜ(0)·ㅡ(0.167)이 들어옵니다.
    private const val NEAR_SPACE = 0.5f

    // 시프트·두 번 누르기로 만들어지는 모음도 실제 키 위치로 되돌립니다.
    // 예: ㅖ는 시프트+ㅔ, ㅠ는 ㅜ 두 번, ㅢ는 ㅡ+ㅣ.
    private val vowelBaseKey = mapOf(
        "ㅖ" to "ㅔ", "ㅒ" to "ㅐ", "ㅕ" to "ㅓ",
        "ㅛ" to "ㅗ", "ㅠ" to "ㅜ", "ㅢ" to "ㅡ"
    )

    fun distance(a: KeyRect, b: KeyRect): Float {
        val dx = maxOf(0f, maxOf(a.left - b.right, b.left - a.right))
        val dy = maxOf(0f, maxOf(a.top - b.bottom, b.top - a.bottom))
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }

    private fun baseKey(key: String): String = vowelBaseKey[key] ?: key

    fun isNearBackspace(key: String): Boolean {
        val rect = koreanKeys[baseKey(key)] ?: return false
        if (baseKey(key) == "⌫" || baseKey(key) == " ") return false
        return distance(rect, backspace) <= NEAR_BACKSPACE
    }

    /** 백스페이스에서 1.2칸 안에 있는 한글 키입니다. (⌫·space 제외) */
    fun nearBackspaceKeys(): Set<String> =
        koreanKeys.entries
            .filter { (key, rect) ->
                key != "⌫" && key != " " &&
                    distance(rect, backspace) <= NEAR_BACKSPACE
            }
            .map { it.key }
            .toSet()

    /**
     * 백스페이스를 누르려다 잘못 누르기 쉬운 모음입니다.
     * 근처 기본 모음(ㅡ·ㅣ·ㅏ·ㅓ·ㅔ·ㅐ·ㅗ·ㅜ)과 그 변형(ㅖ·ㅒ·ㅕ·ㅛ·ㅠ·ㅢ)을
     * 함께 돌려줍니다. 예: ㅔ를 시프트로 친 ㅖ, ㅜ를 두 번 친 ㅠ.
     */
    fun nearBackspaceVowels(): Set<String> {
        val base = nearBackspaceKeys().filter {
            it.length == 1 && HangulComposer.isVowel(it[0])
        }.toSet()
        val shifted = vowelBaseKey.entries
            .filter { it.value in base }
            .map { it.key }
        return base + shifted
    }

    fun isNearSpace(key: String): Boolean {
        val rect = koreanKeys[baseKey(key)] ?: return false
        if (baseKey(key) == " " || baseKey(key) == "⌫") return false
        return distance(rect, space) <= NEAR_SPACE
    }

    /** 스페이스를 누르려다 잘못 누르기 쉬운 모음입니다. ㅜ·ㅡ와 변형 ㅠ·ㅢ. */
    fun nearSpaceVowels(): Set<String> {
        val base = koreanKeys.entries
            .filter { (key, rect) ->
                key != " " && key != "⌫" && key.length == 1 &&
                    HangulComposer.isVowel(key[0]) &&
                    distance(rect, space) <= NEAR_SPACE
            }
            .map { it.key }
            .toSet()
        val shifted = vowelBaseKey.entries
            .filter { it.value in base }
            .map { it.key }
        return base + shifted
    }

    /** 좌표가 어느 키 안에 있는지 봅니다. 키 사이 빈칸이면 null입니다. */
    fun hitTest(x: Float, y: Float, korean: Boolean = true): String? {
        val keys = if (korean) koreanKeys else englishKeys
        for ((key, rect) in keys) {
            if (rect.contains(x, y)) return key
        }
        return null
    }

    /**
     * 백스페이스 주변 글자 키입니다. 영문에서 p·l·0처럼 ⌫ 바로
     * 위·왼쪽에 있어 잘못 눌리기 쉬운 키를 확인할 때 씁니다.
     * 한글은 NEAR_BACKSPACE(1.2칸), 영문은 두 줄 위 0까지 보도록 2.05칸.
     */
    fun backspaceNeighbors(english: Boolean = false): Set<String> {
        val keys = if (english) englishKeys else koreanKeys
        val bs = keys.getValue("⌫")
        val limit = if (english) 2.05f else NEAR_BACKSPACE
        return keys.entries
            .filter { (key, rect) ->
                key != "⌫" && key != " " && key.length == 1 &&
                    distance(rect, bs) <= limit
            }
            .map { it.key }
            .toSet()
    }
}
