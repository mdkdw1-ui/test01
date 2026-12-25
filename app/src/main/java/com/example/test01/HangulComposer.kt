package com.example.test01

/**
 * 한글 2벌식 조합기.
 * 초성/중성/종성을 받아 완성형 음절로 합치고, 겹받침·복합모음을 지원한다.
 */
object HangulComposer {
    private const val CHOSEONG = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"
    private const val JUNGSEONG = "ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ"
    private const val JONGSEONG = "ㄱㄲㄳㄴㄵㄶㄷㄹㄺㄻㄼㄽㄾㄿㅀㅁㅂㅄㅅㅆㅇㅈㅊㅋㅌㅍㅎ"

    // 2벌식에서 실제로 합쳐지는 복합모음만 둡니다.
    // 예전에는 ㅏ+ㅏ를 ㅑ, ㅜ+ㅜ를 ㅠ, ㅏ+ㅣ를 ㅐ 처럼 바꿔 두어서
    // "ㅜㅜ"가 "ㅠ"가 되거나 받침 없는 음절 뒤에 모음을 누르면
    // 엉뚱한 글자로 바뀌었습니다.
    private val COMPOUND_VOWELS = mapOf(
        "ㅗㅏ" to "ㅘ",
        "ㅗㅐ" to "ㅙ",
        "ㅗㅣ" to "ㅚ",
        "ㅜㅓ" to "ㅝ",
        "ㅜㅔ" to "ㅞ",
        "ㅜㅣ" to "ㅟ",
        "ㅡㅣ" to "ㅢ",
        // 단모음만 두고 두 번 눌러 ㅑㅕㅛㅠㅒㅖ를 만듭니다.
        "ㅏㅏ" to "ㅑ",
        "ㅐㅐ" to "ㅒ",
        "ㅓㅓ" to "ㅕ",
        "ㅔㅔ" to "ㅖ",
        "ㅗㅗ" to "ㅛ",
        "ㅜㅜ" to "ㅠ"
    )

    private val COMPOUND_JONGSEONG = mapOf(
        "ㄱㅅ" to "ㄳ",
        "ㄴㅈ" to "ㄵ",
        "ㄴㅎ" to "ㄶ",
        "ㄹㄱ" to "ㄺ",
        "ㄹㅁ" to "ㄻ",
        "ㄹㅂ" to "ㄼ",
        "ㄹㅅ" to "ㄽ",
        "ㄹㅌ" to "ㄾ",
        "ㄹㅍ" to "ㄿ",
        "ㄹㅎ" to "ㅀ",
        "ㅂㅅ" to "ㅄ",
        "ㅅㅅ" to "ㅆ"
    )

    private val SPLIT_JONGSEONG = mapOf(
        "ㄳ" to ("ㄱ" to "ㅅ"),
        "ㄵ" to ("ㄴ" to "ㅈ"),
        "ㄶ" to ("ㄴ" to "ㅎ"),
        "ㄺ" to ("ㄹ" to "ㄱ"),
        "ㄻ" to ("ㄹ" to "ㅁ"),
        "ㄼ" to ("ㄹ" to "ㅂ"),
        "ㄽ" to ("ㄹ" to "ㅅ"),
        "ㄾ" to ("ㄹ" to "ㅌ"),
        "ㄿ" to ("ㄹ" to "ㅍ"),
        "ㅀ" to ("ㄹ" to "ㅎ"),
        "ㅄ" to ("ㅂ" to "ㅅ")
    )

    private val DOUBLE_CONSONANTS = mapOf(
        "ㄱ" to "ㄲ", "ㄷ" to "ㄸ", "ㅂ" to "ㅃ", "ㅅ" to "ㅆ", "ㅈ" to "ㅉ"
    )

    // 백스페이스 한 번은 마지막 키 입력 하나만 되돌립니다.
    // 복합모음·이중모음은 첫 성분으로, 겹받침·쌍받침은 첫 자음으로
    // 줄입니다. 예: 과 -> 고, 야 -> 아, 밖 -> 박, 있 -> 잇
    // SPLIT_JONGSEONG에 ㄲ·ㅆ을 넣으면 밖 + ㅔ가 박게가 되어
    // 밖에로 다시 읽는 교정이 깨지므로, 백스페이스 전용 표를 따로 둡니다.
    private val SPLIT_VOWEL = mapOf(
        "ㅘ" to ("ㅗ" to "ㅏ"), "ㅙ" to ("ㅗ" to "ㅐ"),
        "ㅚ" to ("ㅗ" to "ㅣ"), "ㅝ" to ("ㅜ" to "ㅓ"),
        "ㅞ" to ("ㅜ" to "ㅔ"), "ㅟ" to ("ㅜ" to "ㅣ"),
        "ㅢ" to ("ㅡ" to "ㅣ"), "ㅑ" to ("ㅏ" to "ㅏ"),
        "ㅒ" to ("ㅐ" to "ㅐ"), "ㅕ" to ("ㅓ" to "ㅓ"),
        "ㅖ" to ("ㅔ" to "ㅔ"), "ㅛ" to ("ㅗ" to "ㅗ"),
        "ㅠ" to ("ㅜ" to "ㅜ")
    )

