package com.example.test01

/**

한글 2벌식 조합기.

초성/중성/종성을 받아 완성형 음절로 합치고, 겹받침·복합모음을 지원한다.
*/
object HangulComposer {
private const val CHOSEONG = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"
private const val JUNGSEONG = "ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ"
private const val JONGSEONG = "ㄱㄲㄳㄴㄵㄶㄷㄹㄺㄻㄼㄽㄾㄿㅀㅁㅂㅄㅅㅆㅇㅈㅊㅋㅌㅍㅎ"

private val COMPOUND_VOWELS = mapOf(
"ㅗㅏ" to "ㅘ",
"ㅗㅐ" to "ㅙ",
"ㅗㅣ" to "ㅚ",
"ㅜㅓ" to "ㅝ",
"ㅜㅔ" to "ㅞ",
"ㅜㅣ" to "ㅟ",
"ㅡㅣ" to "ㅢ",
"ㅏㅏ" to "ㅑ",
"ㅐㅐ" to "ㅒ",
"ㅔㅔ" to "ㅖ",
"ㅓㅓ" to "ㅕ",
"ㅗㅗ" to "ㅛ",
"ㅜㅜ" to "ㅠ",
"ㅏㅣ" to "ㅐ",
"ㅓㅣ" to "ㅔ"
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

fun isConsonant(c: Char): Boolean = CHOSEONG.contains(c)
fun isVowel(c: Char): Boolean = JUNGSEONG.contains(c)

/** 초성/중성/종성 -> 완성형 음절 1자 */
fun compose(cho: String, jung: String, jong: String = ""): String {
val choIdx = CHOSEONG.indexOf(cho)
val jungIdx = JUNGSEONG.indexOf(jung)
val jongIdx = if (jong.isEmpty()) 0 else JONGSEONG.indexOf(jong) + 1
if (choIdx < 0 || jungIdx < 0 || jongIdx < 0) return cho + jung + jong
return (0xAC00 + choIdx * 21 * 28 + jungIdx * 28 + jongIdx).toChar().toString()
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

현재 조합 문자열 뒤에 새 낱자를 붙이거나 조합한다.

예: ("ㄱ","ㅏ")->"가", ("가","ㄴ")->"간", ("간","ㅏ")->"가나", ("ㅗ","ㅏ")->"ㅘ"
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
prefix + compose(cho, jung, c.toString())
} else if (jong == c.toString() &&
DOUBLE_CONSONANTS.containsKey(jong)) {
// 받침과 같은 자음을 또 누르면 쌍자음 초성으로 넘깁니다.
// 예: 오타 + ㄷ + ㄷ -> 오타ㄸ (오탇ㄷ 아님)
prefix + compose(cho, jung) + DOUBLE_CONSONANTS[jong]
} else {
val combined = combineJongseong(jong, c.toString())
if (combined != null) prefix + compose(cho, jung, combined)
else current + c
}
}
} else if (isConsonant(last) && last == c && DOUBLE_CONSONANTS.containsKey(last.toString())) {
return prefix + DOUBLE_CONSONANTS[last.toString()]
} else if (isConsonant(last) && isVowel(c)) {
return prefix + compose(last.toString(), c.toString())
} else if (isVowel(last) && isVowel(c)) {
val combined = combineVowels(last.toString(), c.toString())
if (combined != null) return prefix + combined
}
return current + c
}
}
