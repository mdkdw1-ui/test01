package com.example.test01

/**
 * v2.31: 특정 낱말 1:1 치환표(koReplacements·OovDictionary 개별 추가) 대신
 * 쓰는 **일반 오타 교정 엔진**입니다.
 *
 * 누른 키(presses)를 기준으로 한 편집 연산을 일반 규칙으로 만들어 냅니다.
 *  - 물리 인접 키 치환: 두벌식 키 사각형 거리(KeyGeometry)로 비용을 정합니다.
 *    맞닿은 키(d=0)는 0.35, 한 키 건너(d=1)는 0.75처럼 멀수록 비쌉니다.
 *    예: 기즌 -> 기준(ㅡ↔ㅜ, 맞닿음 0.35)이 기존(ㅡ↔ㅗ, d=1, 0.75)보다 먼저입니다.
 *  - 모음 교환: ㅔ↔ㅣ·ㅡ↔ㅜ·ㅏ↔ㅓ·ㅜ↔ㅓ 같은 흔한 헷갈림 쌍.
 *  - 받침·모음 삽입: 모음 뒤 자음(ㅁ·ㄴ·ㅇ·ㄹ 우선), 자음 뒤 모음.
 *  - 키 삭제·인접 키 순서 바꿈.
 *  - ㅡ+ㅜ→ㅠ 같은 겹모음 결합은 조합기(HangulComposer)가 그대로 처리합니다.
 *    예: 리브ㅜ에서 ㅡ를 ㅜ로 바꾸면 ㅜ+ㅜ=ㅠ가 되어 리뷰가 됩니다.
 *
 * 후보는 [isTarget]으로 사전·보호 목록을 확인한 뒤 (비용, 빈도 순위, 사전 등급)으로
 * 정렬합니다. 자동 교정(autoEligible)은 기존 보수적 규칙을 그대로 따라
 * 모음 교환·흔한 받침(ㅁ·ㅇ) 삽입·키 삭제처럼 이미 자동 허용하던 연산만
 * 쓰고, 비슷한 비용의 다른 후보가 있으면 고르지 않습니다.
 *
 * [lexicon]은 번들된 공개 사전(koDict·OovDictionary·WordFrequency) 어디에도
 * 없는 어휘를 위한 최소한의 낱말 데이터입니다. 치환 규칙이 아니라
 * "교정 결과로 만들 수 있는 말"의 목록입니다.
 */
object GeneralTypoEngine {

    /**
     * 교정·보호 판정에 함께 쓰는 일반 어휘 목록(데이터).
     * - 흔한 정상어 보호: 가수, 교수, 구축, 메뉴, 나누다
     *   (WordFrequency 상위 6,000개·OovDictionary·koDict 어디에도 없어
     *    일반 교정에 바뀌던 말입니다.)
     * - 교정 결과로 만들 수 있는 말: 체험단, 리뷰, 특가, 소품, 커뮤니티, 번역률, 최소화면
     *   (FrequencyWords·mecab-ko-dic 같은 공개 한국어 목록에도 없는
     *    최근 어휘라 목록에 없으면 후보가 사전 확인을 통과하지 못합니다.)
     */
    val lexicon: Set<String> = setOf(
        "가수", "교수", "구축", "메뉴", "나누다",
        "체험단", "리뷰", "특가", "소품", "커뮤니티", "번역률", "최소화면"
    )

    data class Match(
        val word: String,
        val cost: Double,
        val autoEligible: Boolean,
        /** 모음 삭제처럼 제대로 친 말을 짧은 말로 바꿀 수 있는 위험한 편집 */
        val risky: Boolean = false
    )

    private const val INSERT_COMMON = 0.45
    private const val INSERT_OTHER = 0.60
    private const val VOWEL_INSERT = 0.55
    private const val COMPOUND_VOWEL_INSERT = 0.45
    private const val DELETE_COST = 0.55
    private const val TRANSPOSE_COST = 0.60

    private val consonants =
        charArrayOf('ㄱ', 'ㄴ', 'ㄷ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅅ', 'ㅇ', 'ㅈ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ')
    private val vowels = charArrayOf('ㅏ', 'ㅐ', 'ㅓ', 'ㅔ', 'ㅗ', 'ㅜ', 'ㅡ', 'ㅣ')
    private val commonBatchim = setOf('ㅁ', 'ㄴ', 'ㅇ', 'ㄹ')