    private val SPLIT_JONGSEONG_FOR_BACKSPACE = SPLIT_JONGSEONG + mapOf(
        "ㄲ" to ("ㄱ" to "ㄱ"),
        "ㅆ" to ("ㅅ" to "ㅅ")
    )

    private val SINGLE_OF_DOUBLE = DOUBLE_CONSONANTS.entries
        .associate { (single, double) -> double to single }

    fun isConsonant(c: Char): Boolean = CHOSEONG.contains(c)
    fun isVowel(c: Char): Boolean = JUNGSEONG.contains(c)
    fun canBeJongseong(c: Char): Boolean = JONGSEONG.contains(c)

    /** 조합되지 않은 낱자 하나만 있는지 봅니다. 예: ㅇ, ㅏ, ㅋ */
    fun isStandaloneJamo(text: String): Boolean =
        text.length == 1 && text[0].code in 0x3131..0x3163

    /** 초성/중성/종성 -> 완성형 음절 1자 */
    fun compose(cho: String, jung: String, jong: String = ""): String {
        val choIdx = CHOSEONG.indexOf(cho)
        val jungIdx = JUNGSEONG.indexOf(jung)
        if (choIdx < 0 || jungIdx < 0) return cho + jung + jong
        if (jong.isEmpty()) {
            return (0xAC00 + choIdx * 21 * 28 + jungIdx * 28).toChar().toString()
        }
        // 받침 자리에 올 수 없는 자음(ㄸ, ㅃ, ㅉ)이 들어오면 indexOf가 -1을
        // 돌려주는데, 예전에는 여기에 +1을 해서 0(받침 없음)이 되었고
        // 그 글자가 통째로 사라졌습니다(아 + ㅃ -> 아). 지금은 그대로 붙여 돌려줍니다.
        val jongIdx = JONGSEONG.indexOf(jong)
        if (jongIdx < 0) return cho + jung + jong
        return (0xAC00 + choIdx * 21 * 28 + jungIdx * 28 + (jongIdx + 1)).toChar().toString()
    }

    /** 완성형 음절 -> (초성, 중성, 종성) */
    fun decompose(syllable: Char): Triple<String, String, String>? {
        val code = syllable.code - 0xAC00
        if (code < 0 || code >= 11172) return null
        val choIdx = code / (21 * 28)
        val jungIdx = (code % (21 * 28)) / 28
        val jongIdx = code % 28
        val cho = CHOSEONG[choIdx].toString()
        val jung = JUNGSEONG[jungIdx].toString()
        val jong = if (jongIdx == 0) "" else JONGSEONG[jongIdx - 1].toString()
        return Triple(cho, jung, jong)
    }

    fun combineVowels(v1: String, v2: String): String? = COMPOUND_VOWELS[v1 + v2]
    fun combineJongseong(j1: String, j2: String): String? = COMPOUND_JONGSEONG[j1 + j2]
    fun splitJongseong(jong: String): Pair<String, String>? = SPLIT_JONGSEONG[jong]

    /**
     * 현재 조합 문자열 뒤에 새 낱자를 붙이거나 조합한다.
     * 예: ("ㄱ","ㅏ")->"가", ("가","ㄴ")->"간", ("간","ㅏ")->"가나", ("ㅗ","ㅏ")->"ㅘ"
     */
    fun append(current: String, input: String): String {
        if (input.length != 1) return current + input
        val c = input[0]
        if (current.isEmpty()) return input

        val last = current.last()
        val prefix = current.dropLast(1)
        val decomp = decompose(last)

        if (decomp != null) {
            val (cho, jung, jong) = decomp
            if (isVowel(c)) {
                return if (jong.isEmpty()) {
                    val combined = combineVowels(jung, c.toString())
                    if (combined != null) prefix + compose(cho, combined)
                    else current + c
                } else {
                    val split = splitJongseong(jong)
                    if (split != null) {
                        prefix + compose(cho, jung, split.first) +
                            compose(split.second, c.toString())
                    } else {
                        prefix + compose(cho, jung) + compose(jong, c.toString())
                    }
                }
            } else if (isConsonant(c)) {
                return if (jong.isEmpty()) {
                    // ㄸ·ㅃ·ㅉ은 받침이 될 수 없으므로 초성 낱자로 남겨 둡니다.
                    // 예: 가 + ㄸ -> 가ㄸ -> (ㅡ) 가뜨 -> (ㄱ) 가뜩
                    if (canBeJongseong(c)) prefix + compose(cho, jung, c.toString())
                    else current + c
                } else if (jong == c.toString() &&
                    DOUBLE_CONSONANTS.containsKey(jong)
                ) {
                    // 받침과 같은 자음을 또 누르면 쌍자음 초성으로 넘깁니다.
                    // 예: 오타 + ㄷ + ㄷ -> 오타ㄸ (오탇ㄷ 아님)
                    prefix + compose(cho, jung) + DOUBLE_CONSONANTS[jong]
                } else {
                    val combined = combineJongseong(jong, c.toString())
                    if (combined != null) prefix + compose(cho, jung, combined)
                    else current + c
                }
            }
        } else if (isConsonant(last) && last == c &&
            DOUBLE_CONSONANTS.containsKey(last.toString())
        ) {
            return prefix + DOUBLE_CONSONANTS[last.toString()]
        } else if (isConsonant(last) && isVowel(c)) {
            return prefix + compose(last.toString(), c.toString())
        } else if (isVowel(last) && isVowel(c)) {
            val combined = combineVowels(last.toString(), c.toString())
            if (combined != null) return prefix + combined
        }
        return current + c
    }

