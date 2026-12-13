package com.example.test01

/**

한글 자동 조합 엔진 (초/중/종성 상태 머신)

자음은 표준 14자

모음은 단모음 8자(ㅏㅓㅗㅜㅡㅣㅐㅔ)

종성 복자음 결합(ㄳ, ㄵ, ㄶ, ㄺ~ㅀ, ㅄ)과 이동(연음) 지원
*/
object HangulComposer {

private val CHO = charArrayOf('ㄱ','ㄲ','ㄴ','ㄷ','ㄸ','ㄹ','ㅁ','ㅂ','ㅃ','ㅅ','ㅆ','ㅇ','ㅈ','ㅉ','ㅊ','ㅋ','ㅌ','ㅍ','ㅎ')
private val JUNG = charArrayOf('ㅏ','ㅐ','ㅑ','ㅒ','ㅓ','ㅔ','ㅕ','ㅖ','ㅗ','ㅘ','ㅙ','ㅚ','ㅛ','ㅜ','ㅝ','ㅞ','ㅟ','ㅠ','ㅡ','ㅢ','ㅣ')
private val JONG = charArrayOf('\u0000','ㄱ','ㄲ','ㄳ','ㄴ','ㄵ','ㄶ','ㄷ','ㄹ','ㄺ','ㄻ','ㄼ','ㄽ','ㄾ','ㄿ','ㅀ','ㅁ','ㅂ','ㅄ','ㅅ','ㅆ','ㅇ','ㅈ','ㅊ','ㅋ','ㅌ','ㅍ','ㅎ')

private val COMPOUND_JONG: Map<Pair<Char, Char>, Char> = mapOf(
('ㄱ' to 'ㅅ') to 'ㄳ',
('ㄴ' to 'ㅈ') to 'ㄵ',
('ㄴ' to 'ㅎ') to 'ㄶ',
('ㄹ' to 'ㄱ') to 'ㄺ',
('ㄹ' to 'ㅁ') to 'ㄻ',
('ㄹ' to 'ㅂ') to 'ㄼ',
('ㄹ' to 'ㅅ') to 'ㄽ',
('ㄹ' to 'ㅌ') to 'ㄾ',
('ㄹ' to 'ㅍ') to 'ㄿ',
('ㄹ' to 'ㅎ') to 'ㅀ',
('ㅂ' to 'ㅅ') to 'ㅄ'
)

private val SPLIT_JONG: Map<Char, Pair<Char, Char>> = mapOf(
'ㄳ' to ('ㄱ' to 'ㅅ'),
'ㄵ' to ('ㄴ' to 'ㅈ'),
'ㄶ' to ('ㄴ' to 'ㅎ'),
'ㄺ' to ('ㄹ' to 'ㄱ'),
'ㄻ' to ('ㄹ' to 'ㅁ'),
'ㄼ' to ('ㄹ' to 'ㅂ'),
'ㄽ' to ('ㄹ' to 'ㅅ'),
'ㄾ' to ('ㄹ' to 'ㅌ'),
'ㄿ' to ('ㄹ' to 'ㅍ'),
'ㅀ' to ('ㄹ' to 'ㅎ'),
'ㅄ' to ('ㅂ' to 'ㅅ')
)

data class State(
val cho: Char = '\u0000',
val jung: Char = '\u0000',
val jong: Char = '\u0000'
) {
val isEmpty: Boolean
get() = cho == '\u0000' && jung == '\u0000' && jong == '\u0000'

fun toChar(): Char {
if (isEmpty) return '\u0000'
if (cho != '\u0000' && jung == '\u0000') return cho
if (cho == '\u0000' && jung != '\u0000') return jung
val c = CHO.indexOf(cho)
val v = JUNG.indexOf(jung)
val t = if (jong == '\u0000') 0 else JONG.indexOf(jong)
if (c < 0 || v < 0 || t < 0) return cho
return (0xAC00 + c * 21 * 28 + v * 28 + t).toChar()
}
}

fun isConsonant(c: Char): Boolean = CHO.contains(c)
fun isVowel(c: Char): Boolean = JUNG.contains(c)

/** @return (확정 텍스트, 새 상태) */
fun input(state: State, c: Char): Pair<String, State> {
val out = StringBuilder()
var st = state

if (isConsonant(c)) {
when {
st.isEmpty -> st = State(cho = c)
st.jung == '\u0000' -> {
out.append(st.cho)
st = State(cho = c)
}
st.jong == '\u0000' -> {
if (JONG.contains(c)) st = st.copy(jong = c)
else { out.append(st.toChar()); st = State(cho = c) }
}
else -> {
val comp = COMPOUND_JONG[st.jong to c]
if (comp != null) st = st.copy(jong = comp)
else { out.append(st.toChar()); st = State(cho = c) }
}
}
} else if (isVowel(c)) {
when {
st.cho == '\u0000' && st.jung == '\u0000' -> {
out.append(c) // 독립 모음
}
st.jung == '\u0000' -> {
st = st.copy(jung = c)
}
st.jong != '\u0000' -> {
val split = SPLIT_JONG[st.jong]
if (split != null) {
out.append(State(st.cho, st.jung, split.first).toChar())
st = State(cho = split.second, jung = c)
} else {
out.append(State(st.cho, st.jung, '\u0000').toChar())
st = State(cho = st.jong, jung = c)
}
}
else -> {
out.append(st.toChar())
out.append(c)
st = State()
}
}
} else {
if (!st.isEmpty) { out.append(st.toChar()); st = State() }
out.append(c)
}
return out.toString() to st
}

/** @return (확정 텍스트, 새 상태) */
fun backspace(state: State): Pair<String, State> {
var st = state
if (st.isEmpty) return "" to st
if (st.jong != '\u0000') {
val split = SPLIT_JONG[st.jong]
st = if (split != null) st.copy(jong = split.first) else st.copy(jong = '\u0000')
} else if (st.jung != '\u0000') {
st = st.copy(jung = '\u0000')
} else {
st = State()
}
return "" to st
}
}