    /**
     * 자동 교정에 허용하는 모음 교환 쌍입니다. 예전 v2.29 자동 경로가
     * 허용하던 보수적 쌍만 둡니다. ㅜ↔ㅓ·ㅐ↔ㅓ처럼 제대로 친 말
     * (가줘→가져, 서부→서버)을 바꿀 수 있는 쌍은 추천 전용입니다.
     * 알려쥬→알려줘는 겹모음(ㅜㅜ→ㅠ) 교정 규칙이 따로 처리합니다.
     */
    private val autoVowelPairs = setOf(
        "ㅣㅔ", "ㅔㅣ", "ㅔㅐ", "ㅐㅔ", "ㅡㅜ", "ㅜㅡ",
        "ㅏㅓ", "ㅓㅏ", "ㅏㅣ", "ㅣㅏ", "ㅏㅡ", "ㅡㅏ",
        "ㅗㅜ", "ㅜㅗ", "ㅗㅡ", "ㅡㅗ"
    )

    /** 추천까지 허용하는 모음 헷갈림 쌍(물리 인접 여부와 별개로 흔한 것). */
    private val vowelConfusions = setOf(
        "ㅣㅔ", "ㅔㅣ", "ㅔㅐ", "ㅐㅔ", "ㅡㅜ", "ㅜㅡ", "ㅗㅜ", "ㅜㅗ",
        "ㅓㅡ", "ㅡㅓ", "ㅏㅣ", "ㅣㅏ", "ㅓㅏ", "ㅏㅓ", "ㅐㅓ", "ㅓㅐ",
        "ㅗㅡ", "ㅡㅗ", "ㅏㅡ", "ㅡㅏ", "ㅜㅓ", "ㅓㅜ", "ㅐㅣ", "ㅣㅐ"
    )

    private val keyRects by lazy { KeyGeometry.koreanKeys }

    private fun keyDistance(a: Char, b: Char): Float {
        val ra = keyRects[a.toString()] ?: return Float.MAX_VALUE
        val rb = keyRects[b.toString()] ?: return Float.MAX_VALUE
        return KeyGeometry.distance(ra, rb)
    }

    /** 자모 키 하나를 바꿀 때의 (다른 키, 비용, 자동 허용) 목록입니다. */
    private val narrowVowelPairs = setOf(
        "ㅣㅔ", "ㅔㅣ", "ㅔㅐ", "ㅐㅔ", "ㅡㅜ", "ㅜㅡ"
    )

    private class Sub(
        val key: Char,
        val cost: Double,
        val auto: Boolean,
        val narrow: Boolean = false
    )

    private val substitutions: Map<Char, List<Sub>> by lazy {
        val out = HashMap<Char, List<Sub>>()
        for (k in consonants + vowels) {
            val list = ArrayList<Sub>()
            val kText = k.toString()
            val kVowel = HangulComposer.isVowel(k)
            for (o in consonants + vowels) {
                if (o == k) continue
                val oVowel = HangulComposer.isVowel(o)
                if (kVowel != oVowel) continue
                val pair = kText + o
                val d = keyDistance(k, o)
                if (kVowel) {
                    val known = pair in autoVowelPairs || pair in vowelConfusions
                    val narrow = pair in narrowVowelPairs
                    if (d <= 0.05f) {
                        val cost = if (known) 0.35 else 0.45
                        list.add(Sub(o, cost, auto = pair in autoVowelPairs, narrow = narrow))
                    } else if (d <= 1.0f && known) {
                        list.add(Sub(o, 0.35 + 0.40 * d, auto = false, narrow = narrow))
                    } else if (known) {
                        list.add(Sub(o, 0.80, auto = false, narrow = narrow))
                    }
                } else {
                    if (d <= 0.05f) {
                        list.add(Sub(o, 0.40, auto = false))
                    } else if (d <= 1.0f) {
                        list.add(Sub(o, 0.75, auto = false))
                    }
                }
            }
            out[k] = list.sortedBy { it.cost }.toList()
        }
        out
    }

    private fun isJamoPress(token: String): Boolean =
        token.length == 1 && (HangulComposer.isConsonant(token[0]) || HangulComposer.isVowel(token[0]))

    private fun composeTokens(tokens: List<String>): String {
        var result = ""
        for (t in tokens) result = HangulComposer.append(result, t)
        return result
    }

