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
        // v2.31: 아래줄 가중치(합 10)를 가로 8칸에 맞춥니다.
        // 스페이스 왼쪽에 기본 '?' 버튼이 생기고, 오른쪽 구두점 버튼과
        // 같은 너비로 대칭을 이룹니다. (배치: SymbolPopup.normalBottomWeights)
        val unit = 8f / SymbolPopup.weightSum(
            SymbolPopup.normalBottomWeights
        )
        rects(
            listOf("?!", "한/영", "📋", "?", " ", ".", "🎤", "⏎"),
            4f, 0f,
            SymbolPopup.normalBottomWeights.map { it * unit }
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

    // 터치 지점이 누른 키의 경계에서 이만큼(칸) 안쪽이면, 손가락이
    // 경계에 걸쳐 이웃 키를 잘못 눌렀을 가능성이 있다고 보고 이웃
    // 키(자음·모음 모두)를 후보로 함께 봅니다. 키의 35% 폭입니다.
    const val TOUCH_NEIGHBOR_RADIUS = 0.35f

    // 시프트·두 번 누르기로 만들어지는 모음도 실제 키 위치로 되돌립니다.
    // 예: ㅖ는 시프트+ㅔ, ㅠ는 ㅜ 두 번, ㅢ는 ㅡ+ㅣ.
    private val vowelBaseKey = mapOf(
        "ㅖ" to "ㅔ", "ㅒ" to "ㅐ", "ㅕ" to "ㅓ",
        "ㅛ" to "ㅗ", "ㅠ" to "ㅜ", "ㅢ" to "ㅡ"
    )

    // 시프트로 만들어지는 쌍자음도 실제 키 위치(기본 자음)로 되돌립니다.
    private val consonantBaseKey = mapOf(
        "ㄲ" to "ㄱ", "ㄸ" to "ㄷ", "ㅃ" to "ㅂ", "ㅆ" to "ㅅ", "ㅉ" to "ㅈ"
    )

    fun distance(a: KeyRect, b: KeyRect): Float {
        val dx = maxOf(0f, maxOf(a.left - b.right, b.left - a.right))
        val dy = maxOf(0f, maxOf(a.top - b.bottom, b.top - a.bottom))
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }

    /**
     * 터치 지점 (x, y)에서 키 사각형까지의 거리입니다. 키 안이면 0입니다.
     * 누른 키 중심이 아니라 실제 손가락이 닿은 자리를 기준으로
     * 옆 키를 후보로 찾을 때 씁니다.
     */
    fun pointDistance(rect: KeyRect, x: Float, y: Float): Float {
        val dx = maxOf(0f, maxOf(rect.left - x, x - rect.right))
        val dy = maxOf(0f, maxOf(rect.top - y, y - rect.bottom))
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }

    private fun baseKey(key: String): String =
        vowelBaseKey[key] ?: consonantBaseKey[key] ?: key

    private fun isJamoKey(key: String): Boolean =
        key.length == 1 &&
            (HangulComposer.isConsonant(key[0]) ||
                HangulComposer.isVowel(key[0]))

    /**
     * key 둘레 maxDistance(칸 단위) 안에 있는 이웃 키입니다.
     * 키 사각형끼리의 거리(맞닿으면 0)가 가까운 순으로, 같으면
     * 중심이 가까운 순으로 돌려줍니다. 기본은 한글 낱자(자음·모음)
     * 키만이고, jamoOnly=false면 숫자·⌫·space 같은 키도 포함합니다.
     * 예: neighbors("ㄱ") = ㄷ, ㅅ, ㅇ, ㅎ ...
     */
    fun neighbors(
        key: String,
        maxDistance: Float = 1f,
        korean: Boolean = true,
        jamoOnly: Boolean = true
    ): List<String> {
        val keys = if (korean) koreanKeys else englishKeys
        val base = baseKey(key)
        val rect = keys[base] ?: return emptyList()
        val entries = keys.entries.toList()
        return entries.withIndex()
            .filter { (_, e) ->
                e.key != key && e.key != base &&
                    (!jamoOnly || isJamoKey(e.key))
            }
            .map { (index, e) ->
                val d = distance(rect, e.value)
                val center = kotlin.math.abs(e.value.centerX - rect.centerX) +
                    kotlin.math.abs(e.value.centerY - rect.centerY)
                Triple(index, e.key, d to center)
            }
            .filter { (_, _, dd) -> dd.first <= maxDistance + 1e-4f }
            .sortedWith(
                compareBy(
                    { it.third.first }, { it.third.second }, { it.first }
                )
            )
            .map { it.second }
    }

    /**
     * 터치 지점 (x, y)에서 maxDistance(칸 단위) 안쪽에 있는
     * 한글 낱자 키(자음·모음)입니다. 터치 지점에서 키 사각형까지
     * 가까운 순으로 돌려줍니다.
     */
    fun neighborsAt(
        x: Float,
        y: Float,
        maxDistance: Float = TOUCH_NEIGHBOR_RADIUS,
        korean: Boolean = true,
        limit: Int = 3
    ): List<String> {
        val keys = if (korean) koreanKeys else englishKeys
        val entries = keys.entries.toList()
        return entries.withIndex()
            .filter { (_, e) ->
                if (korean) {
                    isJamoKey(e.key)
                } else {
                    e.key.length == 1 && e.key[0] in 'a'..'z'
                }
            }
            .map { (index, e) ->
                val d = pointDistance(e.value, x, y)
                val center = kotlin.math.abs(e.value.centerX - x) +
                    kotlin.math.abs(e.value.centerY - y)
                Triple(index, e.key, d to center)
            }
            .filter { (_, _, dd) -> dd.first <= maxDistance + 1e-4f }
            .sortedWith(
                compareBy(
                    { it.third.first }, { it.third.second }, { it.first }
                )
            )
            .take(limit)
            .map { it.second }
    }

    /**
     * 터치 지점 (x, y)을 받아, 누른 키(key) 말고도 손가락이 닿은
     * 자리에서 가까운 이웃 낱자 키(자음·모음 모두)를 거리순으로
     * 돌려줍니다. 터치가 키 중심이면 빈 목록입니다.
     * 예: ㅂ의 오른쪽 끝을 누르면 [ㅈ], ㄱ의 아래쪽 끝이면 [ㅇ].
     */
    fun touchNeighbors(
        key: String,
        x: Float,
        y: Float,
        radius: Float = TOUCH_NEIGHBOR_RADIUS,
        korean: Boolean = true,
        limit: Int = 3
    ): List<String> {
        val base = baseKey(key)
        return neighborsAt(x, y, radius, korean, limit + 1)
            .filter { it != key && it != base }
            .take(limit)
    }

    /**
     * 누른 키를 맨 앞에 두고, 터치 지점에서 가까운 이웃 키 후보를
     * 잇따라 붙여 돌려줍니다. 맨 앞(누른 키)이 가장 유력한 후보이고,
     * 교정에서는 이 순서대로 후보를 검증합니다.
     */
    fun touchCandidates(
        key: String,
        x: Float,
        y: Float,
        radius: Float = TOUCH_NEIGHBOR_RADIUS,
        korean: Boolean = true,
        limit: Int = 3
    ): List<String> =
        (listOf(key) + touchNeighbors(key, x, y, radius, korean, limit))
            .distinct()
            .take(limit)

    /**
     * 버튼 뷰 안의 터치 좌표(px)를 KeyGeometry의 8칸 좌표계로
     * 옮깁니다. 버튼은 자기 칸을 꽉 채우므로 뷰 안의 비율을 키
     * 사각형에 그대로 대응시킵니다. 키를 찾을 수 없거나 뷰 크기를
     * 아직 모르면 null입니다.
     */
    fun toGridPoint(
        key: String,
        localX: Float,
        localY: Float,
        viewWidth: Float,
        viewHeight: Float,
        korean: Boolean = true
    ): Pair<Float, Float>? {
        if (viewWidth <= 0f || viewHeight <= 0f) return null
        val keys = if (korean) koreanKeys else englishKeys
        val rect = keys[key] ?: return null
        val nx = (localX / viewWidth).coerceIn(0f, 1f)
        val ny = (localY / viewHeight).coerceIn(0f, 1f)
        return (rect.left + nx * rect.width) to
            (rect.top + ny * (rect.bottom - rect.top))
    }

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
