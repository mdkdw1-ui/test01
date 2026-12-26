package com.example.test01

/**
 * 영타(QWERTY) ↔ 한타(2벌식) 변환기입니다.
 * TypoCorrector 규칙과 섞지 않은 독립 순수 모듈입니다.
 * 자동 교체에는 쓰지 않고, 변환 결과가 사전에 정확히 있을 때만
 * 추천 줄 1순위 후보로 보여주는 용도입니다.
 * 예: dkssud -> 안녕, gksrmf -> 한글, 한글 -> gksrmf
 */
object LayoutConverter {

    private val enToJamo: Map<Char, String> = mapOf(
        'q' to "ㅂ", 'w' to "ㅈ", 'e' to "ㄷ", 'r' to "ㄱ", 't' to "ㅅ",
        'y' to "ㅛ", 'u' to "ㅕ", 'i' to "ㅑ", 'o' to "ㅐ", 'p' to "ㅔ",
        'a' to "ㅁ", 's' to "ㄴ", 'd' to "ㅇ", 'f' to "ㄹ", 'g' to "ㅎ",
        'h' to "ㅗ", 'j' to "ㅓ", 'k' to "ㅏ", 'l' to "ㅣ",
        'z' to "ㅋ", 'x' to "ㅌ", 'c' to "ㅊ", 'v' to "ㅍ",
        'b' to "ㅠ", 'n' to "ㅜ", 'm' to "ㅡ",
        // 시프트 쌍자음·쌍모음
        'Q' to "ㅃ", 'W' to "ㅉ", 'E' to "ㄸ", 'R' to "ㄲ", 'T' to "ㅆ",
        'O' to "ㅒ", 'P' to "ㅖ"
    )

    private val jamoToEn: Map<String, String> =
        enToJamo.entries.associate { (en, jamo) -> jamo to en.toString() }

    // 복합모음은 성분 키 두 개로 풉니다. 예: ㅘ -> hk, ㅢ -> ml
    private val compoundVowelToEn = mapOf(
        "ㅘ" to "hk", "ㅙ" to "ho", "ㅚ" to "hl",
        "ㅝ" to "nj", "ㅞ" to "np", "ㅟ" to "nl", "ㅢ" to "ml"
    )

    // 겹받침은 성분 키 두 개로 풉니다. 예: ㄳ -> rt, ㅄ -> qt
    private val compoundJongToEn = mapOf(
        "ㄳ" to "rt", "ㄵ" to "sw", "ㄶ" to "sg", "ㄺ" to "fr",
        "ㄻ" to "fa", "ㄼ" to "fq", "ㄽ" to "ft", "ㄾ" to "fx",
        "ㄿ" to "fv", "ㅀ" to "fg", "ㅄ" to "qt"
    )

    /**
     * 영문 키 입력으로 친 문자열을 한글로 바꿉니다.
     * 영문자가 아닌 글자(공백·숫자·구두점)는 그대로 둡니다.
     * 조합은 이 키보드 규칙(단모음 두 번 = ㅑㅕㅛㅠ 등)을 따릅니다.
     */
    fun englishToKorean(text: String): String {
        var result = ""
        for (c in text) {
            val jamo = enToJamo[c] ?: enToJamo[c.lowercaseChar()]
            result = if (jamo != null) {
                HangulComposer.append(result, jamo)
            } else {
                result + c
            }
        }
        return result
    }

    /**
     * 한글 문자열을 영문 키 입력으로 바꿉니다.
     * 쌍자음 초성은 시프트 키(Q/W/E/R/T), ㅒ·ㅖ는 O/P로,
     * 복합모음·겹받침은 성분 키로 풀어 씁니다.
     * 한글이 아닌 글자는 그대로 둡니다.
     */
    fun koreanToEnglish(text: String): String {
        val sb = StringBuilder()
        for (ch in text) {
            val dec = HangulComposer.decompose(ch)
            if (dec != null) {
                sb.append(jamoToEn[dec.first] ?: dec.first)
                sb.append(
                    compoundVowelToEn[dec.second]
                        ?: jamoToEn[dec.second] ?: dec.second
                )
                if (dec.third.isNotEmpty()) {
                    sb.append(
                        compoundJongToEn[dec.third]
                            ?: jamoToEn[dec.third] ?: dec.third
                    )
                }
            } else {
                sb.append(jamoToEn[ch.toString()] ?: ch.toString())
            }
        }
        return sb.toString()
    }

    /** 영문자만으로 된 입력인지 봅니다. (영타 후보 판별용) */
    fun isEnglishOnly(text: String): Boolean =
        text.isNotEmpty() && text.all { it in 'a'..'z' || it in 'A'..'Z' }

    /** 한글 음절·낱자만으로 된 입력인지 봅니다. (한타 후보 판별용) */
    fun isKoreanOnly(text: String): Boolean =
        text.isNotEmpty() && text.all {
            it.code in 0xAC00..0xD7A3 || it.code in 0x3131..0x3163
        }
}