    private fun hasStandaloneJamo(text: String): Boolean {
        for (c in text) if (c.code in 0x3131..0x3163) return true
        return false
    }

    private class Seed(
        val tokens: List<String>,
        val cost: Double,
        val auto: Boolean,
        val kind: Int = 0,
        val hasDelete: Boolean = false,
        val risky: Boolean = false
    ) {
        companion object {
            const val SUB = 0
            const val INSERT = 1
            const val DELETE = 2
            const val TRANSPOSE = 3
            const val COMPOUND = 4
        }
    }

    /**
     * 누른 키에서 [maxCost] 안의 편집 후보를 찾습니다.
     * 1단계 편집(치환·삽입·삭제·전치)을 먼저 보고, 하나도 없을 때만
     * 2단계(치환+치환/삭제)를 봅니다. 마감 시간을 넘기면 지금까지 찾은
     * 후보가 1개일 때만 그것을 돌려주고, 아니면 빈 목록입니다.
     */
    fun findMatches(
        word: String,
        presses: List<String>,
        maxCost: Double,
        deadlineMs: Long,
        isTarget: (String) -> Boolean,
        rankOf: (String) -> Int,
        tierOf: (String) -> Int = { 0 },
        narrowAutoOnly: Boolean = false
    ): List<Match> {
        if (presses.isEmpty() || presses.size > 14) return emptyList()
        if (presses.any { !isJamoPress(it) }) return emptyList()
        val found = HashMap<String, Match>()

        fun evaluate(seed: Seed) {
            if (seed.cost > maxCost + 1e-9) return
            val candidate = composeTokens(seed.tokens)
            if (candidate == word || candidate.isEmpty()) return
            if (hasStandaloneJamo(candidate)) return
            if (!isTarget(candidate)) return
            val old = found[candidate]
            if (old == null || seed.cost < old.cost ||
                (seed.cost == old.cost && seed.auto && !old.autoEligible)
            ) {
                found[candidate] = Match(candidate, seed.cost, seed.auto, seed.risky)
            }
        }

        // ---- 1단계: 한 번의 편집 ----
        val firstSeeds = LinkedHashMap<String, Seed>()
        fun addFirst(
            tokens: List<String>,
            cost: Double,
            auto: Boolean,
            kind: Int,
            hasDelete: Boolean = false,
            risky: Boolean = false,
            evaluateNow: Boolean = true
        ) {
            if (cost > maxCost + 1e-9) return
            val seed = Seed(tokens, cost, auto, kind, hasDelete, risky)
            val key = tokens.joinToString("\u0001")
            val old = firstSeeds[key]
            if (old == null || cost < old.cost) firstSeeds[key] = seed
            if (evaluateNow) evaluate(seed)
        }

        val n = presses.size
        // 치환
        for (i in 0 until n) {
            val k = presses[i][0]
            for (sub in substitutions[k].orEmpty()) {
                val tokens = presses.toMutableList()
                tokens[i] = sub.key.toString()
                addFirst(
                    tokens, sub.cost,
                    auto = sub.auto && (!narrowAutoOnly || sub.narrow),
                    kind = Seed.SUB
                )
            }
        }
        // 삽입: 모음 뒤에 받침 자음, 자음 뒤에 모음
        for (i in 0 until n) {
            val prev = presses[i][0]
            val next = if (i + 1 < n) presses[i + 1][0] else null
            if (HangulComposer.isVowel(prev) && next != null && HangulComposer.isConsonant(next)) {
                for (c in consonants) {
                    val tokens = presses.toMutableList()
                    tokens.add(i + 1, c.toString())
                    val cost = if (c in commonBatchim) INSERT_COMMON else INSERT_OTHER
                    addFirst(tokens, cost, auto = c == 'ㅁ' || c == 'ㅇ', kind = Seed.INSERT)
                }
            }
            if (HangulComposer.isVowel(prev) && next == null) {
                // 끝 모음 뒤 받침 하나
                for (c in consonants) {
                    val tokens = presses.toMutableList()
                    tokens.add(i + 1, c.toString())
                    val cost = if (c in commonBatchim) INSERT_COMMON else INSERT_OTHER
                    addFirst(tokens, cost, auto = c == 'ㅁ' || c == 'ㅇ', kind = Seed.INSERT)
                }
            }
            if (HangulComposer.isConsonant(prev)) {
                for (v in vowels) {
                    val tokens = presses.toMutableList()
                    tokens.add(i + 1, v.toString())
                    addFirst(tokens, VOWEL_INSERT, auto = false, kind = Seed.INSERT)
                }
            }
            if (HangulComposer.isVowel(prev)) {
                // 겹모음 완성: ㅗ+ㅣ=ㅚ, ㅜ+ㅓ=ㅝ, ㅡ+ㅣ=ㅢ 처럼 두 번 눌러
                // 만들어지는 모음을 한 번에 채워 넣습니다.
                for (v in vowels) {
                    if (HangulComposer.combineVowels(prev.toString(), v.toString()) == null) continue
                    val tokens = presses.toMutableList()
                    tokens.add(i + 1, v.toString())
                    addFirst(tokens, COMPOUND_VOWEL_INSERT, auto = false, kind = Seed.COMPOUND)
                }
            }
        }
        // 겹모음을 두 번 친 뒤 두 번째 모음을 옆 모음 키로 잘못 누른 경우입니다.
        // 예: 쥬(ㅈ+ㅜ+ㅜ=ㅠ) -> 줘(ㅈ+ㅜ+ㅓ=ㅝ), 알려쥬 -> 알려줘
        // ㅜ를 두 번 눌러 ㅠ(쥬)를 칠 자리에 ㅜ+ㅓ의 ㅝ(줘)를 치려던 경우만
        // 봅니다. ㅗㅗ(요) -> ㅗㅏ(와)처럼 다른 겹모음까지 넓히면
        // 줄여요 -> 줄여와 같은 정상어가 바뀝니다.
        for (i in 0 until n - 1) {
            val a = presses[i][0]
            val b = presses[i + 1][0]
            if (a != 'ㅜ' || b != 'ㅜ') continue
            for (sub in substitutions[b].orEmpty()) {
                if (!HangulComposer.isVowel(sub.key)) continue
                if (HangulComposer.combineVowels(a.toString(), sub.key.toString()) == null) continue
                val tokens = presses.toMutableList()
                tokens[i + 1] = sub.key.toString()
                addFirst(tokens, sub.cost, auto = true, kind = Seed.SUB)
            }
        }
        // 삭제: 한 번의 삭제만으로 자동 교정하지는 않습니다. 안주 -> 아주,
        // 마루 -> 말처럼 제대로 친 말이 짧은 말로 바뀔 수 있기 때문입니다.
        // 2단계에서 다른 교정과 함께 남은 자음을 지우는 경우(샆은건 ->
        // 싶은건)만 자동 교정에 허용합니다.
        for (i in 0 until n) {
            val tokens = presses.toMutableList().apply { removeAt(i) }
            if (tokens.isNotEmpty()) {
                addFirst(
                    tokens, DELETE_COST,
                    auto = false,
                    kind = Seed.DELETE,
                    hasDelete = true,
                    risky = HangulComposer.isVowel(presses[i][0])
                )
            }
        }
        // 인접 키 순서 바꿈
        for (i in 0 until n - 1) {
            val tokens = presses.toMutableList()
            val t = tokens[i]
            tokens[i] = tokens[i + 1]
            tokens[i + 1] = t
            addFirst(tokens, TRANSPOSE_COST, auto = false, kind = Seed.TRANSPOSE)
        }

        // 1단계에서 단단한 후보가 나왔으면 2단계는 보지 않습니다.
        // 합성일 뿐인 약한 후보만 있으면 2단계까지 보고 더 나은 후보를 찾습니다.
        // 예: 채소화면 -> 채소+하면(약함, 1단계) vs 최소화면(단단함, 2단계)
        if (found.values.any { tierOf(it.word) == 0 }) {
            return sorted(found.values, rankOf, tierOf)
        }
        if (System.currentTimeMillis() > deadlineMs) {
            return if (found.isEmpty()) emptyList() else sorted(found.values, rankOf, tierOf)
        }

        // ---- 2단계: 치환 또는 삭제를 한 번 더 ----
        var checked = 0
        var timedOut = false
        for (seed in firstSeeds.values) {
            if (seed.kind == Seed.INSERT || seed.kind == Seed.TRANSPOSE) continue
            if (seed.cost + 0.35 > maxCost + 1e-9) continue
            val tokens = seed.tokens
            val m = tokens.size
            for (i in 0 until m) {
                if (++checked % 128 == 0 &&
                    System.currentTimeMillis() > deadlineMs
                ) {
                    timedOut = true
                    break
                }
                val k = tokens[i][0]
                for (sub in substitutions[k].orEmpty()) {
                    val cost = seed.cost + sub.cost
                    if (cost > maxCost + 1e-9) continue
                    val next = tokens.toMutableList()
                    next[i] = sub.key.toString()
                    // 2단계 자동 교정은 겹받침에서 남은 자음을 지우는
                    // 경우(샆은건 -> 싶은건)처럼 삭제가 함께 있을 때만.
                    val twoAuto = seed.auto && sub.auto &&
                        seed.hasDelete && (!narrowAutoOnly || sub.narrow)
                    evaluate(Seed(next, cost, twoAuto, Seed.SUB, seed.hasDelete, seed.risky))
                }
                if (HangulComposer.isVowel(k)) {
                    for (v in vowels) {
                        if (HangulComposer.combineVowels(k.toString(), v.toString()) == null) continue
                        val cost = seed.cost + COMPOUND_VOWEL_INSERT
                        if (cost > maxCost + 1e-9) continue
                        val next = tokens.toMutableList()
                        next.add(i + 1, v.toString())
                        evaluate(Seed(next, cost, false, Seed.COMPOUND, seed.hasDelete, seed.risky))
                    }
                }
                val delCost = seed.cost + DELETE_COST
                if (delCost <= maxCost + 1e-9 && m > 1) {
                    val next = tokens.toMutableList().apply { removeAt(i) }
                    val isConsonantDelete = HangulComposer.isConsonant(k)
                    evaluate(
                        Seed(
                            next, delCost,
                            seed.auto && isConsonantDelete,
                            Seed.DELETE,
                            hasDelete = true,
                            risky = seed.risky || HangulComposer.isVowel(k)
                        )
                    )
                }
            }
            if (timedOut) break
        }
        if (timedOut && found.isEmpty()) return emptyList()
        return sorted(found.values, rankOf, tierOf)
    }

