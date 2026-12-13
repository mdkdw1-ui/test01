package com.example.test01

object TypoCorrector {

private val enDict: Set<String> = setOf(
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

private val koReplacements: List<Pair<String, String>> = listOf(
"됬" to "됐", "됍" to "됨",
"몇일" to "며칠", "오랫만" to "오랜만",
"금새" to "금세", "어떻해" to "어떻게",
"역활" to "역할", "할께" to "할게",
"갈께" to "갈게", "올께" to "올게", "줄께" to "줄게"
)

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
dp[i - 1][j] + 1,
dp[i][j - 1] + 1,
dp[i - 1][j - 1] + cost
)
}
}
return dp[a.length][b.length]
}
}