    /**
     * 조합 문자열에서 마지막 키 입력 하나를 되돌립니다.
     * lastPress가 합쳐진 글자 자체(시프트로 친 ㄲ·ㅒ 등)와 같으면
     * 그 키 한 번을 통째로 지우고, 아니면 성분 하나로 줄입니다.
     * 예: 과(ㅏ) -> 고, 야(ㅏ) -> 아, 얘(ㅒ) -> ㅇ, 밖(ㄱ) -> 박
     */
    fun dropLastJamo(text: String, lastPress: String? = null): String {
        if (text.isEmpty()) return text
        val last = text.last()
        val prefix = text.dropLast(1)
        // 단독 자음·모음 낱자 하나만 남은 경우(예: ㅇ, ㅏ, ㅋ)는 누른 키
        // 기록과 상관없이 그 낱자를 통째로 지워 빈 문자열로 되돌립니다.
        // 예전에도 아래 끝에서 빈 문자열이 됐지만, 합쳐진 복합모음
        // (ㅘ·ㅠ)이나 쌍자음(ㄲ)을 나누는 규칙과 섞이지 않도록 여기서
        // 먼저 분명히 끝냅니다. 예: ㅇ 뒤 백스페이스 -> ""
        if (text.length == 1 && last.code in 0x3131..0x3163) {
            val lastStr = last.toString()
            if (!SPLIT_VOWEL.containsKey(lastStr) &&
                !DOUBLE_CONSONANTS.containsValue(lastStr)
            ) {
                return ""
            }
        }
        val decomp = decompose(last)
        if (decomp != null) {
            val (cho, jung, jong) = decomp
            if (jong.isNotEmpty()) {
                val split = SPLIT_JONGSEONG_FOR_BACKSPACE[jong]
                return if (split != null && lastPress != jong) {
                    prefix + compose(cho, jung, split.first)
                } else {
                    prefix + compose(cho, jung)
                }
            }
            val vowelSplit = SPLIT_VOWEL[jung]
            return if (vowelSplit != null && lastPress != jung) {
                prefix + compose(cho, vowelSplit.first)
            } else {
                prefix + cho
            }
        }
        val lastStr = last.toString()
        val vowelSplit = SPLIT_VOWEL[lastStr]
        if (vowelSplit != null && lastPress != lastStr) {
            return prefix + vowelSplit.first
        }
        val single = SINGLE_OF_DOUBLE[lastStr]
        if (single != null && lastPress != lastStr) {
            return prefix + single
        }
        return prefix
    }

    /**
     * 완성된 문자열을 이 키보드의 키 입력 기록으로 되돌립니다.
     * 추천 후보를 골랐거나 자동 교정으로 글자가 바뀐 뒤에도
     * 누른 키 기록이 지금 글자와 어긋나지 않게 맞출 때 씁니다.
     * 예: 수정 -> ㅅㅜㅈㅓㅇ, 과 -> ㄱㅗㅏ, 야 -> ㅇㅏㅏ
     */
    fun pressesFor(text: String): List<String> {
        val presses = mutableListOf<String>()
        for (ch in text) {
            val decomp = decompose(ch)
            if (decomp != null) {
                val (cho, jung, jong) = decomp
                presses.add(cho)
                val vowelSplit = SPLIT_VOWEL[jung]
                if (vowelSplit != null) {
                    presses.add(vowelSplit.first)
                    presses.add(vowelSplit.second)
                } else {
                    presses.add(jung)
                }
                if (jong.isNotEmpty()) {
                    val jongSplit = SPLIT_JONGSEONG_FOR_BACKSPACE[jong]
                    if (jongSplit != null) {
                        presses.add(jongSplit.first)
                        presses.add(jongSplit.second)
                    } else {
                        presses.add(jong)
                    }
                }
            } else {
                val chStr = ch.toString()
                val vowelSplit = SPLIT_VOWEL[chStr]
                val single = SINGLE_OF_DOUBLE[chStr]
                when {
                    vowelSplit != null -> {
                        presses.add(vowelSplit.first)
                        presses.add(vowelSplit.second)
                    }
                    single != null -> {
                        presses.add(single)
                        presses.add(single)
                    }
                    else -> presses.add(chStr)
                }
            }
        }
        return presses
    }
}