    private fun sorted(
        matches: Collection<Match>,
        rankOf: (String) -> Int,
        tierOf: (String) -> Int
    ): List<Match> =
        matches.sortedWith(
            compareBy<Match>(
                { tierOf(it.word) },
                { it.cost },
                { rankOf(it.word) },
                { it.word.length },
                { it.word }
            )
        )

    /**
     * 점(.)으로 이어 친 초성 약어를 사전에서 펼칩니다. 예: ㅌ.ㄱ -> 특가
     *
     * 먼저 점을 ㅡ로 되돌린 글자(ㅌ.ㄱ -> 특)가 사전 낱말의 첫 음절이
     * 되고, 이어지는 자음들이 나머지 음절의 초성과 맞는 낱말을
     * 사전 전체에서 찾습니다. 정확히 하나로 좁혀질 때만 돌려줍니다.
     */
    fun abbreviateInitials(word: String, vocabulary: Set<String>): String? {
        if (!word.contains('.')) return null
        val parts = word.split('.')
        if (parts.size < 2) return null
        if (parts.any { it.length != 1 || !HangulComposer.isConsonant(it[0]) }) return null
        val repaired = composeTokens(word.replace('.', 'ㅡ').map { it.toString() })
        if (repaired.isEmpty() || hasStandaloneJamo(repaired)) return null
        // 점을 ㅡ로 되돌린 앞부분이 몇 음절인지 셉니다 (예: ㅌ.ㄱ -> 특 1음절)
        val repairedSyllables = repaired.length
        if (repairedSyllables >= parts.size) return null
        val remaining = parts.drop(repairedSyllables)
        val found = LinkedHashSet<String>()
        for (candidate in vocabulary) {
            if (candidate.length != parts.size) continue
            if (!candidate.startsWith(repaired)) continue
            var ok = true
            for (j in remaining.indices) {
                val dec = HangulComposer.decompose(candidate[repairedSyllables + j]) ?: run { ok = false; null }
                if (dec == null) { ok = false; break }
                if (dec.first != remaining[j]) { ok = false; break }
            }
            if (ok) found.add(candidate)
            if (found.size > 1) return null
        }
        return if (found.size == 1) found.first() else null
    }
}
